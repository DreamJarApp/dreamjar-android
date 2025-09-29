// A2v2 — DreamDetailActivity.kt


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dreamjar.helper.DashboardHelper
import app.dreamjar.model.Dream
import kotlin.math.roundToInt




class DreamDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dreamId = intent.getIntExtra("dream_id", -1)

        setContent {
            MaterialTheme {
                DreamDetailScreen(dreamId = dreamId)
            }
        }
    }
}

@Composable
fun DreamDetailScreen(dreamId: Int) {
    val dream: Dream? = DashboardHelper.getDreams().find { it.id == dreamId }

    if (dream != null) {
        var mode by remember { mutableStateOf(0) } // 0 = %, 1 = saved, 2 = left
        val progress = if (dream.target > 0) dream.saved.toFloat() / dream.target else 0f

        Column(modifier = Modifier.padding(16.dp)) {
            Text(dream.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Cost: ₹${dream.target}")
            Text("Saved: ₹${dream.saved}")
            dream.targetDate?.let { Text("Target Date: $it") }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Progress Circle with 3 modes ---
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable { mode = (mode + 1) % 3 },
                contentAlignment = Alignment.Center
            ) {
                when (mode) {
                    0 -> {
                        CircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 12.dp,
                            color = Color(0xFF1565C0),
                            trackColor = Color(0xFFE3F2FD)
                        )
                        Text("${(progress * 100).roundToInt()}%", fontSize = 16.sp)
                    }
                    1 -> {
                        CircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 12.dp,
                            color = Color(0xFF2E7D32), // Dark Green
                            trackColor = Color(0xFFE8F5E9)
                        )
                        Text("₹${dream.saved}", fontSize = 16.sp)
                    }
                    2 -> {
                        CircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 12.dp,
                            color = Color(0xFF2E7D32),
                           // color = Color(0xFF1565C0),
                            trackColor = Color(0xFFd95b52) // ✅ Dark Brown
                        )
                        Text("₹${dream.target - dream.saved}", fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Button(onClick = { /* TODO: edit */ }, modifier = Modifier.weight(1f)) {
                    Text("Edit")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { /* TODO: delete */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            }
        }
    } else {
        Text("Dream not found.", modifier = Modifier.padding(16.dp))
    }
}
