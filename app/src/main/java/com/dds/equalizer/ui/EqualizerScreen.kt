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
    var threshold by remember { mutableFloatStateOf(EqEngine.compThresholdDb) }
    var ratio by remember { mutableFloatStateOf(EqEngine.compRatio) }
    var attack by remember { mutableFloatStateOf(EqEngine.compAttackMs) }
    var release by remember { mutableFloatStateOf(EqEngine.compReleaseMs) }
    var gains by remember { mutableStateOf(EqEngine.bandGains.copyOf()) }

    Column(Modifier.fillMaxSize().background(BgDark).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("DDS EQUALIZER", color = AccentCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Switch(checked = enabled, onCheckedChange = { enabled = it; EqEngine.enabled = it; EqEngine.applyAll() })
        }
        Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, colors = ButtonDefaults.buttonColors(CardDark), modifier = Modifier.fillMaxWidth()) {
            Text("Aktifkan Izin Deteksi Global (YouTube)", color = Color.White)
        }
        ControlCard("Preamp & Headroom") {
            ParamSlider("Preamp", preamp, -15f..15f, "dB") { preamp = it; EqEngine.preampDb = it; EqEngine.applyAll() }
        }
        ControlCard("Graphic EQ 32-Band (Subtractive Default)") {
            Row(Modifier.horizontalScroll(rememberScrollState()).height(210.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EqEngine.FREQS_32.forEachIndexed { idx, freq ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
                        Text(String.format("%.1f", gains[idx]), color = AccentCyan, fontSize = 9.sp)
                        VerticalSlider(gains[idx], { val n = gains.copyOf(); n[idx] = it; gains = n; EqEngine.bandGains[idx] = it; EqEngine.applyAll() }, -15f..15f, Modifier.weight(1f))
                        Text(if (freq >= 1000f) "${(freq / 1000f).let { if (it % 1f == 0f) it.toInt() else it }}k" else freq.toInt().toString(), color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }
        ControlCard("Compressor & Limiter (-0.3 dBFS)") {
            ParamSlider("Threshold", threshold, -60f..0f, "dB") { threshold = it; EqEngine.compThresholdDb = it; EqEngine.applyAll() }
            ParamSlider("Ratio", ratio, 1f..20f, ":1") { ratio = it; EqEngine.compRatio = it; EqEngine.applyAll() }
            ParamSlider("Attack", attack, 0.1f..100f, "ms") { attack = it; EqEngine.compAttackMs = it; EqEngine.applyAll() }
            ParamSlider("Release", release, 10f..1000f, "ms") { release = it; EqEngine.compReleaseMs = it; EqEngine.applyAll() }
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
private fun ParamSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, unit: String, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(label, color = Color.LightGray, fontSize = 12.sp)
            Text(String.format("%.1f %s", value, unit), color = AccentCyan, fontSize = 12.sp)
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
