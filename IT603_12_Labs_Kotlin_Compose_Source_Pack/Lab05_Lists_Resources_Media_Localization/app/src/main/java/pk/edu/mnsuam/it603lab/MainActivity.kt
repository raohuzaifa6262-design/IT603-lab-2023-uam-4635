package pk.edu.mnsuam.it603lab

import android.content.Context
import android.content.res.Configuration
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale

data class LocalizedCrop(val id: Int, val nameRes: Int, val descRes: Int)

private val crops = listOf(
    LocalizedCrop(1, R.string.crop_wheat, R.string.crop_wheat_desc),
    LocalizedCrop(2, R.string.crop_cotton, R.string.crop_cotton_desc),
    LocalizedCrop(3, R.string.crop_rice, R.string.crop_rice_desc),
    LocalizedCrop(4, R.string.crop_maize, R.string.crop_maize_desc),
    LocalizedCrop(5, R.string.crop_mango, R.string.crop_mango_desc)
)

private fun Context.localizedStrings(lang: String): Context {
    val locale = Locale(lang)
    val cfg = Configuration(resources.configuration).apply { setLocale(locale) }
    return createConfigurationContext(cfg)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Lab5Screen() }
    }
}

@Composable
fun Lab5Screen() {
    val baseCtx = LocalContext.current
    var urdu by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }

    val locCtx = remember(urdu) { baseCtx.localizedStrings(if (urdu) "ur" else "en") }
    val direction = if (urdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Lifecycle-aware audio advisory resource (released in onDispose)
    val toneGen = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull() }
    DisposableEffect(Unit) {
        onDispose { toneGen?.release() }
    }

    val scheme = if (dark) darkColorScheme(primary = Color(0xFF81C784))
    else lightColorScheme(primary = Color(0xFF2E7D32), primaryContainer = Color(0xFFE8F5E9))

    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Surface(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        locCtx.getString(R.string.lab_badge),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        locCtx.getString(R.string.screen_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { urdu = !urdu }, modifier = Modifier.weight(1f)) {
                            Text(locCtx.getString(R.string.btn_lang))
                        }
                        OutlinedButton(onClick = { dark = !dark }, modifier = Modifier.weight(1f)) {
                            Text(locCtx.getString(if (dark) R.string.btn_light else R.string.btn_dark))
                        }
                    }

                    // Audio advisory card (MediaPlayer/ExoPlayer lifecycle pattern)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(locCtx.getString(R.string.audio_title), fontWeight = FontWeight.Bold)
                            Text(
                                locCtx.getString(if (playing) R.string.audio_playing else R.string.audio_idle),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    playing = true
                                    toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
                                }) { Text(locCtx.getString(R.string.btn_play)) }
                                OutlinedButton(onClick = {
                                    playing = false
                                    toneGen?.stopTone()
                                }) { Text(locCtx.getString(R.string.btn_stop)) }
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(crops, key = { it.id }) { crop ->
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_crop_badge),
                                        contentDescription = locCtx.getString(crop.nameRes),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(locCtx.getString(crop.nameRes), fontWeight = FontWeight.Bold)
                                        Text(
                                            locCtx.getString(crop.descRes),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
