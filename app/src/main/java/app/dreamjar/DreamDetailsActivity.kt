// DreamDetailsActivity.kt (A3v2 - fixed for new Dream model)
package app.dreamjar.ui.layout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.dreamjar.model.Dream
import java.text.SimpleDateFormat
import java.util.*

class DreamDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Replace dummy dream with navigation arg or DB fetch
        val dummyDream = Dream(
            id = 1,
            name = "New Phone",
            targetAmount = 20000.0,
            savedAmount = 7500.0,
            deadline = System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 30) // +30 days
        )

        setContent {
            DreamDetailsScreen(dream = dummyDream)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamDetailsScreen(dream: Dream) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(dream.name) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Target amount
            Text(
                text = "Target: ₹${dream.targetAmount}",
                style = MaterialTheme.typography.bodyLarge
            )

            // Saved amount
            Text(
                text = "Saved: ₹${dream.savedAmount}",
                style = MaterialTheme.typography.bodyLarge
            )

            // Deadline if available
            dream.deadline?.let { ts ->
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Date(ts))
                Text(
                    text = "Deadline: $formattedDate",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Progress bar
            val progress = (dream.savedAmount / dream.targetAmount)
                .toFloat()
                .coerceIn(0f, 1f)

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = "${(progress * 100).toInt()}% complete",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
