package app.dreamjar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class QuickSaveViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val dreamDao = db.dreamDao()
    private val missionDao = db.missionDao()
    private val txDao = db.transactionDao()
    private val statsDao = db.userStatsDao()
    private val quickSaveDao = db.quickSaveDao()

    val dreams: StateFlow<List<DreamEntity>> =
        dreamDao.getActiveDreamsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionEntity>> =
        missionDao.getActiveMissionsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveQuickEntry(amount: Int, category: String, rainyDay: Boolean, missionId: Int?) {
        viewModelScope.launch(Dispatchers.IO) {
            // Save legacy QuickSaveEntry
            quickSaveDao.insertQuickSave(
                QuickSaveEntry(amount = amount, category = category, rainyDay = rainyDay, timestamp = System.currentTimeMillis())
            )

            val todayIso = LocalDate.now().toString()

            if (rainyDay) {
                // Rainy Day Fund
                val rainy = dreamDao.getRainyFundOnce() ?: return@launch
                val newBalance = rainy.savedAmount + amount
                txDao.insertTransaction(
                    DreamTransactionEntity(
                        dreamId = rainy.id,
                        timestamp = System.currentTimeMillis(),
                        amountChange = amount.toLong(),
                        reason = "QuickSave",
                        note = null,
                        newBalance = newBalance,
                        category = category
                    )
                )
                dreamDao.updateDream(rainy.copy(savedAmount = newBalance))
                updateStats(amount, todayIso)
                return@launch
            }

            if (missionId != null) {
                // Allocate proportionally across mission elements
                val elements = dreamDao.getActiveDreamsFlowOnce().filter { it.missionId == missionId }
                val totalTarget = elements.sumOf { it.targetAmount }
                elements.forEach { dream ->
                    val alloc = if (totalTarget > 0) (amount.toDouble() * (dream.targetAmount.toDouble() / totalTarget)).toInt() else 0
                    val newBalance = dream.savedAmount + alloc
                    txDao.insertTransaction(
                        DreamTransactionEntity(
                            dreamId = dream.id,
                            timestamp = System.currentTimeMillis(),
                            amountChange = alloc.toLong(),
                            reason = "QuickSave",
                            note = null,
                            newBalance = newBalance,
                            category = category
                        )
                    )
                    dreamDao.updateDream(dream.copy(savedAmount = newBalance))
                }
                updateStats(amount, todayIso)
                return@launch
            }

            // Default: apply to first non-mission dream
            val target = dreamDao.getActiveNonRainyDreamsOnce().firstOrNull() ?: return@launch
            val newBalance = target.savedAmount + amount
            txDao.insertTransaction(
                DreamTransactionEntity(
                    dreamId = target.id,
                    timestamp = System.currentTimeMillis(),
                    amountChange = amount.toLong(),
                    reason = "QuickSave",
                    note = null,
                    newBalance = newBalance,
                    category = category
                )
            )
            dreamDao.updateDream(target.copy(savedAmount = newBalance))
            updateStats(amount, todayIso)
        }
    }

    private suspend fun updateStats(amount: Int, todayIso: String) {
        val stats = statsDao.getStatsOnce()
        if (stats != null) {
            val newCumulative = stats.cumulativeLifetimeSaved + amount
            val newStreak =
                if (stats.lastSaveDateIso == todayIso) stats.currentStreakDays
                else stats.currentStreakDays + 1
            statsDao.updateStats(
                stats.copy(
                    cumulativeLifetimeSaved = newCumulative,
                    currentStreakDays = newStreak,
                    lastSaveDateIso = todayIso
                )
            )
        } else {
            statsDao.insertStats(UserStats(cumulativeLifetimeSaved = amount.toLong(), currentStreakDays = 1, lastSaveDateIso = todayIso))
        }
    }
}
