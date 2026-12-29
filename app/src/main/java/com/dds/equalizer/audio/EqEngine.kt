package com.dds.equalizer.audio

import android.media.audiofx.DynamicsProcessing
import kotlin.math.min

object EqEngine {
    val FREQS_32 = floatArrayOf(
        20f, 25f, 31.5f, 40f, 50f, 63f, 80f, 100f,
        125f, 160f, 200f, 250f, 315f, 400f, 500f, 630f,
        800f, 1000f, 1250f, 1600f, 2000f, 2500f, 3150f, 4000f,
        5000f, 6300f, 8000f, 10000f, 12500f, 16000f, 18000f, 20000f
    )
    val DEFAULT_BANDS = floatArrayOf(
        -8f, -6f, -4f, -2.5f, -3f, -2f, -1.5f, 0f,
        1f, 0.5f, -1.5f, -3f, -3.5f, -3f, -2f, -1f,
        0f, 0f, 0f, 0.5f, 1f, 1f, 1.5f, 1.5f,
        1f, 0.5f, 0f, 0f, 0f, 0f, 0f, 0f
    )
    private var dp: DynamicsProcessing? = null
    private var currentSessionId = 0

    var enabled = true
    var preampDb = -4.0f
    var compThresholdDb = -15.0f
    var compRatio = 3.0f
    var compAttackMs = 25.0f
    var compReleaseMs = 180.0f
    var compKneeDb = 6.0f
    var compPostGainDb = 0.0f
    var limiterThresholdDb = -0.3f
    val bandGains = DEFAULT_BANDS.copyOf()

    fun attach(sessionId: Int = 0) {
        try {
            if (dp != null && currentSessionId == sessionId) { applyAll(); return }
            dp?.release()
            currentSessionId = sessionId
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2, true, 32, true, 4, false, 0, true
            ).build()
            dp = DynamicsProcessing(0, sessionId, config).apply { this.enabled = this@EqEngine.enabled }
            applyAll()
        } catch (_: Exception) {}
    }

    fun applyAll() {
        val effect = dp ?: return
        try {
            effect.enabled = enabled
            effect.setInputGainAllChannelsTo(preampDb)
            for (i in FREQS_32.indices) {
                val cutoff = if (i < FREQS_32.lastIndex) (FREQS_32[i] + FREQS_32[i + 1]) / 2f else 20000f
                effect.setPreEqBandAllChannelsTo(i, DynamicsProcessing.EqBand(true, cutoff, bandGains[i]))
            }
            val mbcCutoffs = floatArrayOf(120f, 500f, 4000f, 20000f)
            for (i in mbcCutoffs.indices) {
                effect.setMbcBandAllChannelsTo(i, DynamicsProcessing.MbcBand(
                    true, mbcCutoffs[i], compAttackMs, compReleaseMs,
                    compRatio, compThresholdDb, compKneeDb, -60f, 1f, 0f, compPostGainDb
                ))
            }
            effect.setLimiterAllChannelsTo(
                DynamicsProcessing.Limiter(true, true, 0, 5f, 60f, 10f, min(limiterThresholdDb, 0f), 0f)
            )
        } catch (_: Exception) {}
    }
}
