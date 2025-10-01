package app.dreamjar.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickSaveDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickSave(entry: QuickSaveEntry)

    @Query("SELECT * FROM quick_saves ORDER BY timestamp DESC LIMIT 10")
    fun getLastTenQuickSaves(): Flow<List<QuickSaveEntry>>

    @Update
    suspend fun updateQuickSave(entry: QuickSaveEntry)

    @Delete
    suspend fun deleteQuickSave(entry: QuickSaveEntry)

    @Query("DELETE FROM quick_saves WHERE id = :id")
    suspend fun deleteById(id: Int)
}
