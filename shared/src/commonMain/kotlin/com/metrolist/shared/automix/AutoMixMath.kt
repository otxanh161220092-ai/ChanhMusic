package com.metrolist.shared.automix

import kotlin.math.abs

/** Pure math for automix sync. No platform code. Written from the formulas in the plan. */

const val MAX_SPEED_CHANGE_PER_TRACK = 0.04

data class SyncPlan(
    val targetBpm: Double,
    val outgoingSpeed: Double,
    val incomingSpeed: Double,
    val syncEnabled: Boolean,
)

/** BPM đích = trung bình cộng; mỗi bài đổi một nửa phần chênh lệch. */
fun planSync(outgoingBpm: Double, incomingBpm: Double, outgoingConfidence: Double, incomingConfidence: Double, minConfidence: Double = 0.5): SyncPlan {
    val target = (outgoingBpm + incomingBpm) / 2.0
    val outSpeed = target / outgoingBpm
    val inSpeed = target / incomingBpm
    val okBpm = outgoingBpm > 0 && incomingBpm > 0
    val okConfidence = outgoingConfidence >= minConfidence && incomingConfidence >= minConfidence
    val okSpeed = abs(outSpeed - 1.0) <= MAX_SPEED_CHANGE_PER_TRACK && abs(inSpeed - 1.0) <= MAX_SPEED_CHANGE_PER_TRACK
    val enabled = okBpm && okConfidence && okSpeed
    return SyncPlan(
        targetBpm = if (okBpm) target else 0.0,
        outgoingSpeed = if (enabled) outSpeed else 1.0,
        incomingSpeed = if (enabled) inSpeed else 1.0,
        syncEnabled = enabled,
    )
}

/**
 * Độ lệch (giây) cần dịch điểm bắt đầu của bài vào để downbeat của nó trùng downbeat bài ra.
 * [outDownbeatAtFade] và [inFirstDownbeat] tính theo giây trên thời gian gốc của từng bài.
 * [inSpeed] là tốc độ bài vào sau khi đổi, dùng để quy đổi khoảng cách beat.
 */
fun phaseOffsetSeconds(outDownbeatAtFade: Double, inFirstDownbeat: Double, inBeatInterval: Double, inSpeed: Double): Double {
    if (inBeatInterval <= 0 || inSpeed <= 0) return 0.0
    val scaledInterval = inBeatInterval / inSpeed
    val raw = (outDownbeatAtFade - inFirstDownbeat / inSpeed) % scaledInterval
    return if (raw < 0) raw + scaledInterval else raw
}
