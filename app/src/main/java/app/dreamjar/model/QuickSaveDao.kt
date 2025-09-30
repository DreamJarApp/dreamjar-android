package app.dreamjar.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickSaveDao {
    @Query("SELECT * FROM quick_saves ORDER BY timestamp DESC LIMIT 10")
    fun getRecentQuickSaves(): Flow<List<QuickSaveEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickSave(entry: QuickSaveEntry)
}
