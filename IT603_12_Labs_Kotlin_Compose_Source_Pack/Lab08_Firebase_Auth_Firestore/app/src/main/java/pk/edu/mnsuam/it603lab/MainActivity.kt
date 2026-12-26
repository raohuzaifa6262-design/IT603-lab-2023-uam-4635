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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class CloudVisit(val id: String, val uid: String, val fieldName: String, val pestScore: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFF57C00),
                    primaryContainer = Color(0xFFFFF8E1)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab8FirebaseScreen() }
            }
        }
    }
}

@Composable
fun Lab8FirebaseScreen() {
    // Explicit local demo mode until the student adds their own google-services.json
    var email by remember { mutableStateOf("farmer.multan@example.edu.pk") }
    var signedInUid by remember { mutableStateOf<String?>(null) }
    var subscribed by remember { mutableStateOf(true) }
    var fieldName by remember { mutableStateOf("") }
    var visits by remember {
        mutableStateOf(
            listOf(
                CloudVisit("v1", "uid-demo-01", "Wheat Block A", 1),
                CloudVisit("v2", "uid-demo-01", "Cotton South", 3)
            )
        )
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("IT-603 • Lab 08", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Firebase Auth, Firestore & FCM", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "LOCAL DEMO MODE: Add your own google-services.json to connect live Firebase Auth, Firestore & FCM. Security rules are saved in firestore.rules.",
                modifier = Modifier.padding(10.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (signedInUid == null) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (Firebase Auth)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { signedInUid = "uid-demo-01" },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Sign In (Demo)") }
        } else {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Signed in: $signedInUid", fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { signedInUid = null }) { Text("Sign Out") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = subscribed,
                    onClick = { subscribed = !subscribed },
                    label = { Text("Topic: alerts_multan (${if (subscribed) "ON" else "OFF"})") }
                )
            }
            OutlinedTextField(
                value = fieldName,
                onValueChange = { fieldName = it },
                label = { Text("Add doc under users/$signedInUid/visits") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val name = fieldName.ifBlank { "New Field Visit" }
                    visits = listOf(CloudVisit("v${visits.size + 1}", signedInUid!!, name, 2)) + visits
                    fieldName = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Write Visit Document") }
        }

        Text(
            "Rule: allow read, write: if request.auth != null && request.auth.uid == uid",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(visits, key = { it.id }) { v ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${v.fieldName}  (Pest ${v.pestScore}/5)", fontWeight = FontWeight.Bold)
                        Text("Path: users/${v.uid}/visits/${v.id}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
