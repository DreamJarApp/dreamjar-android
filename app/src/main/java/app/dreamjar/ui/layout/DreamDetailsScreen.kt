// L3v2 — DreamDetailScreen.kt
package app.dreamjar.ui.layout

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
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun DreamDetailScreen(dreamId: Int) {
    val dream: Dream? = DashboardHelper.getDreams().find { it.id == dreamId }

    if (dream != null) {
        var mode by remember { mutableStateOf(0) } // 0 = %, 1 = saved, 2 = left
        val progress = if (dream.targetAmount > 0) {
            (dream.savedAmount / dream.targetAmount).toFloat()
        } else 0f

        Column(modifier = Modifier.padding(16.dp)) {
            Text(dream.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Cost: ₹${dream.targetAmount.toInt()}")
            Text("Saved: ₹${dream.savedAmount.toInt()}")

            dream.deadline?.let {
                val formatted = formatDate(it)
                Text("Target Date: $formatted")
            }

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
                            color = Color(0xFF2E7D32),
                            trackColor = Color(0xFFE8F5E9)
                        )
                        Text("₹${dream.savedAmount.toInt()}", fontSize = 16.sp)
                    }
                    2 -> {
                        CircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 12.dp,
                            color = Color(0xFF1565C0),
                            trackColor = Color(0xFF7F2B0A)
                        )
                        Text("₹${(dream.targetAmount - dream.savedAmount).toInt()}", fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Button(
                    onClick = { /* TODO: navigate to edit dream screen */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { /* TODO: delete dream & reallocate funds */ },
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

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
