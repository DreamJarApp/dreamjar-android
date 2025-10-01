package app.dreamjar.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val cumulativeLifetimeSaved: Long = 0, // monotonic increasing
    val currentStreakDays: Int = 0,
    val lastSaveDateIso: String? = null
)
