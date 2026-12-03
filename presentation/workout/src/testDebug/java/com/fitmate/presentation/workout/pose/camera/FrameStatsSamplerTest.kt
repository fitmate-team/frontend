package com.fitmate.presentation.workout.pose.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class FrameStatsSamplerTest {
    @Test
    fun publishesActualCallbackRateAndMetadataAtHalfSecondIntervals() {
        val sampler = FrameStatsSampler()
        val first = sampler.receive(0L, 640, 480, 90)
        assertEquals(FrameStats(640, 480, 90, null, 1L), first)

        assertNull(sampler.receive(200_000_000L, 640, 480, 90))
        val next = sampler.receive(500_000_000L, 480, 640, 0)
        assertEquals(FrameStats(480, 640, 0, 4.0, 3L), next)

        assertNull(sampler.receive(900_000_000L, 480, 640, 0))
        val later = sampler.receive(1_500_000_000L, 480, 640, 0)
        assertEquals(FrameStats(480, 640, 0, 2.0, 5L), later)
    }

    @Test
    fun aNewSessionStartsWithItsOwnCount() {
        val first = FrameStatsSampler()
        first.receive(0L, 640, 480, 0)
        first.receive(500_000_000L, 640, 480, 0)

        val restarted = FrameStatsSampler().receive(900_000_000L, 640, 480, 0)
        assertEquals(1L, restarted?.totalFrames)
    }
}
