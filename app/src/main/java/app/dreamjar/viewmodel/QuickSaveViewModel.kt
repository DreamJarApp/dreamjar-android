// H2v2 — QuickSaveViewModel.kt
package app.dreamjar.helper

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.QuickSaveEntry
import app.dreamjar.model.AppDatabase
import kotlinx.coroutines.launch

class QuickSaveViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val quickSaveDao = db.quickSaveDao()

    /**
     * Save a quick save entry.
     * @param amount money saved
     * @param category category name (from predefined list or "Other")
     * @param rainyDay if true → money goes to Rainy Day fund only
     */
    fun saveQuickEntry(amount: Int, category: String, rainyDay: Boolean) {
        viewModelScope.launch {
            val entry = QuickSaveEntry(
                amount = amount,
                category = category,
                rainyDay = rainyDay,
                timestamp = System.currentTimeMillis()
            )
            quickSaveDao.insertQuickSave(entry)
        }
    }
}
