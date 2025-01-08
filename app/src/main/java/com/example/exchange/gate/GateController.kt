package com.example.exchange.gate

import android.content.Context
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.facesdk.facerecognitionsdk.kit.CameraFrameUtils
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome

/**
 * Turns a camera stream into occasional decisions for the withdrawal screen.
 * Frames are dropped on purpose: one engine call at a time, never faster than FRAME_GAP_MS.
 */
class GateController(
    context: Context,
    private val onDecision: (String) -> Unit,
) : ImageAnalysis.Analyzer {

    private val gallery = FaceGallery.get(context.applicationContext)
    private val lastSeen = HashMap<Any, Long>()
    @Volatile private var busy = false
    private var lastRun = 0L

    override fun analyze(image: ImageProxy) {
        val now = SystemClock.elapsedRealtime()
        if (busy || now - lastRun < Policy.FRAME_GAP_MS || !FaceEngine.isReady()) {
            image.close()
            return
        }
        lastRun = now
        busy = true
        val frame = try {
            CameraFrameUtils.fromImageProxy(image, backCamera = false)
        } finally {
            image.close()
        }
        FaceEngine.worker.execute {
            try {
                decide(frame, now)
            } finally {
                busy = false
            }
        }
    }

    private fun decide(frame: android.graphics.Bitmap, now: Long) {
        when (val outcome = gallery.identify(frame, Policy.limits, livenessOn = true)) {
            is IdentifyOutcome.Rejected -> onDecision("...")
            is IdentifyOutcome.Done -> {
                val best = outcome.result.primary?.best
                if (best == null || !Policy.limits.matches(best.similarity)) {
                    onDecision("No match")
                    return
                }
                val last = lastSeen[best.id] ?: 0L
                if (now - last < Policy.COOLDOWN_SEC * 1000L) return
                lastSeen[best.id] = now
                onDecision("Welcome, ${best.name}")
            }
        }
    }
}
