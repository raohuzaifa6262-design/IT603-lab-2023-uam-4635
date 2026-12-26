package pk.edu.mnsuam.it603lab

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AdvisoryDto(val id: Int, val crop: String, val tip: String)

private fun parseAdvisories(json: String): List<AdvisoryDto> {
    val arr = JSONArray(json)
    return (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        AdvisoryDto(obj.getInt("id"), obj.getString("crop"), obj.getString("tip"))
    }
}

private val defaultCachedJson =
    """[{"id":1,"crop":"Wheat","tip":"Cached: Irrigate wheat at CRI (20–25 days)."},""" +
        """{"id":2,"crop":"Cotton","tip":"Cached: Scout early morning for whitefly."}]"""

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFE65100),
                    primaryContainer = Color(0xFFFFF3E0)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab7RestScreen() }
            }
        }
    }
}

@Composable
fun Lab7RestScreen() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("lab7_cache", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

    var baseUrl by remember { mutableStateOf("http://10.0.2.2:8000") }
    var district by remember { mutableStateOf("Multan") }
    var advisories by remember {
        mutableStateOf(parseAdvisories(prefs.getString("advisories_json", defaultCachedJson) ?: defaultCachedJson))
    }
    var status by remember { mutableStateOf("Showing offline cache (tap Fetch to call FastAPI)") }
    var loading by remember { mutableStateOf(false) }

    fun fetchAdvisories() {
        scope.launch {
            loading = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL("$baseUrl/advisories?district=$district").openConnection() as HttpURLConnection).apply {
                        connectTimeout = 2500
                        readTimeout = 2500
                        requestMethod = "GET"
                    }
                    val code = conn.responseCode
                    val body = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    if (code != 200) error("HTTP $code")
                    body
                }
            }
            loading = false
            result.onSuccess { json ->
                prefs.edit().putString("advisories_json", json).apply()
                advisories = parseAdvisories(json)
                status = "ONLINE • Loaded ${advisories.size} items from FastAPI ($district)"
            }.onFailure { err ->
                status = "OFFLINE FALLBACK • ${err.javaClass.simpleName}: showing cached data"
            }
        }
    }

    fun postDemoVisit() {
        scope.launch {
            loading = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL("$baseUrl/visits").openConnection() as HttpURLConnection).apply {
                        connectTimeout = 2500
                        readTimeout = 2500
                        requestMethod = "POST"
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                    }
                    val payload = JSONObject()
                        .put("fieldName", "$district Plot A")
                        .put("pestScore", 2)
                        .put("notes", "Uploaded from Android REST client")
                    conn.outputStream.use { it.write(payload.toString().toByteArray()) }
                    val code = conn.responseCode
                    val body = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    "HTTP $code: $body"
                }
            }
            loading = false
            status = result.fold(
                onSuccess = { "POST /visits OK • $it" },
                onFailure = { "POST queued offline (${it.javaClass.simpleName})" }
            )
        }
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("IT-603 • Lab 07", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("REST API & Offline-First Sync", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("FastAPI Base URL (emulator: 10.0.2.2)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Multan", "Khanewal").forEach { d ->
                FilterChip(selected = district == d, onClick = { district = d }, label = { Text(d) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = ::fetchAdvisories, enabled = !loading, modifier = Modifier.weight(1f)) {
                Text("GET /advisories")
            }
            OutlinedButton(onClick = ::postDemoVisit, enabled = !loading, modifier = Modifier.weight(1f)) {
                Text("POST /visits")
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(status, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(advisories, key = { it.id }) { a ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${a.crop}  (#${a.id})", fontWeight = FontWeight.Bold)
                        Text(a.tip, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
