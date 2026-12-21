package com.vyrocut.app

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.pow

internal const val AUDIO_WAVEFORM_BUCKET_COUNT = 96
internal const val MAX_AUDIO_WAVEFORM_RANGE_MS = 15L * 60L * 1_000L

private const val MAX_AUDIO_WAVEFORM_CACHE_FILES = 64

internal const val MAX_AUDIO_WAVEFORM_IDLE_POLLS = 5_000

private val audioWaveformRequestGate = KeyedSuspendRequestGate()

/** Pure decode-loop policy so cancellation and decoder timeouts stay testable. */
internal fun shouldContinueAudioWaveformDecode(
    isActive: Boolean,
    outputFinished: Boolean,
    idlePolls: Int,
    maxIdlePolls: Int = MAX_AUDIO_WAVEFORM_IDLE_POLLS,
): Boolean {
    require(idlePolls >= 0)
    require(maxIdlePolls > 0)
    return isActive && !outputFinished && idlePolls < maxIdlePolls
}

/** Resets the no-progress watchdog after work, otherwise advances it safely. */
internal fun nextAudioWaveformIdlePollCount(
    currentIdlePolls: Int,
    madeProgress: Boolean,
): Int {
    require(currentIdlePolls >= 0)
    if (madeProgress) return 0
    return if (currentIdlePolls == Int.MAX_VALUE) Int.MAX_VALUE else currentIdlePolls + 1
}

/** Fixed-size peak accumulator. It never retains decoded PCM samples. */
internal class AudioWaveformAccumulator(
    private val bucketCount: Int,
    private val startTimeUs: Long,
    private val endTimeUs: Long,
) {
    private val peaks: FloatArray

    init {
        require(bucketCount in 1..MAX_AUDIO_WAVEFORM_BUCKETS)
        require(startTimeUs >= 0L && endTimeUs > startTimeUs)
        peaks = FloatArray(bucketCount)
    }

    fun addFrame(presentationTimeUs: Long, channelPeak: Float) {
        if (presentationTimeUs < startTimeUs || presentationTimeUs >= endTimeUs) return
        if (!channelPeak.isFinite()) return
        val offsetUs = presentationTimeUs - startTimeUs
        val durationUs = endTimeUs - startTimeUs
        val index = ((offsetUs.toDouble() / durationUs.toDouble()) * bucketCount)
            .toInt()
            .coerceIn(0, bucketCount - 1)
        peaks[index] = maxOf(peaks[index], abs(channelPeak).coerceIn(0f, 1f))
    }

    /** Normalizes all buckets to the strongest decoded peak; silence remains zero. */
    fun finish(): List<Float> {
        val maximum = peaks.maxOrNull() ?: 0f
        if (maximum <= 0.000001f) return peaks.map { 0f }
        return peaks.map { (it / maximum).coerceIn(0f, 1f) }
    }
}

internal fun audioWaveformCacheKey(
    clip: AudioTrackClip,
    sourceRevision: String? = null,
): String = audioWaveformCacheKey(
    clip.uri,
    clip.sourceStartMs,
    clip.sourceEndMs,
    AUDIO_WAVEFORM_BUCKET_COUNT,
    sourceRevision,
)

internal fun audioWaveformCacheKey(
    uri: String,
    sourceStartMs: Long,
    sourceEndMs: Long,
    bucketCount: Int = AUDIO_WAVEFORM_BUCKET_COUNT,
    sourceRevision: String? = null,
): String {
    require(bucketCount in 1..MAX_AUDIO_WAVEFORM_BUCKETS)
    val revision = sourceRevision?.takeIf { it.isNotBlank() } ?: "unversioned"
    // Length-prefix each component so delimiters inside a URI or revision
    // cannot make distinct cache inputs serialize to the same string.
    val components = listOf(
        uri,
        sourceStartMs.toString(),
        sourceEndMs.toString(),
        bucketCount.toString(),
        revision,
    )
    val input = buildString {
        append("waveform-v4|")
        components.forEach { component ->
            append(component.length)
            append(':')
            append(component)
            append('|')
        }
    }
    return MessageDigest.getInstance("SHA-256")
        .digest(input.toByteArray(Charsets.UTF_8))
        .joinToString("") { byte -> "%02x".format(byte) }
}

internal fun audioWaveformCacheFileName(
    uri: String,
    sourceStartMs: Long,
    sourceEndMs: Long,
    bucketCount: Int,
    sourceRevision: String? = null,
): String = "${audioWaveformCacheKey(uri, sourceStartMs, sourceEndMs, bucketCount, sourceRevision)}.bin"

/**
 * Decodes only the selected source range with the platform audio decoder.
 * The cache is disposable app-local data; projects and original media are untouched.
 */
internal suspend fun decodeAudioWaveform(
    context: Context,
    uriString: String,
    sourceStartMs: Long,
    sourceEndMs: Long,
    bucketCount: Int = AUDIO_WAVEFORM_BUCKET_COUNT,
    maxRangeMs: Long = MAX_AUDIO_WAVEFORM_RANGE_MS,
    sourceRevision: String? = null,
): List<Float>? {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val sourceRangeMs = sourceEndMs - sourceStartMs
    if (uriString.isBlank() || sourceStartMs < 0L ||
        sourceRangeMs < MIN_AUDIO_TRACK_CLIP_DURATION_MS ||
        maxRangeMs < MIN_AUDIO_TRACK_CLIP_DURATION_MS ||
        sourceRangeMs > maxRangeMs ||
        sourceEndMs > Long.MAX_VALUE / 1_000L ||
        bucketCount !in 1..512
    ) return null

    val cacheDirectory = File(context.cacheDir, "audio-waveforms")
    val cacheFile = File(
        cacheDirectory,
        audioWaveformCacheFileName(uriString, sourceStartMs, sourceEndMs, bucketCount, sourceRevision),
    )
    val requestKey = audioWaveformCacheKey(uriString, sourceStartMs, sourceEndMs, bucketCount, sourceRevision)

    // Re-check the disk cache after acquiring the per-key gate. Concurrent
    // consumers of the same source range then share the first completed decode
    // instead of opening duplicate MediaExtractor/MediaCodec instances.
    return audioWaveformRequestGate.withKey(requestKey) {
        coroutineContext.ensureActive()
        cleanupStaleWaveformTemporaryFiles(cacheDirectory)
        readWaveformCache(cacheFile, bucketCount)?.let { return@withKey it }

        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var decoderStarted = false
        try {
            extractor.setDataSource(context, Uri.parse(uriString), null)
            coroutineContext.ensureActive()
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (index in 0 until extractor.trackCount) {
                coroutineContext.ensureActive()
                val candidate = extractor.getTrackFormat(index)
                if (candidate.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                    audioTrackIndex = index
                    inputFormat = candidate
                    break
                }
            }
            if (audioTrackIndex < 0 || inputFormat == null) return@withKey null
            val mime = inputFormat.getString(MediaFormat.KEY_MIME) ?: return@withKey null
            val startUs = sourceStartMs * 1_000L
            val endUs = sourceEndMs * 1_000L

            extractor.selectTrack(audioTrackIndex)
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()
            decoderStarted = true
            coroutineContext.ensureActive()

            var outputFormat: MediaFormat = inputFormat
            var inputFinished = false
            var outputFinished = false
            var idlePolls = 0
            val info = MediaCodec.BufferInfo()
            val accumulator = AudioWaveformAccumulator(bucketCount, startUs, endUs)

            while (
                shouldContinueAudioWaveformDecode(
                    isActive = coroutineContext.isActive,
                    outputFinished = outputFinished,
                    idlePolls = idlePolls,
                )
            ) {
                coroutineContext.ensureActive()
                var madeProgress = false

                if (!inputFinished) {
                    val inputIndex = decoder.dequeueInputBuffer(10_000L)
                    if (inputIndex >= 0) {
                        val inputBuffer = decoder.getInputBuffer(inputIndex)
                            ?: throw IllegalStateException("Decoder input buffer was unavailable")
                        inputBuffer.clear()
                        val sampleTimeUs = extractor.sampleTime
                        if (sampleTimeUs < 0L || sampleTimeUs >= endUs) {
                            decoder.queueInputBuffer(
                                inputIndex,
                                0,
                                0,
                                endUs,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                            )
                            inputFinished = true
                        } else {
                            val sampleSize = extractor.readSampleData(inputBuffer, 0)
                            if (sampleSize < 0) {
                                decoder.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    0,
                                    endUs,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                                )
                                inputFinished = true
                            } else {
                                decoder.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    sampleSize,
                                    sampleTimeUs,
                                    extractor.sampleFlags,
                                )
                                extractor.advance()
                            }
                        }
                        madeProgress = true
                    }
                }

                val outputIndex = decoder.dequeueOutputBuffer(info, 10_000L)
                when {
                    outputIndex >= 0 -> {
                        val outputBuffer = decoder.getOutputBuffer(outputIndex)
                        if (info.size > 0 && outputBuffer != null) {
                            accumulatePcmFrames(outputBuffer, info, outputFormat, accumulator)
                        }
                        val reachedEnd = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        decoder.releaseOutputBuffer(outputIndex, false)
                        if (reachedEnd) outputFinished = true
                        madeProgress = true
                    }
                    outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        outputFormat = decoder.outputFormat
                        madeProgress = true
                    }
                    outputIndex == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> madeProgress = true
                }

                idlePolls = nextAudioWaveformIdlePollCount(idlePolls, madeProgress)
            }

            coroutineContext.ensureActive()
            if (!outputFinished) return@withKey null
            val waveform = accumulator.finish()
            coroutineContext.ensureActive()
            writeWaveformCache(cacheDirectory, cacheFile, waveform)
            coroutineContext.ensureActive()
            waveform
        } catch (cancelled: CancellationException) {
            // Compose LaunchedEffect/produceState cancellation must reach the caller;
            // swallowing it here would leave obsolete decoder work running.
            throw cancelled
        } catch (_: Exception) {
            null
        } finally {
            decoder?.let { codec ->
                if (decoderStarted) runCatching { codec.stop() }
                runCatching { codec.release() }
            }
            runCatching { extractor.release() }
        }
    }
}

private fun accumulatePcmFrames(
    source: ByteBuffer,
    info: MediaCodec.BufferInfo,
    format: MediaFormat,
    accumulator: AudioWaveformAccumulator,
) {
    if (!format.containsKey(MediaFormat.KEY_SAMPLE_RATE) ||
        !format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
    ) return

    val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
    val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
    if (sampleRate <= 0 || channels <= 0) return

    val encoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
        format.getInteger(MediaFormat.KEY_PCM_ENCODING)
    } else {
        AudioFormat.ENCODING_PCM_16BIT
    }
    val bytesPerSample = when (encoding) {
        AudioFormat.ENCODING_PCM_8BIT -> 1
        AudioFormat.ENCODING_PCM_16BIT -> 2
        AudioFormat.ENCODING_PCM_FLOAT,
        AudioFormat.ENCODING_PCM_32BIT -> 4
        AudioFormat.ENCODING_PCM_24BIT_PACKED -> 3
        else -> return
    }
    val bytesPerFrame = bytesPerSample * channels
    if (bytesPerFrame <= 0) return

    val pcm = source.duplicate().order(ByteOrder.LITTLE_ENDIAN)
    val start = info.offset.coerceIn(0, pcm.capacity())
    val end = (info.offset.toLong() + info.size.toLong())
        .coerceIn(start.toLong(), pcm.capacity().toLong()).toInt()
    if (end <= start) return
    pcm.position(start)
    pcm.limit(end)

    val frameCount = pcm.remaining() / bytesPerFrame
    for (frame in 0 until frameCount) {
        var peak = 0f
        repeat(channels) {
            val sample = readPcmSample(pcm, encoding) ?: return
            peak = maxOf(peak, abs(sample))
        }
        val frameTimeUs = info.presentationTimeUs +
            (frame.toLong() * 1_000_000L / sampleRate.toLong())
        accumulator.addFrame(frameTimeUs, peak)
    }
}

private fun readPcmSample(buffer: ByteBuffer, encoding: Int): Float? = when (encoding) {
    AudioFormat.ENCODING_PCM_8BIT ->
        ((buffer.get().toInt() and 0xff) - 128) / 128f
    AudioFormat.ENCODING_PCM_16BIT ->
        buffer.short.toFloat() / 32_768f
    AudioFormat.ENCODING_PCM_FLOAT ->
        buffer.float.takeIf { it.isFinite() } ?: 0f
    AudioFormat.ENCODING_PCM_24BIT_PACKED -> {
        val low = buffer.get().toInt() and 0xff
        val middle = buffer.get().toInt() and 0xff
        val high = buffer.get().toInt() and 0xff
        val packed = low or (middle shl 8) or (high shl 16)
        val signed = if (packed and 0x800000 != 0) packed or -0x1000000 else packed
        signed / 8_388_608f
    }
    AudioFormat.ENCODING_PCM_32BIT ->
        (buffer.int.toDouble() / 2_147_483_648.0).toFloat()
    else -> null
}

private fun cleanupStaleWaveformTemporaryFiles(directory: File) {
    val nowMs = System.currentTimeMillis()
    directory.listFiles()?.forEach { candidate ->
        if (candidate.isFile && isStaleAudioWaveformTempFile(
                fileName = candidate.name,
                lastModifiedMs = candidate.lastModified(),
                nowMs = nowMs,
            )
        ) {
            candidate.delete()
        }
    }
}

private fun readWaveformCache(file: File, bucketCount: Int): List<Float>? {
    if (!file.isFile || file.length() != 16L + bucketCount * 4L) return null
    val encoded = runCatching { file.readBytes() }.getOrNull() ?: return null
    val decoded = decodeAudioWaveformCache(encoded, bucketCount) ?: return null

    // Treat a successful cache hit as use: the bounded cache can retain the
    // waveforms the editor revisits instead of evicting them by creation age.
    runCatching {
        file.setLastModified(maxOf(System.currentTimeMillis(), file.lastModified()))
    }
    return decoded
}

private fun writeWaveformCache(directory: File, destination: File, values: List<Float>) {
    val encoded = runCatching { encodeAudioWaveformCache(values) }.getOrNull() ?: return
    runCatching {
        if (!directory.exists() && !directory.mkdirs()) return@runCatching
        // Each decoder owns a distinct temporary file. A fixed ".tmp" name let
        // concurrent requests for the same source overwrite one another.
        val temporary = File.createTempFile(
            AUDIO_WAVEFORM_TEMP_FILE_PREFIX,
            AUDIO_WAVEFORM_TEMP_FILE_SUFFIX,
            directory,
        )
        try {
            FileOutputStream(temporary).use { output ->
                output.write(encoded)
                output.fd.sync()
            }
            try {
                Files.move(
                    temporary.toPath(),
                    destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: Exception) {
                // Cache data is disposable. Keep a safe fallback for file systems
                // that do not support atomic replacement.
                if (!temporary.renameTo(destination)) {
                    temporary.copyTo(destination, overwrite = true)
                }
            }
        } finally {
            temporary.delete()
        }
        val cacheFiles = directory.listFiles()
            ?.filter { it.isFile && it.extension == "bin" }
            .orEmpty()
        val evictedNames = audioWaveformCacheFilesToEvict(
            entries = cacheFiles.map { AudioWaveformCacheEntry(it.name, it.lastModified()) },
            maxFiles = MAX_AUDIO_WAVEFORM_CACHE_FILES,
        ).toSet()
        cacheFiles.filter { it.name in evictedNames }.forEach { it.delete() }
    }
}

/**
 * Gives the active audio clip a distinct, high-contrast label and waveform
 * while keeping unselected clips on the existing neutral foreground. Display-only.
 */
internal fun audioWaveformForegroundColor(isSelected: Boolean): Color =
    if (isSelected) VyroCutPalette.WaveformSelectedForeground else VyroCutPalette.WaveformForeground

/** Keeps the Audio tool's clip-card waveform colors tied to their own card surfaces. */
internal fun audioPanelWaveformForegroundColor(isSelected: Boolean): Color =
    if (isSelected) {
        VyroCutPalette.AudioPanelWaveformSelectedForeground
    } else {
        VyroCutPalette.AudioPanelWaveformForeground
    }

/**
 * Applies a display-only curve to normalized peaks. A sub-linear exponent makes
 * quieter sections easier to distinguish without changing cached amplitudes,
 * source audio, playback gain, or export audio.
 */
internal fun audioWaveformDisplayAmplitude(amplitude: Float): Float? {
    if (!amplitude.isFinite() || amplitude < 0f) return null
    return amplitude.coerceIn(0f, 1f)
        .pow(VyroCutWaveformMetrics.StripAmplitudeExponent)
}

/**
 * Returns a visible waveform bar height, or null for silence/invalid samples.
 * Silence is represented by the center baseline rather than artificial spikes.
 */
internal fun audioWaveformBarHalfHeightPx(
    amplitude: Float,
    canvasHeightPx: Float,
    minimumHalfHeightPx: Float,
): Float? {
    if (!canvasHeightPx.isFinite() || canvasHeightPx <= 0f ||
        !minimumHalfHeightPx.isFinite() || minimumHalfHeightPx < 0f
    ) return null

    val displayAmplitude = audioWaveformDisplayAmplitude(amplitude) ?: return null
    if (displayAmplitude <= 0f) return null

    val maximumHalfHeight = canvasHeightPx / 2f
    val minimumHalfHeight = minimumHalfHeightPx.coerceAtMost(maximumHalfHeight)
    return (displayAmplitude * canvasHeightPx * VyroCutWaveformMetrics.StripAmplitudeHeightFraction)
        .coerceAtLeast(minimumHalfHeight)
        .coerceAtMost(maximumHalfHeight)
}

/**
 * Calculates how many waveform bars fit without forcing the minimum stroke
 * wider than its bucket. Invalid geometry returns zero so callers can skip drawing.
 */
internal fun audioWaveformDisplayBarLimit(
    canvasWidthPx: Float,
    minimumBucketWidthPx: Float,
): Int {
    if (!canvasWidthPx.isFinite() || canvasWidthPx <= 0f ||
        !minimumBucketWidthPx.isFinite() || minimumBucketWidthPx <= 0f
    ) return 0

    return (canvasWidthPx / minimumBucketWidthPx).toInt().coerceAtLeast(1)
}

/**
 * Keeps rounded waveform strokes inside their display bucket.
 * The minimum stroke is a readability target, not permission to bleed into
 * adjacent clip pixels when a very narrow viewport or high density makes a
 * bucket smaller than that minimum.
 */
internal fun audioWaveformBarStrokeWidthPx(
    bucketWidthPx: Float,
    strokeWidthRatio: Float,
    minimumStrokeWidthPx: Float,
    maximumStrokeWidthPx: Float,
): Float? {
    if (!bucketWidthPx.isFinite() || bucketWidthPx <= 0f ||
        !strokeWidthRatio.isFinite() || strokeWidthRatio <= 0f ||
        !minimumStrokeWidthPx.isFinite() || minimumStrokeWidthPx <= 0f ||
        !maximumStrokeWidthPx.isFinite() || maximumStrokeWidthPx < minimumStrokeWidthPx
    ) return null

    return (bucketWidthPx * strokeWidthRatio)
        .coerceIn(minimumStrokeWidthPx, maximumStrokeWidthPx)
        .coerceAtMost(bucketWidthPx)
}

/**
 * Reduces waveform density for narrow clips by merging adjacent source buckets.
 * Each display bucket keeps its strongest source peak, so short transients remain visible.
 * Cached source amplitudes and the audio signal are never modified.
 */
internal fun audioWaveformDisplayBuckets(
    amplitudes: List<Float>,
    maxBarCount: Int,
): List<Float> {
    if (amplitudes.isEmpty() || maxBarCount <= 0) return emptyList()
    if (amplitudes.size <= maxBarCount) return amplitudes

    return List(maxBarCount) { displayIndex ->
        val startIndex = (displayIndex.toLong() * amplitudes.size / maxBarCount).toInt()
        val endIndex = ((displayIndex + 1L) * amplitudes.size / maxBarCount).toInt()
        var strongestPeak = 0f
        for (sourceIndex in startIndex until endIndex) {
            val amplitude = amplitudes[sourceIndex]
            if (amplitude.isFinite() && amplitude >= 0f) {
                strongestPeak = maxOf(strongestPeak, amplitude.coerceAtMost(1f))
            }
        }
        strongestPeak
    }
}

@androidx.compose.runtime.Composable
internal fun AudioWaveformStrip(
    amplitudes: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = VyroCutWaveformMetrics.StripDefaultHeightDp.dp,
) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val centerY = size.height / 2f
        drawLine(
            color = color.copy(alpha = VyroCutWaveformMetrics.StripBaselineAlpha),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = VyroCutWaveformMetrics.StripBaselineStrokeWidthDp.dp.toPx(),
        )
        if (amplitudes.isEmpty()) return@Canvas

        val minimumBucketWidthPx = VyroCutWaveformMetrics.StripMinimumBucketWidthDp.dp.toPx()
        val maxBarCount = audioWaveformDisplayBarLimit(size.width, minimumBucketWidthPx)
        val displayAmplitudes = audioWaveformDisplayBuckets(amplitudes, maxBarCount)
        if (displayAmplitudes.isEmpty()) return@Canvas

        val bucketWidth = size.width / displayAmplitudes.size.toFloat()
        val strokeWidth = audioWaveformBarStrokeWidthPx(
            bucketWidthPx = bucketWidth,
            strokeWidthRatio = VyroCutWaveformMetrics.StripStrokeWidthRatio,
            minimumStrokeWidthPx = VyroCutWaveformMetrics.StripMinimumStrokeWidthDp.dp.toPx(),
            maximumStrokeWidthPx = VyroCutWaveformMetrics.StripMaximumStrokeWidthDp.dp.toPx(),
        ) ?: return@Canvas
        displayAmplitudes.forEachIndexed { index, amplitude ->
            val halfHeight = audioWaveformBarHalfHeightPx(
                amplitude = amplitude,
                canvasHeightPx = size.height,
                minimumHalfHeightPx = VyroCutWaveformMetrics.StripMinimumBarHalfHeightDp.dp.toPx(),
            ) ?: return@forEachIndexed
            val x = (index + 0.5f) * bucketWidth
            drawLine(
                color = color,
                start = Offset(x, centerY - halfHeight),
                end = Offset(x, centerY + halfHeight),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}