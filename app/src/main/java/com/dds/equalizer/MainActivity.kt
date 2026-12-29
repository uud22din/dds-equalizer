package com.dds.equalizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.dds.equalizer.audio.EqEngine
import com.dds.equalizer.ui.EqualizerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EqEngine.attach(0)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { EqualizerScreen() } }
    }
}
