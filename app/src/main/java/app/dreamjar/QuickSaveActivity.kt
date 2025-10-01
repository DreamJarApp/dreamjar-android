package app.dreamjar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.lifecycleScope
import app.dreamjar.viewmodel.QuickSaveViewModel
import app.dreamjar.ui.quicksave.QuickSaveScreen
import app.dreamjar.ui.theme.DreamJarTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QuickSaveActivity : ComponentActivity() {

    private val quickSaveViewModel: QuickSaveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Predefined categories (Rainy is not here, handled by checkbox)
        val categories = listOf("Food", "Clothes", "Entertainment", "Gadgets", "Gifts", "Guilty Pleasure", "Other")

        setContent {
            DreamJarTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    // Collect flows from ViewModel (use emptyList() fallback initially)
                    val dreams = quickSaveViewModel.dreams.collectAsState(initial = emptyList()).value
                    val missions = quickSaveViewModel.missions.collectAsState(initial = emptyList()).value

                    QuickSaveScreen(
                        dreams = dreams,
                        missions = missions,
                        onSave = { amount, category, rainyDay, missionId ->
                            quickSaveViewModel.saveQuickEntry(amount, category, rainyDay, missionId)
                            finish()
                        },
                        onCancel = { finish() }
                    )
                }
            }
        }
    }
}
