package com.fitmate.presentation.workout.pose.camera

internal data class FrameStats(
    val width: Int,
    val height: Int,
    val rotationDegrees: Int,
    val receivedFps: Double?,
    val totalFrames: Long
)

internal class FrameStatsSampler {
    private var windowStartNanos: Long? = null
    private var windowFrames = 0L
    private var totalFrames = 0L

    // 호출 시각은 분석 콜백 진입 시점의 단조 증가 시계다.
    fun receive(nowNanos: Long, width: Int, height: Int, rotationDegrees: Int): FrameStats? {
        totalFrames++
        val start = windowStartNanos
        if (start == null) {
            windowStartNanos = nowNanos
            return FrameStats(width, height, rotationDegrees, null, totalFrames)
        }

        windowFrames++
        val elapsed = nowNanos - start
        if (elapsed < 500_000_000L) return null

        val fps = windowFrames * 1_000_000_000.0 / elapsed
        windowStartNanos = nowNanos
        windowFrames = 0L
        return FrameStats(width, height, rotationDegrees, fps, totalFrames)
    }
}
