package pk.edu.mnsuam.it603lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Validation functions matching IT-603 Lab 03 manual
fun validName(value: String): Boolean = value.trim().length >= 3
fun validCnic(value: String): Boolean = Regex("^\\d{13}$").matches(value)
fun validPhone(value: String): Boolean = Regex("^03\\d{9}$").matches(value)
fun validLandSize(value: String): Boolean = value.toDoubleOrNull()?.let { it > 0.0 } == true

data class RegUiState(
    val name: String = "",
    val cnic: String = "",
    val phone: String = "",
    val district: String = "Multan",
    val landSize: String = "",
    val selectedCrops: Set<String> = setOf("Wheat"),
    val submitted: Boolean = false
) {
    val nameError: String? get() = if (name.isNotEmpty() && !validName(name)) "Enter at least 3 characters" else null
    val cnicError: String? get() = if (cnic.isNotEmpty() && !validCnic(cnic)) "CNIC must be exactly 13 digits" else null
    val phoneError: String? get() = if (phone.isNotEmpty() && !validPhone(phone)) "Format: 03XXXXXXXXX (11 digits)" else null
    val landError: String? get() = if (landSize.isNotEmpty() && !validLandSize(landSize)) "Land size must be > 0 acres" else null
    val isValid: Boolean
        get() = validName(name) && validCnic(cnic) && validPhone(phone) &&
            validLandSize(landSize) && selectedCrops.isNotEmpty()
}

class RegViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegUiState())
    val state: StateFlow<RegUiState> = _state.asStateFlow()

    fun onName(v: String) = _state.update { it.copy(name = v, submitted = false) }
    fun onCnic(v: String) = _state.update { it.copy(cnic = v.filter(Char::isDigit).take(13), submitted = false) }
    fun onPhone(v: String) = _state.update { it.copy(phone = v.filter(Char::isDigit).take(11), submitted = false) }
    fun onDistrict(v: String) = _state.update { it.copy(district = v, submitted = false) }
    fun onLandSize(v: String) = _state.update { it.copy(landSize = v, submitted = false) }
    fun toggleCrop(crop: String) = _state.update { s ->
        val next = if (crop in s.selectedCrops) s.selectedCrops - crop else s.selectedCrops + crop
        s.copy(selectedCrops = next, submitted = false)
    }
    fun submit() { if (_state.value.isValid) _state.update { it.copy(submitted = true) } }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF2E7D32),
                    primaryContainer = Color(0xFFE8F5E9)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { RegistrationForm() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegistrationForm(vm: RegViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val districts = listOf("Multan", "Khanewal", "Bahawalpur", "Lodhran", "Vehari", "Rahim Yar Khan")
    val cropOptions = listOf("Cotton", "Wheat", "Rice", "Maize", "Mango")
    var districtExpanded by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 03", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Farmer Registration Form", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Material 3 form with validation, IME actions, 48dp touch targets & accessibility support.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = s.name,
            onValueChange = vm::onName,
            label = { Text("Farmer Name") },
            isError = s.nameError != null,
            supportingText = s.nameError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = s.cnic,
            onValueChange = vm::onCnic,
            label = { Text("CNIC (13 digits)") },
            isError = s.cnicError != null,
            supportingText = { Text(s.cnicError ?: "${s.cnic.length}/13 digits (no dashes)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = s.phone,
            onValueChange = vm::onPhone,
            label = { Text("Mobile (03XXXXXXXXX)") },
            isError = s.phoneError != null,
            supportingText = { Text(s.phoneError ?: "${s.phone.length}/11 digits") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = districtExpanded,
            onExpandedChange = { districtExpanded = it }
        ) {
            OutlinedTextField(
                value = s.district,
                onValueChange = {},
                readOnly = true,
                label = { Text("District") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = districtExpanded,
                onDismissRequest = { districtExpanded = false }
            ) {
                districts.forEach { d ->
                    DropdownMenuItem(
                        text = { Text(d) },
                        onClick = { vm.onDistrict(d); districtExpanded = false }
                    )
                }
            }
        }

        OutlinedTextField(
            value = s.landSize,
            onValueChange = vm::onLandSize,
            label = { Text("Land Size (acres)") },
            isError = s.landError != null,
            supportingText = s.landError?.let { err -> { Text(err) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Crops Grown (multi-select):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cropOptions.forEach { crop ->
                FilterChip(
                    selected = crop in s.selectedCrops,
                    onClick = { vm.toggleCrop(crop) },
                    label = { Text(crop) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Button(
            onClick = vm::submit,
            enabled = s.isValid,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text("Register") }

        if (s.submitted) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Registration Validated & Saved", fontWeight = FontWeight.Bold)
                    Text("${s.name} • ${s.district} • ${s.landSize} acres")
                    Text("Crops: ${s.selectedCrops.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
