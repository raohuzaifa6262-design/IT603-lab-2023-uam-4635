package pk.edu.mnsuam.it603lab

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

private fun createCaptureFile(ctx: Context): File {
    val dir = File(ctx.filesDir, "captures").apply { mkdirs() }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return File(dir, "leaf_$stamp.jpg")
}

private fun decodeScaledBitmap(file: File, maxDim: Int = 960): Bitmap? {
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    return BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample }
    )
}

private fun analyzeLeafGreenness(bmp: Bitmap): String {
    val stepX = maxOf(1, bmp.width / 40)
    val stepY = maxOf(1, bmp.height / 40)
    var greenPixels = 0
    var total = 0
    var y = 0
    while (y < bmp.height) {
        var x = 0
        while (x < bmp.width) {
            val c = bmp.getPixel(x, y)
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            if (g > r + 10 && g > b + 10) greenPixels++
            total++
            x += stepX
        }
        y += stepY
    }
    val pct = if (total > 0) (greenPixels * 100) / total else 0
    val label = when {
        pct >= 35 -> "Healthy green foliage detected"
        pct >= 12 -> "Partial foliage / mixed background"
        else -> "Low green area (retake closer to leaf)"
    }
    return "$label  •  Green pixels: $pct%"
}

@SuppressLint("MissingPermission")
private fun fetchLocation(ctx: Context, onResult: (String) -> Unit) {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val bestLast: Location? = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    ).mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }

    if (bestLast != null) {
        onResult(formatLocation(bestLast))
    }

    val provider = when {
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> {
            if (bestLast == null) onResult("GPS/Network location disabled — enable Location in Settings")
            return
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val signal = CancellationSignal()
        runCatching {
            lm.getCurrentLocation(provider, signal, ContextCompat.getMainExecutor(ctx)) { loc ->
                if (loc != null) onResult(formatLocation(loc))
                else if (bestLast == null) onResult("Waiting for GPS fix (step near a window or mock GPS in emulator)")
            }
        }.onFailure {
            if (bestLast == null) onResult("Location error: ${it.message}")
        }
    } else if (bestLast == null) {
        onResult("No cached location yet — turn on GPS and try again")
    }
}

private fun formatLocation(loc: Location): String {
    val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(loc.time))
    return "Lat: ${"%.5f".format(loc.latitude)}, Lng: ${"%.5f".format(loc.longitude)} (±${loc.accuracy.toInt()}m, $ts)"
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
    var locationText by remember { mutableStateOf("Tap \"Get GPS Location\" to tag visit coordinates") }
    var capturedFile by remember { mutableStateOf<File?>(null) }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var leafCheckText by remember { mutableStateOf<String?>(null) }
    var captureStatus by remember { mutableStateOf("No photo captured yet") }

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

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingFile
        if (saved && file != null && file.exists()) {
            capturedFile = file
            val bmp = decodeScaledBitmap(file)
            capturedBitmap = bmp
            leafCheckText = bmp?.let(::analyzeLeafGreenness)
            captureStatus = "Saved: captures/${file.name}"
            if (locationGranted) {
                fetchLocation(ctx) { locationText = it }
            }
        } else {
            captureStatus = "Capture cancelled"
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
        if (locationGranted) fetchLocation(ctx) { locationText = it }
    }

    fun launchCameraCapture() {
        val file = createCaptureFile(ctx)
        pendingFile = file
        val uri: Uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        takePictureLauncher.launch(uri)
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 10", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Camera, GPS, Sensors & Leaf Check", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        // 1. Live ambient light sensor
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ambient Light Sensor (TYPE_LIGHT)", fontWeight = FontWeight.Bold)
                Text(luxText, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // 2. Permissions & GPS readout
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Permissions & Location Tag", fontWeight = FontWeight.Bold)
                Text("• CAMERA: ${if (cameraGranted) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall)
                Text("• ACCESS_FINE_LOCATION: ${if (locationGranted) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text(locationText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }

        if (!cameraGranted || !locationGranted) {
            Button(
                onClick = {
                    permLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Request CAMERA + FINE_LOCATION") }
        }

        rationale?.let { msg ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
        }

        // 3. Real Camera Capture & GPS Tagging Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = ::launchCameraCapture,
                enabled = cameraGranted,
                modifier = Modifier.weight(1f)
            ) { Text("Take Leaf Photo") }
            OutlinedButton(
                onClick = { fetchLocation(ctx) { locationText = it } },
                enabled = locationGranted,
                modifier = Modifier.weight(1f)
            ) { Text("Get GPS Location") }
        }

        // 4. Captured photo preview + on-device greenness analysis
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Captured Photo & On-Device Check", fontWeight = FontWeight.Bold)
                Text(captureStatus, style = MaterialTheme.typography.bodySmall)
                capturedBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Captured crop leaf photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                leafCheckText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Privacy & ML Note", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text("• Photos are saved locally inside app storage (captures/) with FileProvider.", style = MaterialTheme.typography.bodySmall)
                Text("• Current check uses on-device green-pixel ratio (zero extra download); for Google ML Kit Image Labeling, add com.google.mlkit:image-labeling.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
