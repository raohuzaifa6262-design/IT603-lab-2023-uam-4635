package pk.edu.mnsuam.it603lab

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Manual Lab 2: Activity Lifecycle, Implicit Intents & Multi-screen Navigation with typed routes
sealed interface Lab2Route {
    data object Home : Lab2Route
    data object CropList : Lab2Route
    data class CropDetail(val cropId: Int) : Lab2Route
}

data class CropInfo(val id: Int, val name: String, val season: String, val advisory: String)

private val sampleCrops = listOf(
    CropInfo(1, "Wheat", "Rabi", "Irrigate at crown-root initiation (20–25 days after sowing)."),
    CropInfo(2, "Cotton", "Kharif", "Scout weekly for whitefly and pink bollworm early morning."),
    CropInfo(3, "Rice", "Kharif", "Maintain 2–3 cm standing water during vegetative growth."),
    CropInfo(4, "Maize", "Spring / Autumn", "Apply split nitrogen dose at knee-height stage.")
)

class MainActivity : ComponentActivity() {
    private val lifecycleLog = mutableStateListOf<String>()

    private fun recordEvent(name: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val entry = "$ts  →  $name"
        Log.d("LifeCycle", entry)
        lifecycleLog.add(0, entry)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recordEvent("onCreate (savedState=${savedInstanceState != null})")
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1565C0),
                    primaryContainer = Color(0xFFE3F2FD),
                    background = Color(0xFFF6F9FC)
                )
            ) {
                Lab2App(lifecycleLog)
            }
        }
    }

    override fun onStart() { super.onStart(); recordEvent("onStart") }
    override fun onResume() { super.onResume(); recordEvent("onResume") }
    override fun onPause() { super.onPause(); recordEvent("onPause") }
    override fun onStop() { super.onStop(); recordEvent("onStop") }
    override fun onDestroy() { recordEvent("onDestroy"); super.onDestroy() }
}

@Composable
fun Lab2App(lifecycleLog: List<String>) {
    val context = LocalContext.current
    // Explicit back stack mimicking typed-route NavController behavior
    val backStack = rememberSaveable(
        saver = listSaver(
            save = { stack ->
                stack.map {
                    when (it) {
                        Lab2Route.Home -> "H"
                        Lab2Route.CropList -> "L"
                        is Lab2Route.CropDetail -> "D:${it.cropId}"
                    }
                }
            },
            restore = { list ->
                mutableStateListOf<Lab2Route>().apply {
                    list.forEach {
                        when {
                            it == "H" -> add(Lab2Route.Home)
                            it == "L" -> add(Lab2Route.CropList)
                            it.startsWith("D:") -> add(Lab2Route.CropDetail(it.removePrefix("D:").toInt()))
                        }
                    }
                }
            }
        )
    ) { mutableStateListOf<Lab2Route>(Lab2Route.Home) }

    val current = backStack.lastOrNull() ?: Lab2Route.Home
    BackHandler(enabled = backStack.size > 1) { backStack.removeAt(backStack.lastIndex) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(16.dp)
    ) {
        Text("IT-603 • Lab 02", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            "Lifecycle, Intents & Navigation",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Back stack depth: ${backStack.size}  •  Route: ${current::class.simpleName}" +
                if (current is Lab2Route.CropDetail) "(cropId=${current.cropId})" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        when (current) {
            Lab2Route.Home -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:080017000"))
                            context.startActivity(dial)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Dial Helpline") }
                    OutlinedButton(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Kissan Helpline: 0800-17000 — Irrigate wheat 20–25 days after sowing.")
                            }
                            context.startActivity(Intent.createChooser(share, "Share Crop Tip"))
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Share Tip") }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { backStack.add(Lab2Route.CropList) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open Crop List (Navigate)") }
                Spacer(Modifier.height(16.dp))
                Text("Activity Lifecycle Log (tag: LifeCycle)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    LazyColumn(Modifier.padding(12.dp)) {
                        items(lifecycleLog) { line ->
                            Text(line, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }

            Lab2Route.CropList -> {
                Text("Select a crop (passes cropId only)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sampleCrops, key = { it.id }) { crop ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { backStack.add(Lab2Route.CropDetail(crop.id)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("${crop.name}  (ID: ${crop.id})", fontWeight = FontWeight.Bold)
                                Text("Season: ${crop.season}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { backStack.removeAt(backStack.lastIndex) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("← Back to Home") }
            }

            is Lab2Route.CropDetail -> {
                val crop = sampleCrops.firstOrNull { it.id == current.cropId } ?: sampleCrops.first()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("CropDetail Screen", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(crop.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Route arg cropId = ${crop.id}  •  Season: ${crop.season}")
                        Spacer(Modifier.height(12.dp))
                        Text(crop.advisory, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = { backStack.removeAt(backStack.lastIndex) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("← Back to Crop List") }
            }
        }
    }
}
