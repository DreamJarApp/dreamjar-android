package app.dreamjar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

data class DashboardSummary(
    val totalSaved: Int = 0,
    val savedToday: Int = 0,
    val totalDreams: Int = 0
)

class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val savingsDao = db.savingsDao()
    private val dreamDao = db.dreamDao()

    private val _summary = MutableStateFlow(DashboardSummary())
    val summary: StateFlow<DashboardSummary> = _summary

    init {
        refreshSummary()
    }

    fun refreshSummary() {
        viewModelScope.launch {
            val savings = savingsDao.getAllSavings()
            val total = savings.sumOf { it.amount }

            // Calculate today's sum
            val today = Calendar.getInstance()
            today.set(Calendar.HOUR_OF_DAY, 0)
            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)
            today.set(Calendar.MILLISECOND, 0)
            val startOfDay = today.timeInMillis
            val savedToday = savings.filter { it.timestamp >= startOfDay }.sumOf { it.amount }

            val totalDreams = dreamDao.getDreamsByStatus("active").size

            _summary.value = DashboardSummary(
                totalSaved = total,
                savedToday = savedToday,
                totalDreams = totalDreams
            )
        }
    }
}
