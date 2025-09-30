// VM1v2 — DashboardViewModel.kt
package app.dreamjar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.AppDatabase
import app.dreamjar.model.DreamEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val dreamDao = AppDatabase.getDatabase(application).dreamDao()

    // Expose dreams from DB as StateFlow
    val dreams: StateFlow<List<DreamEntity>> =
        dreamDao.getAllDreams()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
