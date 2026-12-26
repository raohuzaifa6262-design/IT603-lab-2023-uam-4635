package pk.edu.mnsuam.it603lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Data Layer (Repository)
data class Crop(val id: Int, val name: String, val season: String, val acreageNote: String)

class CropRepository {
    suspend fun fetchCrops(simulateError: Boolean = false): List<Crop> {
        delay(350)
        if (simulateError) throw IllegalStateException("Network timeout while loading crops")
        return listOf(
            Crop(1, "Wheat", "Rabi", "Irrigate at CRI (20–25 days)"),
            Crop(2, "Cotton", "Kharif", "Monitor whitefly threshold"),
            Crop(3, "Rice", "Kharif", "Keep 2–3 cm water depth"),
            Crop(4, "Maize", "Spring / Autumn", "Nitrogen split at knee-height"),
            Crop(5, "Mango", "Perennial", "Prune post-harvest canopy")
        )
    }
}

// UI State (Unidirectional Data Flow)
sealed interface CropUiState {
    data object Loading : CropUiState
    data class Ready(val crops: List<Crop>) : CropUiState
    data class Error(val message: String) : CropUiState
}

// ViewModel (survives rotation, observes Repository, exposes StateFlow)
class CropViewModel : ViewModel() {
    private val repo = CropRepository()
    private val _state = MutableStateFlow<CropUiState>(CropUiState.Loading)
    val state: StateFlow<CropUiState> = _state.asStateFlow()

    init { loadCrops(false) }

    fun loadCrops(simulateError: Boolean = false) {
        viewModelScope.launch {
            _state.value = CropUiState.Loading
            _state.value = runCatching { repo.fetchCrops(simulateError) }
                .fold(
                    onSuccess = { CropUiState.Ready(it) },
                    onFailure = { CropUiState.Error(it.message ?: "Unknown error") }
                )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF4527A0),
                    primaryContainer = Color(0xFFEDE7F6)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab4MvvmScreen() }
            }
        }
    }
}

@Composable
fun Lab4MvvmScreen(vm: CropViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 04", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("MVVM Architecture & Comparison", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "UDF Flow: UI → CropViewModel → CropRepository → StateFlow<CropUiState>",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { vm.loadCrops(false) }, modifier = Modifier.weight(1f)) { Text("Load Data") }
            OutlinedButton(onClick = { vm.loadCrops(true) }, modifier = Modifier.weight(1f)) { Text("Simulate Error") }
        }

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
        ) {
            when (val s = state) {
                CropUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("State: Loading…")
                    }
                }
                is CropUiState.Error -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("State: Error", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(6.dp))
                        Text(s.message)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { vm.loadCrops(false) }) { Text("Retry") }
                    }
                }
                is CropUiState.Ready -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("State: Ready (${s.crops.size} items)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                    items(s.crops, key = { it.id }) { crop ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("${crop.name} • ${crop.season}", fontWeight = FontWeight.Bold)
                                Text(crop.acreageNote, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Framework Comparison Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("• Native Compose: Best perf, smallest runtime, Android only", style = MaterialTheme.typography.bodySmall)
                Text("• Flutter: Shared iOS/Android UI, extra engine (~10–15 MB)", style = MaterialTheme.typography.bodySmall)
                Text("• React Native: JS/TS team reuse, bridge/JSI overhead", style = MaterialTheme.typography.bodySmall)
                Text("• PWA: Instant web deploy, limited sensors/offline BG work", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
