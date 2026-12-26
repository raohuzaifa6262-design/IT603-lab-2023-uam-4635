package pk.edu.mnsuam.it603lab

import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEY_ALIAS = "it603_token_key"

// Real Android Keystore AES-256-GCM helper matching IT-603 Lab 11 manual
private fun getOrCreateKey(): SecretKey {
    val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
    val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
    kg.init(
        KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
    )
    return kg.generateKey()
}

private fun encryptWithKeystore(plain: String): Pair<String, ByteArray> {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
    val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
    return Base64.encodeToString(ct, Base64.NO_WRAP) to cipher.iv
}

private fun decryptWithKeystore(b64: String, iv: ByteArray): String {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
    return String(cipher.doFinal(Base64.decode(b64, Base64.NO_WRAP)), Charsets.UTF_8)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFC62828),
                    primaryContainer = Color(0xFFFFEBEE)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab11SecurityScreen() }
            }
        }
    }
}

@Composable
fun Lab11SecurityScreen() {
    var cipherText by remember { mutableStateOf("Tap Encrypt to test Android Keystore") }
    var decryptedText by remember { mutableStateOf("") }
    val checks = remember {
        mutableStateListOf(
            "Cleartext HTTP disabled (network_security_config.xml)" to true,
            "allowBackup=\"false\" in AndroidManifest.xml" to true,
            "Auth tokens protected via Android Keystore AES-GCM" to true,
            "No secrets/keystores/google-services.json committed to Git" to true,
            "R8 isMinifyEnabled + isShrinkResources enabled for release" to false
        )
    }

    LaunchedEffect(Unit) {
        runCatching {
            val (ct, iv) = encryptWithKeystore("demo_session_token_v1")
            cipherText = ct
            decryptedText = decryptWithKeystore(ct, iv)
        }.onFailure {
            cipherText = "Keystore error: ${it.message}"
        }
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 11", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Security, Performance & Battery", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Live Android Keystore (AES-256-GCM)", fontWeight = FontWeight.Bold)
                Text("Encrypted (Base64):", style = MaterialTheme.typography.labelSmall)
                Text(cipherText, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                if (decryptedText.isNotEmpty()) {
                    Text("Decrypted match: $decryptedText", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Button(
            onClick = {
                runCatching {
                    val (ct, iv) = encryptWithKeystore("token_${System.currentTimeMillis() % 10000}")
                    cipherText = ct
                    decryptedText = decryptWithKeystore(ct, iv)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Re-encrypt New Token via Keystore") }

        Text("OWASP MASVS Checklist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        checks.forEachIndexed { idx, (label, checked) ->
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = { checks[idx] = label to it })
                    Text(label, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Release Config & Battery Trade-off", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text("• Use Android Studio Profiler for cold-start & jank measurements.", style = MaterialTheme.typography.bodySmall)
                Text("• Batch sync via WorkManager (6h + BatteryNotLow) instead of polling.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
