package pk.edu.mnsuam.it603lab

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

const val SYNC_CHANNEL_ID = "kissan_sync_channel"

// Real WorkManager CoroutineWorker matching IT-603 Lab 09 manual
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        return try {
            delay(800) // Simulated upload of unsynced field visits
            showSyncNotification(applicationContext, "Sync complete", "Unsynced field visits uploaded safely.")
            Result.success(workDataOf("uploaded" to 3))
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

private fun showSyncNotification(ctx: Context, title: String, text: String) {
    val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        nm.createNotificationChannel(
            NotificationChannel(SYNC_CHANNEL_ID, "Field Sync", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) return
    val n = NotificationCompat.Builder(ctx, SYNC_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_notify_sync)
        .setContentTitle(title)
        .setContentText(text)
        .setAutoCancel(true)
        .build()
    nm.notify(9001, n)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Schedule unique periodic sync every 6h with network + battery constraints
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        val periodicReq = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "kissan_periodic_sync", ExistingPeriodicWorkPolicy.KEEP, periodicReq
        )
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0277BD),
                    primaryContainer = Color(0xFFE1F5FE)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab9WorkScreen() }
            }
        }
    }
}

@Composable
fun Lab9WorkScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val wm = remember { WorkManager.getInstance(ctx) }
    var ioStatus by remember { mutableStateOf("Idle (UI thread responsive)") }
    var runningIo by remember { mutableStateOf(false) }
    var workStatus by remember { mutableStateOf("PeriodicWork scheduled: every 6h (CONNECTED + BatteryNotLow)") }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        workStatus = if (granted) "POST_NOTIFICATIONS granted" else "Notification permission denied"
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IT-603 • Lab 09", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Coroutines & WorkManager", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Periodic Sync Constraint Policy", fontWeight = FontWeight.Bold)
                Text("• Worker: SyncWorker (CoroutineWorker)", style = MaterialTheme.typography.bodySmall)
                Text("• Interval: 6 hours • Backoff: EXPONENTIAL (15m)", style = MaterialTheme.typography.bodySmall)
                Text("• Constraints: CONNECTED + BatteryNotLow", style = MaterialTheme.typography.bodySmall)
                Text("Status: $workStatus", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = {
                val req = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build()
                wm.enqueueUniqueWork("kissan_one_time_sync", ExistingWorkPolicy.REPLACE, req)
                workStatus = "OneTime SyncWorker enqueued (id=${req.id.toString().take(8)}…)"
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Run SyncWorker Now") }

        OutlinedButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    workStatus = "Notifications enabled automatically on Android < 13"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Request POST_NOTIFICATIONS Permission") }

        HorizontalDivider()
        Text("Main Thread vs Dispatchers.IO Demo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text("Result: $ioStatus", style = MaterialTheme.typography.bodySmall)
        Button(
            onClick = {
                scope.launch {
                    runningIo = true
                    ioStatus = "Running heavy work on Dispatchers.IO…"
                    val t0 = System.currentTimeMillis()
                    withContext(Dispatchers.IO) { Thread.sleep(1500) }
                    val ms = System.currentTimeMillis() - t0
                    ioStatus = "Completed on IO thread in ${ms}ms — zero UI freeze / no ANR!"
                    runningIo = false
                }
            },
            enabled = !runningIo,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Run 1.5s Work on Dispatchers.IO") }
        if (runningIo) LinearProgressIndicator(Modifier.fillMaxWidth())

        OutlinedCard(Modifier.fillMaxWidth()) {
            Text(
                "Note: Inspect queued/completed jobs inside Android Studio → App Inspection → Background Task Inspector.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
