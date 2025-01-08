package com.example.exchange.gate

import com.facesdk.facerecognitionsdk.kit.FaceLimits

/**
 * Exchange selfie step: the numbers that decide what counts as a pass.
 * These are starting points. Tune them on photos from the devices you will really use.
 */
object Policy {
    const val MATCH = 0.85f
    const val LIVENESS = 0.70f
    const val COOLDOWN_SEC = 30
    const val MAX_FAILS = 3
    const val FRAME_GAP_MS = 600L
    const val NOUN = "trader"
    const val ID_LABEL = "account id"

    val limits = FaceLimits(match = MATCH, liveness = LIVENESS)
}
