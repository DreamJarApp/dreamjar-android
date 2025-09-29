// A2v1 — DashboardActivity
// Entry for dashboard-specific tasks (navigated from MainActivity).

package app.dreamjar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.dreamjar.ui.theme.DreamJarTheme

import app.dreamjar.ui.layout.DashboardScreen

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DreamJarTheme {
                DashboardScreen()
            }
        }
    }
}
