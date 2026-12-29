package com.dds.equalizer.audio

import android.media.audiofx.DynamicsProcessing
import kotlin.math.max
import kotlin.math.min

object EqEngine {
    val FREQS_32 = floatArrayOf(
        20f, 25f, 31.5f, 40f, 50f, 63f, 80f, 100f,
        125f, 160f, 200f, 250f, 315f, 400f, 500f, 630f,
        800f, 1000f, 1250f, 1600f, 2000f, 2500f, 3150f, 4000f,
        5000f, 6300f, 8000f, 10000f, 12500f, 16000f, 18000f, 20000f
    )
    private var dp: DynamicsProcessing? = null
    private var currentSessionId = 0

    var enabled = true
    var preampDb = 0.0f
    var balance = 0.0f
    var compAttackMs = 10.0f
    var compReleaseMs = 100.0f
    var compRatio = 2.0f
    var compFreqHz = 20000.0f
    var compThresholdDb = -15.0f
    var compPostGainDb = 0.0f
    var compKneeDb = 4.0f
    var compExpandRatio = 1.0f
    var compNoiseGateDb = -90.0f
    var compPreGainDb = 0.0f
    var limiterThresholdDb = -0.3f
    val bandGains = FloatArray(32) { 0f }

    fun resetAll() {
        preampDb = 0.0f; balance = 0.0f
        compAttackMs = 10.0f; compReleaseMs = 100.0f; compRatio = 1.0f
        compFreqHz = 20000.0f; compThresholdDb = 0.0f; compPostGainDb = 0.0f
        compKneeDb = 0.0f; compExpandRatio = 1.0f; compNoiseGateDb = -90.0f; compPreGainDb = 0.0f
        for (i in bandGains.indices) bandGains[i] = 0f
        applyAll()
    }

    fun attach(sessionId: Int = 0) {
        try {
            if (dp != null && currentSessionId == sessionId) { applyAll(); return }
            dp?.release(); currentSessionId = sessionId
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2, true, 32, true, 1, false, 0, true
            ).build()
            dp = DynamicsProcessing(0, sessionId, config).apply { this.enabled = this@EqEngine.enabled }
            applyAll()
        } catch (_: Exception) {}
    }

    fun applyAll() {
        val effect = dp ?: return
        try {
            effect.enabled = enabled
            effect.setInputGainbyChannelIndex(0, preampDb - max(0f, balance) * 24f)
            effect.setInputGainbyChannelIndex(1, preampDb - max(0f, -balance) * 24f)
            for (i in FREQS_32.indices) {
                val cutoff = if (i < FREQS_32.lastIndex) (FREQS_32[i] + FREQS_32[i + 1]) / 2f else 20000f
                effect.setPreEqBandAllChannelsTo(i, DynamicsProcessing.EqBand(true, cutoff, bandGains[i]))
            }
            effect.setMbcBandAllChannelsTo(0, DynamicsProcessing.MbcBand(
                true, compFreqHz, compAttackMs, compReleaseMs, compRatio, compThresholdDb,
                compKneeDb, compNoiseGateDb, compExpandRatio, compPreGainDb, compPostGainDb
            ))
            effect.setLimiterAllChannelsTo(
                DynamicsProcessing.Limiter(true, true, 0, 5f, 60f, 10f, min(limiterThresholdDb, 0f), 0f)
            )
        } catch (_: Exception) {}
    }
}
