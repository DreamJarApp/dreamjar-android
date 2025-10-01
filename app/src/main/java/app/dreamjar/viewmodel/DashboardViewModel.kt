package app.dreamjar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.AppDatabase
import app.dreamjar.model.DreamEntity
import app.dreamjar.model.MissionEntity
import kotlinx.coroutines.flow.*

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val dreamDao = db.dreamDao()
    private val missionDao = db.missionDao()

    val dreams: StateFlow<List<DreamEntity>> =
        dreamDao.getActiveNonRainyDreamsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionEntity>> =
        missionDao.getActiveMissionsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rainyDay: StateFlow<DreamEntity?> =
        dreamDao.getActiveDreamsFlow()
            .map { list -> list.find { it.isRainyFund } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
