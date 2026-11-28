package com.vyrocut.app

/**
 * Collects horizontal movement for one timeline drag gesture.
 *
 * A new gesture always starts from zero. Finishing or cancelling closes the
 * gesture and discards its accumulated movement so a later gesture cannot
 * inherit stale pixels from an earlier pointer sequence.
 */
internal class TimelineDragAccumulator {
    private var isActive = false
    private var accumulatedPx = 0.0

    fun begin() {
        accumulatedPx = 0.0
        isActive = true
    }

    fun add(deltaPx: Float) {
        if (isActive && deltaPx.isFinite()) {
            accumulatedPx += deltaPx.toDouble()
        }
    }

    fun finish(): Float? {
        if (!isActive) return null
        val result = accumulatedPx.coerceIn(
            -Float.MAX_VALUE.toDouble(),
            Float.MAX_VALUE.toDouble(),
        ).toFloat()
        reset()
        return result
    }

    fun cancel() {
        reset()
    }

    private fun reset() {
        accumulatedPx = 0.0
        isActive = false
    }
}
