package pk.edu.mnsuam.it603lab

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VisitRecord(
    val id: Long,
    val fieldName: String,
    val pestScore: Int,
    val notes: String,
    val date: Long,
    val synced: Boolean,
    val photoUri: String?
)

// Real offline SQLite database with Farmer/Field/Visit FKs & Migration 1 -> 2 (adds photoUri)
class KissanDbHelper(context: Context) : SQLiteOpenHelper(context, "kissan_offline.db", null, 2) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Farmer(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, district TEXT NOT NULL)")
        db.execSQL(
            "CREATE TABLE Field(id INTEGER PRIMARY KEY AUTOINCREMENT, farmerId INTEGER NOT NULL, name TEXT NOT NULL, " +
                "FOREIGN KEY(farmerId) REFERENCES Farmer(id) ON DELETE CASCADE)"
        )
        db.execSQL(
            "CREATE TABLE Visit(id INTEGER PRIMARY KEY AUTOINCREMENT, fieldId INTEGER NOT NULL, date INTEGER NOT NULL, " +
                "pestScore INTEGER NOT NULL, notes TEXT NOT NULL, synced INTEGER NOT NULL DEFAULT 0, photoUri TEXT, " +
                "FOREIGN KEY(fieldId) REFERENCES Field(id) ON DELETE CASCADE)"
        )
        // Seed one farmer and two fields for immediate offline demo
        val farmerId = db.insert("Farmer", null, ContentValues().apply {
            put("name", "Muhammad Ali")
            put("district", "Multan")
        })
        val f1 = db.insert("Field", null, ContentValues().apply { put("farmerId", farmerId); put("name", "North Wheat Plot") })
        val f2 = db.insert("Field", null, ContentValues().apply { put("farmerId", farmerId); put("name", "Canal Cotton Block") })
        db.insert("Visit", null, ContentValues().apply {
            put("fieldId", f1); put("date", System.currentTimeMillis() - 86400000L)
            put("pestScore", 1); put("notes", "Low aphid count; monitor next week"); put("synced", 1); put("photoUri", "content://demo/wheat1.jpg")
        })
        db.insert("Visit", null, ContentValues().apply {
            put("fieldId", f2); put("date", System.currentTimeMillis())
            put("pestScore", 3); put("notes", "Whitefly spotted under leaves"); put("synced", 0)
        })
    }

    // Migration 1 -> 2 matching Lab 6 manual
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE Visit ADD COLUMN photoUri TEXT")
        }
    }

    fun getFieldNames(): List<Pair<Long, String>> {
        val list = mutableListOf<Pair<Long, String>>()
        readableDatabase.rawQuery("SELECT id, name FROM Field ORDER BY id", null).use { c ->
            while (c.moveToNext()) list.add(c.getLong(0) to c.getString(1))
        }
        return list
    }

    fun insertVisit(fieldId: Long, pestScore: Int, notes: String): Long =
        writableDatabase.insert("Visit", null, ContentValues().apply {
            put("fieldId", fieldId)
            put("date", System.currentTimeMillis())
            put("pestScore", pestScore)
            put("notes", notes)
            put("synced", 0)
        })

    fun allVisits(): List<VisitRecord> {
        val out = mutableListOf<VisitRecord>()
        readableDatabase.rawQuery(
            "SELECT v.id, f.name, v.pestScore, v.notes, v.date, v.synced, v.photoUri " +
                "FROM Visit v JOIN Field f ON f.id = v.fieldId ORDER BY v.date DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    VisitRecord(
                        id = c.getLong(0),
                        fieldName = c.getString(1),
                        pestScore = c.getInt(2),
                        notes = c.getString(3),
                        date = c.getLong(4),
                        synced = c.getInt(5) == 1,
                        photoUri = if (c.isNull(6)) null else c.getString(6)
                    )
                )
            }
        }
        return out
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF00695C),
                    primaryContainer = Color(0xFFE0F2F1)
                )
            ) {
                Surface(Modifier.fillMaxSize()) { Lab6StorageScreen() }
            }
        }
    }
}

@Composable
fun Lab6StorageScreen() {
    val ctx = LocalContext.current
    val db = remember { KissanDbHelper(ctx) }
    val prefs = remember { ctx.getSharedPreferences("kissan_prefs", Context.MODE_PRIVATE) }
    val fields = remember { db.getFieldNames() }
    var visits by remember { mutableStateOf(db.allVisits()) }
    var notes by remember { mutableStateOf("") }
    var pestScore by remember { mutableIntStateOf(2) }
    var district by remember { mutableStateOf(prefs.getString("district", "Multan") ?: "Multan") }
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("IT-603 • Lab 06", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Local Offline Storage (v2 Schema)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "SQLite FK schema (Farmer → Field → Visit), Migration 1→2 (photoUri), saved prefs. District: $district",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Multan", "Khanewal", "Lodhran").forEach { d ->
                FilterChip(
                    selected = district == d,
                    onClick = { district = d; prefs.edit().putString("district", d).apply() },
                    label = { Text(d) }
                )
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Visit scouting notes") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val fid = fields.firstOrNull()?.first ?: 1L
                    db.insertVisit(fid, pestScore, notes.ifBlank { "Routine offline inspection" })
                    notes = ""
                    visits = db.allVisits()
                },
                modifier = Modifier.weight(1f)
            ) { Text("Save Offline Visit") }
            OutlinedButton(onClick = { pestScore = (pestScore % 5) + 1 }) { Text("Pest: $pestScore/5") }
        }

        Text(
            "Saved Visits (${visits.size}) • Unsynced: ${visits.count { !it.synced }}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visits, key = { it.id }) { v ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${v.fieldName}  •  Pest ${v.pestScore}/5", fontWeight = FontWeight.Bold)
                        Text(v.notes, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${fmt.format(Date(v.date))} • ${if (v.synced) "Synced" else "Pending Sync"}" +
                                (v.photoUri?.let { " • photo attached" } ?: ""),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
