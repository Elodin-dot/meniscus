package com.elodin.meniscus

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The first screen Android opens.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // draw behind the status bar, near the camera
        setContent { DeviceReport() }
    }
}

// Shows what the app can learn about this phone.
@Composable
fun DeviceReport() {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val cutout = WindowInsets.displayCutout
    // These change when Android reports the cutout, which refreshes the text.
    val top = cutout.getTop(density)
    val left = cutout.getLeft(density, direction)
    val right = cutout.getRight(density, direction)

    val camera = remember(top, left, right) {
        val rect = if (Build.VERSION.SDK_INT >= 28) {
            view.rootWindowInsets?.displayCutout?.boundingRects?.firstOrNull()
        } else null

        if (rect == null) {
            "No cutout reported"
        } else {
            val width = view.rootView.width
            val side = when {
                rect.centerX() < width / 3 -> "left"
                rect.centerX() > width * 2 / 3 -> "right"
                else -> "centre"
            }
            "Camera: $side\nArea: ${rect.toShortString()}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0A1A))
            .safeDrawingPadding() // keep text clear of the camera and bars
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Meniscus", color = Color(0xFFB49CFF), fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Phone: ${Build.MANUFACTURER} ${Build.MODEL}", color = Color.White)
        Text("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", color = Color.White)
        Text(camera, color = Color.White)
        Text(
            "To show the Drop, turn on Meniscus Drop in Accessibility settings. " +
                "It only draws the Drop. It does not read your screen.",
            color = Color.White
        )
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }) { Text("Open Accessibility settings") }
    }
}
