package com.dds.equalizer.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dds.equalizer.audio.EqEngine

private val BgDark = Color(0xFF101214)
private val CardDark = Color(0xFF1B1F24)
private val AccentCyan = Color(0xFF00D4FF)

@Composable
fun EqualizerScreen() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(EqEngine.enabled) }
    var preamp by remember { mutableFloatStateOf(EqEngine.preampDb) }
    var balance by remember { mutableFloatStateOf(EqEngine.balance) }
    var attack by remember { mutableFloatStateOf(EqEngine.compAttackMs) }
    var release by remember { mutableFloatStateOf(EqEngine.compReleaseMs) }
    var ratio by remember { mutableFloatStateOf(EqEngine.compRatio) }
    var freq by remember { mutableFloatStateOf(EqEngine.compFreqHz) }
    var threshold by remember { mutableFloatStateOf(EqEngine.compThresholdDb) }
    var postGain by remember { mutableFloatStateOf(EqEngine.compPostGainDb) }
    var knee by remember { mutableFloatStateOf(EqEngine.compKneeDb) }
    var expandRatio by remember { mutableFloatStateOf(EqEngine.compExpandRatio) }
    var noiseGate by remember { mutableFloatStateOf(EqEngine.compNoiseGateDb) }
    var preGain by remember { mutableFloatStateOf(EqEngine.compPreGainDb) }
    var gains by remember { mutableStateOf(EqEngine.bandGains.copyOf()) }

    fun resetUi() {
        EqEngine.resetAll()
        preamp = EqEngine.preampDb; balance = EqEngine.balance
        attack = EqEngine.compAttackMs; release = EqEngine.compReleaseMs
        ratio = EqEngine.compRatio; freq = EqEngine.compFreqHz
        threshold = EqEngine.compThresholdDb; postGain = EqEngine.compPostGainDb
        knee = EqEngine.compKneeDb; expandRatio = EqEngine.compExpandRatio
        noiseGate = EqEngine.compNoiseGateDb; preGain = EqEngine.compPreGainDb
        gains = EqEngine.bandGains.copyOf()
    }

    Column(Modifier.fillMaxSize().background(BgDark).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("DDS EQUALIZER", color = AccentCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { resetUi() }) { Text("Setel Ulang", color = AccentCyan, fontSize = 12.sp) }
                Switch(checked = enabled, onCheckedChange = { enabled = it; EqEngine.enabled = it; EqEngine.applyAll() })
            }
        }
        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            colors = ButtonDefaults.buttonColors(CardDark), modifier = Modifier.fillMaxWidth()
        ) { Text("Izin Audio Global (YouTube, Musik, mpvEx)", color = Color.White) }

        ControlCard("Preamp & Keseimbangan") {
            ParamSlider("Preamp", preamp, -15f..15f, "dB") { preamp = it; EqEngine.preampDb = it; EqEngine.applyAll() }
            ParamSlider("Keseimbangan", balance, -1f..1f, "", "%.2f") { balance = it; EqEngine.balance = it; EqEngine.applyAll() }
        }
        ControlCard("Graphic EQ 32-Band") {
            Row(Modifier.horizontalScroll(rememberScrollState()).height(210.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EqEngine.FREQS_32.forEachIndexed { idx, f ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
                        Text(String.format("%.1f", gains[idx]), color = AccentCyan, fontSize = 9.sp)
                        VerticalSlider(gains[idx], { val n = gains.copyOf(); n[idx] = it; gains = n; EqEngine.bandGains[idx] = it; EqEngine.applyAll() }, -15f..15f, Modifier.weight(1f))
                        Text(if (f >= 1000f) "${(f / 1000f).let { if (it % 1f == 0f) it.toInt() else it }}k" else f.toInt().toString(), color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }
        ControlCard("Kompresor Utama") {
            ParamSlider("Attack", attack, 0.1f..100f, "ms") { attack = it; EqEngine.compAttackMs = it; EqEngine.applyAll() }
            ParamSlider("Release", release, 10f..1000f, "ms") { release = it; EqEngine.compReleaseMs = it; EqEngine.applyAll() }
            ParamSlider("Rasio", ratio, 1f..20f, ":1") { ratio = it; EqEngine.compRatio = it; EqEngine.applyAll() }
            ParamSlider("Frekuensi", freq, 20f..20000f, "Hz", "%.0f") { freq = it; EqEngine.compFreqHz = it; EqEngine.applyAll() }
            ParamSlider("Threshold", threshold, -60f..0f, "dB") { threshold = it; EqEngine.compThresholdDb = it; EqEngine.applyAll() }
            ParamSlider("Gain (Output)", postGain, -15f..30f, "dB") { postGain = it; EqEngine.compPostGainDb = it; EqEngine.applyAll() }
        }
        ControlCard("Kompresor Lanjutan") {
            ParamSlider("Knee", knee, 0f..24f, "dB") { knee = it; EqEngine.compKneeDb = it; EqEngine.applyAll() }
            ParamSlider("Rasio Expand", expandRatio, 1f..10f, "") { expandRatio = it; EqEngine.compExpandRatio = it; EqEngine.applyAll() }
            ParamSlider("Noise Gate", noiseGate, -90f..0f, "dB") { noiseGate = it; EqEngine.compNoiseGateDb = it; EqEngine.applyAll() }
            ParamSlider("Pre-gain", preGain, -15f..15f, "dB") { preGain = it; EqEngine.compPreGainDb = it; EqEngine.applyAll() }
        }
    }
}

@Composable
private fun ControlCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(CardDark, MaterialTheme.shapes.medium).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun ParamSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, unit: String, fmt: String = "%.1f", onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(label, color = Color.LightGray, fontSize = 12.sp)
            Text(String.format("$fmt %s", value, unit).trim(), color = AccentCyan, fontSize = 12.sp)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun VerticalSlider(value: Float, onValueChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>, modifier: Modifier = Modifier) {
    Slider(
        value = value, onValueChange = onValueChange, valueRange = valueRange,
        modifier = modifier.graphicsLayer { rotationZ = 270f; transformOrigin = TransformOrigin(0f, 0f) }
            .layout { m, c ->
                val p = m.measure(Constraints(c.minHeight, c.maxHeight, c.minWidth, c.maxHeight))
                layout(p.height, p.width) { p.place(-p.width, 0) }
            }
    )
}
