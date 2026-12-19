package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimelineDragAccumulatorTest {
    @Test
    fun beginStartsANewGestureWithoutPreviousMovement() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(12f)
        assertEquals(12f, accumulator.finish())

        accumulator.begin()
        accumulator.add(3.5f)
        assertEquals(3.5f, accumulator.finish())
    }

    @Test
    fun beginningAgainDuringAnActiveGestureDiscardsThePreviousPointerSequence() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(18f)
        accumulator.add(-4f)

        // A replacement pointer sequence must not inherit the abandoned drag.
        accumulator.begin()
        accumulator.add(2.5f)

        assertEquals(2.5f, accumulator.finish())
        assertNull(accumulator.finish())
    }

    @Test
    fun cancelDiscardsPartialMovementBeforeTheNextGesture() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(40f)
        accumulator.cancel()

        accumulator.begin()
        accumulator.add(-6f)
        assertEquals(-6f, accumulator.finish())
    }

    @Test
    fun finishReturnsTheSumAndClosesTheGesture() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(1.25f)
        accumulator.add(-0.5f)
        accumulator.add(3.25f)

        assertEquals(4f, accumulator.finish())
        assertNull(accumulator.finish())
        accumulator.add(100f)
        assertNull(accumulator.finish())
    }

    @Test
    fun nonFinitePointerDeltasDoNotPoisonTheGesture() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(Float.NaN)
        accumulator.add(Float.POSITIVE_INFINITY)
        accumulator.add(Float.NEGATIVE_INFINITY)
        accumulator.add(7f)

        assertEquals(7f, accumulator.finish())
    }

    @Test
    fun veryLargeMovementSaturatesToFiniteFloatBounds() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(Float.MAX_VALUE)
        accumulator.add(Float.MAX_VALUE)

        assertEquals(Float.MAX_VALUE, accumulator.finish())
    }

    @Test
    fun largePointerExcursionsRemainReversibleUntilTheGestureFinishes() {
        val accumulator = TimelineDragAccumulator()

        accumulator.begin()
        accumulator.add(Float.MAX_VALUE)
        accumulator.add(Float.MAX_VALUE)
        accumulator.add(-Float.MAX_VALUE)
        assertEquals(Float.MAX_VALUE, accumulator.finish())

        accumulator.begin()
        accumulator.add(-Float.MAX_VALUE)
        accumulator.add(-Float.MAX_VALUE)
        accumulator.add(Float.MAX_VALUE)
        assertEquals(-Float.MAX_VALUE, accumulator.finish())
    }
}
