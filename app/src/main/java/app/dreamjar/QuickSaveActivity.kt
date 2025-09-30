// A2v3 — QuickSaveActivity.kt
package app.dreamjar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import app.dreamjar.helper.QuickSaveViewModel
import app.dreamjar.ui.layout.QuickSaveScreen


class QuickSaveActivity : ComponentActivity() {

    // Use AndroidViewModel so it has access to Application + DB
    private val quickSaveViewModel: QuickSaveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Predefined categories (not written to DB permanently)
        val predefinedCategories = listOf(
            "Food",
            "Clothes",
            "Entertainment",
            "Gadgets",
            "Gifts",
            "Guilty Pleasure",
            "Other"
        )

        setContent {
            QuickSaveScreen(
                dreams = emptyList(), // dashboard handles splitting logic later
                categories = predefinedCategories,
                onSave = { amount, category, rainyDay ->
                    // Save to DB
                    quickSaveViewModel.saveQuickEntry(
                        amount = amount.toInt(),
                        category = category,
                        rainyDay = rainyDay
                    )

                    // TODO later: add logic to split across dreams if not rainyDay

                    finish()
                },
                onCancel = {
                    finish()
                }
            )
        }
    }
}
