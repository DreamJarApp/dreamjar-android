package app.dreamjar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.dreamjar.ui.layout.QuickSaveScreen

class QuickSaveActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuickSaveScreen(
                onSave = { amount, category, rainyDay ->
                    // TODO: write to DB or call repository
                    finish()
                },
                onCancel = {
                    finish()
                }
            )
        }
    }
}
