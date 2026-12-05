package com.vyrocut.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ClipVisualAdjustmentsTest {
    @Test
    fun creativeEffectCategoryCountsMatchThePresetBrowser() {
        assertEquals(2, clipCreativeEffectPresetCountForCategory(ClipCreativeEffectCategory.COLOR))
        assertEquals(1, clipCreativeEffectPresetCountForCategory(ClipCreativeEffectCategory.CINEMATIC))
        assertEquals(2, clipCreativeEffectPresetCountForCategory(ClipCreativeEffectCategory.LENS))
        assertEquals(3, clipCreativeEffectPresetCountForCategory(ClipCreativeEffectCategory.MONOCHROME))
        assertEquals(2, clipCreativeEffectPresetCountForCategory(ClipCreativeEffectCategory.VINTAGE))
        assertEquals(
            ClipCreativeEffectPreset.values().size,
            ClipCreativeEffectCategory.values().sumOf(::clipCreativeEffectPresetCountForCategory),
        )
    }

    @Test
    fun creativeEffectBrowserCategoriesContainOnlyNonEmptyGroupsInStableOrder() {
        assertEquals(
            listOf(
                ClipCreativeEffectCategory.COLOR,
                ClipCreativeEffectCategory.CINEMATIC,
                ClipCreativeEffectCategory.LENS,
                ClipCreativeEffectCategory.MONOCHROME,
                ClipCreativeEffectCategory.VINTAGE,
            ),
            clipCreativeEffectBrowserCategories(),
        )
        assertFalse(
            clipCreativeEffectBrowserCategories().any {
                clipCreativeEffectPresetsForCategory(it).isEmpty()
            },
        )
    }

    @Test
    fun creativeEffectBrowserDefaultsToTheAppliedPresetCategory() {
        ClipCreativeEffectPreset.values().forEach { preset ->
            assertEquals(preset.category, clipCreativeEffectBrowserCategoryForPreset(preset))
        }
        assertEquals(
            ClipCreativeEffectCategory.COLOR,
            clipCreativeEffectBrowserCategoryForPreset(null),
        )
    }

    @Test
    fun tonalPresetsResolveToBoundedNonDestructiveAdjustments() {
        assertEquals(ClipVisualAdjustments(), clipVisualPresetAdjustments("Original"))
        assertEquals(
            ClipVisualAdjustments(brightness = -8, contrast = 20, saturation = -12),
            clipVisualPresetAdjustments("Cinema"),
        )
        assertEquals(
            ClipVisualAdjustments(brightness = 5, contrast = 12, saturation = 35),
            clipVisualPresetAdjustments("Vivid"),
        )
        assertEquals(
            ClipVisualAdjustments(brightness = 2, contrast = -8, saturation = -40),
            clipVisualPresetAdjustments("Muted"),
        )
        assertEquals(
            ClipVisualAdjustments(brightness = 0, contrast = 12, saturation = -100),
            clipVisualPresetAdjustments("Mono"),
        )
    }

    @Test
    fun unknownPresetDoesNotChangeAClip() {
        assertNull(clipVisualPresetAdjustments("Warm"))
        assertNull(clipVisualPresetAdjustments("Not a preset"))
    }

    @Test
    fun resettingCreativeEffectRestoresOriginalAndPreservesManualAdjustments() {
        val adjustments = ClipVisualAdjustments(
            brightness = 18,
            contrast = -12,
            saturation = 27,
            hueShiftDegrees = 45,
            creativeEffectPreset = ClipCreativeEffectPreset.SEPIA,
            creativeEffectIntensity = 38,
        )

        assertEquals(
            ClipVisualAdjustments(
                brightness = 18,
                contrast = -12,
                saturation = 27,
                hueShiftDegrees = 45,
                creativeEffectPreset = ClipCreativeEffectPreset.ORIGINAL,
                creativeEffectIntensity = DEFAULT_CREATIVE_EFFECT_INTENSITY,
            ),
            resetClipCreativeEffect(adjustments),
        )
    }

    @Test
    fun resettingAnOriginalClipIsIdempotent() {
        val original = ClipVisualAdjustments(
            brightness = -8,
            contrast = 11,
            saturation = -20,
            hueShiftDegrees = -30,
        )

        assertEquals(original, resetClipCreativeEffect(original))
    }

    @Test
    fun hueShiftIsBoundedToAHalfTurnInEitherDirection() {
        assertEquals(
            ClipVisualAdjustments(hueShiftDegrees = -180),
            decodeClipVisualAdjustments(0, 0, 0, -180),
        )
        assertEquals(
            ClipVisualAdjustments(hueShiftDegrees = 180),
            decodeClipVisualAdjustments(0, 0, 0, 180),
        )
        assertNull(decodeClipVisualAdjustments(0, 0, 0, -181))
        assertNull(decodeClipVisualAdjustments(0, 0, 0, 181))
    }

    @Test
    fun olderAdjustmentPayloadsKeepTheirZeroHueDefault() {
        assertEquals(
            ClipVisualAdjustments(brightness = 10, contrast = -5, saturation = 20),
            decodeClipVisualAdjustments(10, -5, 20),
        )
    }

    @Test
    fun effectSpecsIncludeHueRotationAndKeepUntouchedClipsAsNoOps() {
        assertEquals(emptyList<ClipVisualEffectSpec>(), createClipVisualEffectSpecs(ClipVisualAdjustments()))
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.HUE_SHIFT, 90f)),
            createClipVisualEffectSpecs(ClipVisualAdjustments(hueShiftDegrees = 90)),
        )
        assertEquals(
            listOf(
                ClipVisualEffectSpec(ClipVisualEffectType.BRIGHTNESS, 0.25f),
                ClipVisualEffectSpec(ClipVisualEffectType.CONTRAST, -0.1f),
                ClipVisualEffectSpec(ClipVisualEffectType.HUE_SHIFT, 90f),
                ClipVisualEffectSpec(ClipVisualEffectType.SATURATION, 20f),
            ),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(
                    brightness = 25,
                    contrast = -10,
                    saturation = 20,
                    hueShiftDegrees = 90,
                ),
            ),
        )
    }

    @Test
    fun everyPresetCanBeAppliedThroughTheExistingValidatedAdjustmentModel() {
        ClipVisualPreset.values().forEach { preset ->
            val adjustments = preset.adjustments
            assertEquals(
                true,
                isValidClipVisualAdjustments(
                    adjustments.brightness,
                    adjustments.contrast,
                    adjustments.saturation,
                    adjustments.hueShiftDegrees,
                ),
            )
        }
    }

    @Test
    fun creativeEffectIdsResolveToStablePresetsAndRejectUnknownValues() {
        assertEquals(ClipCreativeEffectPreset.ORIGINAL, clipCreativeEffectPresetFromId(null))
        assertEquals(ClipCreativeEffectPreset.ORIGINAL, clipCreativeEffectPresetFromId("original"))
        assertEquals(ClipCreativeEffectPreset.WARM, clipCreativeEffectPresetFromId("warm"))
        assertEquals(ClipCreativeEffectPreset.COOL, clipCreativeEffectPresetFromId("cool"))
        assertEquals(ClipCreativeEffectPreset.CINEMATIC, clipCreativeEffectPresetFromId("cinematic"))
        assertEquals(ClipCreativeEffectPreset.SOFT_FOCUS, clipCreativeEffectPresetFromId("soft-focus"))
        assertEquals(ClipCreativeEffectPreset.NEGATIVE, clipCreativeEffectPresetFromId("negative"))
        assertEquals(ClipCreativeEffectPreset.GRAYSCALE, clipCreativeEffectPresetFromId("grayscale"))
        assertEquals(ClipCreativeEffectPreset.SEPIA, clipCreativeEffectPresetFromId("sepia"))
        assertEquals(ClipCreativeEffectPreset.FILM_FADE, clipCreativeEffectPresetFromId("film-fade"))
        assertEquals(ClipCreativeEffectPreset.VIGNETTE, clipCreativeEffectPresetFromId("vignette"))
        assertNull(clipCreativeEffectPresetFromId("future-effect"))
        assertNull(decodeClipVisualAdjustments(0, 0, 0, creativeEffectPresetId = "future-effect"))
    }

    @Test
    fun creativeLooksProduceDeterministicRealMedia3EffectSpecs() {
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.WARM_TINT, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.WARM),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.COOL_TINT, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.COOL),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.CINEMATIC, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.CINEMATIC),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.SOFT_FOCUS, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.SOFT_FOCUS),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.INVERTED, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.NEGATIVE),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.GRAYSCALE, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.GRAYSCALE),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.SEPIA, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.SEPIA),
            ),
        )
        assertEquals(
            listOf(ClipVisualEffectSpec(ClipVisualEffectType.FILM_FADE, 1f)),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.FILM_FADE),
            ),
        )
    }

    @Test
    fun softFocusSigmaScalesWithStrengthAndRejectsInvalidInputs() {
        assertEquals(0f, softFocusSigmaPx(0f), 0.0001f)
        assertEquals(1.25f, softFocusSigmaPx(0.25f), 0.0001f)
        assertEquals(MAX_SOFT_FOCUS_SIGMA_PX, softFocusSigmaPx(1f), 0.0001f)
        assertEquals(false, runCatching { softFocusSigmaPx(-0.01f) }.isSuccess)
        assertEquals(false, runCatching { softFocusSigmaPx(1.01f) }.isSuccess)
        assertEquals(false, runCatching { softFocusSigmaPx(Float.NaN) }.isSuccess)
    }

    @Test
    fun vignetteOverlayBitmapSizePreservesAspectRatioAndCapsTheLongestEdge() {
        assertEquals(
            VignetteOverlayBitmapSize(1_920, 1_080),
            calculateVignetteOverlayBitmapSize(3_840, 2_160),
        )
        assertEquals(
            VignetteOverlayBitmapSize(1_080, 1_920),
            calculateVignetteOverlayBitmapSize(1_080, 1_920),
        )
        assertEquals(
            VignetteOverlayBitmapSize(640, 640),
            calculateVignetteOverlayBitmapSize(640, 640),
        )
        assertNull(calculateVignetteOverlayBitmapSize(0, 1_080))
        assertNull(calculateVignetteOverlayBitmapSize(1_920, -1))
    }

    @Test
    fun vignetteOverlayEdgeAlphaScalesWithIntensityAndRejectsInvalidValues() {
        assertEquals(0, vignetteOverlayEdgeAlpha(0f))
        assertEquals(MAX_VIGNETTE_EDGE_ALPHA / 2, vignetteOverlayEdgeAlpha(0.5f))
        assertEquals(MAX_VIGNETTE_EDGE_ALPHA, vignetteOverlayEdgeAlpha(1f))
        assertEquals(false, runCatching { vignetteOverlayEdgeAlpha(-0.01f) }.isSuccess)
        assertEquals(false, runCatching { vignetteOverlayEdgeAlpha(1.01f) }.isSuccess)
        assertEquals(false, runCatching { vignetteOverlayEdgeAlpha(Float.NaN) }.isSuccess)
        assertEquals(false, runCatching { vignetteOverlayEdgeAlpha(Float.POSITIVE_INFINITY) }.isSuccess)
    }

    @Test
    fun creativeLookIsComposedAfterExistingPerClipAdjustments() {
        assertEquals(
            listOf(
                ClipVisualEffectSpec(ClipVisualEffectType.BRIGHTNESS, 0.2f),
                ClipVisualEffectSpec(ClipVisualEffectType.HUE_SHIFT, 45f),
                ClipVisualEffectSpec(ClipVisualEffectType.COOL_TINT, 1f),
            ),
            createClipVisualEffectSpecs(
                ClipVisualAdjustments(
                    brightness = 20,
                    hueShiftDegrees = 45,
                    creativeEffectPreset = ClipCreativeEffectPreset.COOL,
                ),
            ),
        )
    }

    @Test
    fun creativeEffectIntensityDefaultsToFullStrengthAndRejectsOutOfRangeValues() {
        assertEquals(DEFAULT_CREATIVE_EFFECT_INTENSITY, ClipVisualAdjustments().creativeEffectIntensity)
        assertEquals(
            35,
            decodeClipVisualAdjustments(0, 0, 0, creativeEffectIntensity = 35)?.creativeEffectIntensity,
        )
        assertNull(decodeClipVisualAdjustments(0, 0, 0, creativeEffectIntensity = -1))
        assertNull(decodeClipVisualAdjustments(0, 0, 0, creativeEffectIntensity = 101))
        assertEquals(
            false,
            isValidClipVisualAdjustments(0, 0, 0, creativeEffectIntensity = 101),
        )
    }

    @Test
    fun creativeEffectIntensityScalesEveryLookAndZeroIsANoOp() {
        val cases = listOf(
            ClipCreativeEffectPreset.WARM to ClipVisualEffectType.WARM_TINT,
            ClipCreativeEffectPreset.COOL to ClipVisualEffectType.COOL_TINT,
            ClipCreativeEffectPreset.CINEMATIC to ClipVisualEffectType.CINEMATIC,
            ClipCreativeEffectPreset.SOFT_FOCUS to ClipVisualEffectType.SOFT_FOCUS,
            ClipCreativeEffectPreset.NEGATIVE to ClipVisualEffectType.INVERTED,
            ClipCreativeEffectPreset.GRAYSCALE to ClipVisualEffectType.GRAYSCALE,
            ClipCreativeEffectPreset.SEPIA to ClipVisualEffectType.SEPIA,
            ClipCreativeEffectPreset.FILM_FADE to ClipVisualEffectType.FILM_FADE,
            ClipCreativeEffectPreset.VIGNETTE to ClipVisualEffectType.VIGNETTE,
        )
        cases.forEach { (preset, type) ->
            assertEquals(
                listOf(ClipVisualEffectSpec(type, 0.35f)),
                createClipVisualEffectSpecs(
                    ClipVisualAdjustments(
                        creativeEffectPreset = preset,
                        creativeEffectIntensity = 35,
                    ),
                ),
            )
            assertEquals(
                emptyList<ClipVisualEffectSpec>(),
                createClipVisualEffectSpecs(
                    ClipVisualAdjustments(
                        creativeEffectPreset = preset,
                        creativeEffectIntensity = 0,
                    ),
                ),
            )
        }
    }

    @Test
    fun effectBrowserGroupsPreserveEveryPresetInStableOrder() {
        assertEquals(
            listOf(ClipCreativeEffectPreset.WARM, ClipCreativeEffectPreset.COOL),
            clipCreativeEffectPresetsForCategory(ClipCreativeEffectCategory.COLOR),
        )
        assertEquals(
            listOf(ClipCreativeEffectPreset.CINEMATIC),
            clipCreativeEffectPresetsForCategory(ClipCreativeEffectCategory.CINEMATIC),
        )
        assertEquals(
            listOf(ClipCreativeEffectPreset.SOFT_FOCUS, ClipCreativeEffectPreset.VIGNETTE),
            clipCreativeEffectPresetsForCategory(ClipCreativeEffectCategory.LENS),
        )
        assertEquals(
            listOf(
                ClipCreativeEffectPreset.ORIGINAL,
                ClipCreativeEffectPreset.NEGATIVE,
                ClipCreativeEffectPreset.GRAYSCALE,
            ),
            clipCreativeEffectPresetsForCategory(ClipCreativeEffectCategory.MONOCHROME),
        )
        assertEquals(
            listOf(ClipCreativeEffectPreset.SEPIA, ClipCreativeEffectPreset.FILM_FADE),
            clipCreativeEffectPresetsForCategory(ClipCreativeEffectCategory.VINTAGE),
        )

        // Browser order is category-first (Color, Cinematic, Lens, Monochrome, Vintage), not
        // enum declaration order. Verify that every preset appears exactly once
        // while keeping the category ordering asserted above.
        val browserOrder = ClipCreativeEffectCategory.values()
            .flatMap(::clipCreativeEffectPresetsForCategory)
        assertEquals(
            listOf(
                ClipCreativeEffectPreset.WARM,
                ClipCreativeEffectPreset.COOL,
                ClipCreativeEffectPreset.CINEMATIC,
                ClipCreativeEffectPreset.SOFT_FOCUS,
                ClipCreativeEffectPreset.VIGNETTE,
                ClipCreativeEffectPreset.ORIGINAL,
                ClipCreativeEffectPreset.NEGATIVE,
                ClipCreativeEffectPreset.GRAYSCALE,
                ClipCreativeEffectPreset.SEPIA,
                ClipCreativeEffectPreset.FILM_FADE,
            ),
            browserOrder,
        )
        assertEquals(ClipCreativeEffectPreset.values().toSet(), browserOrder.toSet())
        assertEquals(ClipCreativeEffectPreset.values().size, browserOrder.size)
    }

    @Test
    fun everyCreativeEffectPresetHasAConciseDescriptionForTheEffectsBrowser() {
        val presets = ClipCreativeEffectPreset.values().toList()

        assertEquals(presets.size, presets.map { it.id }.toSet().size)
        presets.forEach { preset ->
            assertEquals(true, preset.description.isNotBlank())
            assertEquals(true, preset.description.length <= 120)
        }
        assertEquals(
            true,
            ClipCreativeEffectPreset.ORIGINAL.description.contains("manual", ignoreCase = true),
        )
    }

    @Test
    fun sepiaMatrixUsesColumnMajorRgbTransformAndPreservesAlpha() {
        assertArrayEquals(
            floatArrayOf(
                0.393f, 0.349f, 0.272f, 0f,
                0.769f, 0.686f, 0.534f, 0f,
                0.189f, 0.168f, 0.131f, 0f,
                0f, 0f, 0f, 1f,
            ),
            sepiaRgbMatrix(),
            0.0001f,
        )
    }

    @Test
    fun filmFadeMatrixLiftsShadowsSoftensContrastAndPreservesAlpha() {
        val matrix = filmFadeRgbMatrix()
        assertArrayEquals(
            floatArrayOf(
                0.88f, 0f, 0f, 0f,
                0f, 0.88f, 0f, 0f,
                0f, 0f, 0.88f, 0f,
                0.055f, 0.05f, 0.045f, 1f,
            ),
            matrix,
            0.0001f,
        )
        assertEquals(1f, matrix[15], 0.0001f)
        assertEquals(0f, matrix[3], 0.0001f)
        assertEquals(0f, matrix[7], 0.0001f)
        assertEquals(0f, matrix[11], 0.0001f)
        assertEquals(true, matrix[0] < 1f && matrix[5] < 1f && matrix[10] < 1f)
        assertEquals(true, matrix[12] > 0f && matrix[13] > 0f && matrix[14] > 0f)
        matrix[12] = 99f
        assertEquals(0.055f, filmFadeRgbMatrix()[12], 0.0001f)
    }

    @Test
    fun cinematicMatrixUsesCoolMatteGradeAndPreservesAlpha() {
        val matrix = cinematicRgbMatrix()
        assertArrayEquals(
            floatArrayOf(
                0.94f, 0.01f, 0.02f, 0f,
                0f, 0.96f, 0.02f, 0f,
                -0.01f, 0.02f, 0.94f, 0f,
                0.015f, 0.025f, 0.045f, 1f,
            ),
            matrix,
            0.0001f,
        )
        assertEquals(1f, matrix[15], 0.0001f)
        assertEquals(0f, matrix[3], 0.0001f)
        assertEquals(0f, matrix[7], 0.0001f)
        assertEquals(0f, matrix[11], 0.0001f)
        assertEquals(true, matrix[0] < 1f && matrix[5] < 1f && matrix[10] < 1f)
        assertEquals(true, matrix[14] > matrix[12])
        matrix[14] = 99f
        assertEquals(0.045f, cinematicRgbMatrix()[14], 0.0001f)
    }

    @Test
    fun negativeMatrixIntensityBlendsIdentityWithFullInversion() {
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f,
        )
        val inverted = floatArrayOf(
            -1f, 0f, 0f, 0f,
            0f, -1f, 0f, 0f,
            0f, 0f, -1f, 0f,
            1f, 1f, 1f, 1f,
        )
        val halfStrength = floatArrayOf(
            0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f,
            0.5f, 0.5f, 0.5f, 1f,
        )
        assertArrayEquals(identity, blendRgbMatrixWithIdentity(inverted, 0f), 0.0001f)
        assertArrayEquals(halfStrength, blendRgbMatrixWithIdentity(inverted, 0.5f), 0.0001f)
        assertArrayEquals(inverted, blendRgbMatrixWithIdentity(inverted, 1f), 0.0001f)
    }

    @Test
    fun timedEffectPresetSelectorOnlyOffersPresetsWithFrameTimeRenderers() {
        assertEquals(
            listOf(
                ClipCreativeEffectPreset.WARM,
                ClipCreativeEffectPreset.COOL,
                ClipCreativeEffectPreset.CINEMATIC,
                ClipCreativeEffectPreset.VIGNETTE,
                ClipCreativeEffectPreset.NEGATIVE,
                ClipCreativeEffectPreset.GRAYSCALE,
                ClipCreativeEffectPreset.SEPIA,
                ClipCreativeEffectPreset.FILM_FADE,
            ),
            clipTimedCreativeEffectPresets(),
        )
        assertFalse(ClipCreativeEffectPreset.ORIGINAL in clipTimedCreativeEffectPresets())
        assertFalse(ClipCreativeEffectPreset.SOFT_FOCUS in clipTimedCreativeEffectPresets())
    }

    @Test
    fun timedCreativeEffectMatrixIsIdentityOutsideTheIntervalAndScalesWarmTint() {
        val segment = ClipTimedEffectSegment(
            "timed-warm",
            ClipCreativeEffectPreset.WARM,
            50,
            1_000L,
            2_000L,
        )
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f,
        )

        assertArrayEquals(
            identity,
            activeClipTimedCreativeEffectMatrixAtUs(listOf(segment), 999_999L, 3_000L),
            0.0001f,
        )
        val active = activeClipTimedCreativeEffectMatrixAtUs(
            listOf(segment),
            presentationTimeUs = 1_000_000L,
            clipDurationMs = 3_000L,
        )
        assertEquals(1.04f, active[0], 0.0001f)
        assertEquals(1f, active[5], 0.0001f)
        assertEquals(0.94f, active[10], 0.0001f)
        assertEquals(1f, active[15], 0.0001f)
        assertArrayEquals(
            identity,
            activeClipTimedCreativeEffectMatrixAtUs(listOf(segment), 2_000_000L, 3_000L),
            0.0001f,
        )
    }

    @Test
    fun timedCreativeEffectMatrixUsesProjectClockAndComposesOverlappingLooks() {
        val segments = listOf(
            ClipTimedEffectSegment("a-warm", ClipCreativeEffectPreset.WARM, 50, 0L, 1_000L),
            ClipTimedEffectSegment("b-cool", ClipCreativeEffectPreset.COOL, 50, 0L, 1_000L),
        )

        val beforeClip = activeClipTimedCreativeEffectMatrixAtUs(
            segments = segments,
            presentationTimeUs = 9_999_999L,
            clipDurationMs = 2_000L,
            clipPresentationStartMs = 10_000L,
        )
        assertEquals(1f, beforeClip[0], 0.0001f)

        val active = activeClipTimedCreativeEffectMatrixAtUs(
            segments = segments,
            presentationTimeUs = 10_500_000L,
            clipDurationMs = 2_000L,
            clipPresentationStartMs = 10_000L,
        )
        assertEquals(0.9776f, active[0], 0.0002f)
        assertEquals(1f, active[5], 0.0001f)
        assertEquals(0.9776f, active[10], 0.0002f)
        assertEquals(1f, active[15], 0.0001f)
    }

    @Test
    fun timedCreativeEffectMatrixSupportsMonochromeAndVintageLooks() {
        val cases = listOf(
            ClipCreativeEffectPreset.NEGATIVE,
            ClipCreativeEffectPreset.GRAYSCALE,
            ClipCreativeEffectPreset.SEPIA,
            ClipCreativeEffectPreset.FILM_FADE,
            ClipCreativeEffectPreset.CINEMATIC,
        )
        cases.forEachIndexed { index, preset ->
            val matrix = activeClipTimedCreativeEffectMatrixAtUs(
                segments = listOf(ClipTimedEffectSegment("timed-$index", preset, 75, 0L, 1_000L)),
                presentationTimeUs = 500_000L,
                clipDurationMs = 1_000L,
            )
            assertEquals("Preset $preset must preserve alpha", 1f, matrix[15], 0.0001f)
            assertFalse(matrix.contentEquals(floatArrayOf(
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, 0f, 0f, 1f,
            )))
        }
    }


    @Test
    fun applyingCreativeEffectToAllClipsPreservesEachClipsManualAdjustments() {
        val first = ClipVisualAdjustments(
            brightness = 12,
            contrast = -8,
            saturation = 24,
            hueShiftDegrees = 30,
            creativeEffectPreset = ClipCreativeEffectPreset.WARM,
            creativeEffectIntensity = 25,
        )
        val source = ClipVisualAdjustments(
            brightness = -5,
            contrast = 17,
            saturation = -20,
            hueShiftDegrees = -45,
            creativeEffectPreset = ClipCreativeEffectPreset.SEPIA,
            creativeEffectIntensity = 42,
        )
        val third = ClipVisualAdjustments(
            brightness = 40,
            contrast = -35,
            saturation = 10,
            hueShiftDegrees = 90,
        )

        assertEquals(
            listOf(
                first.copy(
                    creativeEffectPreset = ClipCreativeEffectPreset.SEPIA,
                    creativeEffectIntensity = 42,
                ),
                source,
                third.copy(
                    creativeEffectPreset = ClipCreativeEffectPreset.SEPIA,
                    creativeEffectIntensity = 42,
                ),
            ),
            applyCreativeEffectToAllClipAdjustments(
                adjustments = listOf(first, source, third),
                source = source,
            ),
        )
        assertEquals(ClipCreativeEffectPreset.WARM, first.creativeEffectPreset)
    }

    @Test
    fun applyingOriginalCreativeEffectClearsLooksWithoutResettingManualAdjustments() {
        val first = ClipVisualAdjustments(
            brightness = 18,
            contrast = -12,
            saturation = 27,
            hueShiftDegrees = 45,
            creativeEffectPreset = ClipCreativeEffectPreset.COOL,
            creativeEffectIntensity = 38,
        )
        val source = ClipVisualAdjustments(
            brightness = -9,
            contrast = 11,
            saturation = -20,
            hueShiftDegrees = -30,
            creativeEffectPreset = ClipCreativeEffectPreset.ORIGINAL,
            creativeEffectIntensity = DEFAULT_CREATIVE_EFFECT_INTENSITY,
        )

        assertEquals(
            listOf(
                first.copy(
                    creativeEffectPreset = ClipCreativeEffectPreset.ORIGINAL,
                    creativeEffectIntensity = DEFAULT_CREATIVE_EFFECT_INTENSITY,
                ),
                source,
            ),
            applyCreativeEffectToAllClipAdjustments(listOf(first, source), source),
        )
    }

    @Test
    fun applyingCreativeEffectRejectsAnEmptyClipList() {
        assertNull(
            applyCreativeEffectToAllClipAdjustments(
                adjustments = emptyList(),
                source = ClipVisualAdjustments(creativeEffectPreset = ClipCreativeEffectPreset.CINEMATIC),
            ),
        )
    }


    @Test
    fun everyCreativeEffectPresetHasAUsefulDescriptionForTheEffectBrowser() {
        ClipCreativeEffectPreset.values().forEach { preset ->
            assertFalse("Missing effect description for ${preset.id}", preset.description.isBlank())
        }
    }

}
