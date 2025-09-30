package app.dreamjar.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_saves")
data class QuickSaveEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int,
    val category: String,
    val rainyDay: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
