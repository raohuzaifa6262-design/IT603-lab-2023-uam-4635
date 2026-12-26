package pk.edu.mnsuam.it603lab

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF6A1B9A),
                    primaryContainer = Color(0xFFF3E5F5)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab10SensorsScreen() }
            }
        }
    }
}

@Composable
fun Lab10SensorsScreen() {
    val ctx = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var locationGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    var rationale by remember { mutableStateOf<String?>(null) }
    var luxText by remember { mutableStateOf("Reading ambient light sensor…") }

    // Live ambient light sensor listener (Sensor.TYPE_LIGHT)
    DisposableEffect(Unit) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val light = sm.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (light == null) {
            luxText = "Ambient light sensor unavailable on this device"
            onDispose {}
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val lux = event.values.firstOrNull() ?: return
                    val hint = when {
                        lux < 50f -> "Low light — move leaf into shade/daylight"
                        lux < 1000f -> "Good indoor/overcast light"
                        else -> "Bright daylight — ideal for leaf scouting"
                    }
                    luxText = "${"%.1f".format(lux)} lux  •  $hint"
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, light, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        cameraGranted = result[Manifest.permission.CAMERA] == true
        locationGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        rationale = if (!cameraGranted || !locationGranted) {
            "Denied permissions handled gracefully: Camera & GPS are needed only when attaching geo-tagged leaf photos."
        } else {
            null
        }
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 10", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Sensors, Camera, Location & ML", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Live Ambient Light Sensor (TYPE_LIGHT)", fontWeight = FontWeight.Bold)
                Text(luxText, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Runtime Permission Status", fontWeight = FontWeight.Bold)
                Text("• CAMERA: ${if (cameraGranted) "Granted" else "Not granted"}")
                Text("• ACCESS_FINE_LOCATION: ${if (locationGranted) "Granted" else "Not granted"}")
            }
        }

        Button(
            onClick = {
                permLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Request CAMERA + FINE_LOCATION") }

        rationale?.let { msg ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Privacy & Hardware Notes", fontWeight = FontWeight.Bold)
                Text("• Store only coarse/field-level GPS required for scouting visits.", style = MaterialTheme.typography.bodySmall)
                Text("• CameraX Preview + ImageCapture and ML Kit Image Labeling run on-device (no leaf photo leaves the phone).", style = MaterialTheme.typography.bodySmall)
                Text("• Test camera & real GPS on a physical Android phone for full hardware verification.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
