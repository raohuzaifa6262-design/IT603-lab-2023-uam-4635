package pk.edu.mnsuam.it603lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Testable domain validators verified by ValidationTest.kt (JUnit)
fun isValidCnic(v: String): Boolean = Regex("^\\d{13}$").matches(v)
fun isValidPhone(v: String): Boolean = Regex("^03\\d{9}$").matches(v)
fun isValidLandSize(v: String): Boolean = v.toDoubleOrNull()?.let { it > 0.0 } == true

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF283593),
                    primaryContainer = Color(0xFFE8EAF6)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab12TestingScreen() }
            }
        }
    }
}

@Composable
fun Lab12TestingScreen() {
    var cnic by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("03001234567") }
    var land by remember { mutableStateOf("4.5") }
    val valid = isValidCnic(cnic) && isValidPhone(phone) && isValidLandSize(land)

    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 12", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Testing, CI & Release Management", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Release Metadata & Rollout Plan", fontWeight = FontWeight.Bold)
                Text("• versionCode = 1  •  versionName = \"1.0.0\"", style = MaterialTheme.typography.bodySmall)
                Text("• CI workflow: .github/workflows/android.yml", style = MaterialTheme.typography.bodySmall)
                Text("• Rollout: Internal → 10% → 50% → 100% (halt on crash-free < 99.5%)", style = MaterialTheme.typography.bodySmall)
            }
        }

        Text("Test Target (RegistrationUiTest.kt)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = cnic,
            onValueChange = { cnic = it.filter(Char::isDigit).take(13) },
            label = { Text("CNIC (13 digits)") },
            isError = cnic.isNotEmpty() && !isValidCnic(cnic),
            supportingText = { Text(if (isValidCnic(cnic)) "Valid CNIC" else "Enter 13 digits to enable Register") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter(Char::isDigit).take(11) },
            label = { Text("Mobile (03XXXXXXXXX)") },
            isError = !isValidPhone(phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = land,
            onValueChange = { land = it },
            label = { Text("Land Size (acres)") },
            isError = !isValidLandSize(land),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {}, enabled = valid, modifier = Modifier.fillMaxWidth()) { Text("Register") }

        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Automated Test Suite Included", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text("• Unit: ValidationTest.kt (JUnit 4)", style = MaterialTheme.typography.bodySmall)
                Text("• UI: RegistrationUiTest.kt (ComposeRule)", style = MaterialTheme.typography.bodySmall)
                Text("• Keep release signing keystore OUTSIDE Git.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
