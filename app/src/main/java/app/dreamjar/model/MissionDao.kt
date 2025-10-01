package app.dreamjar.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMission(mission: MissionEntity): Long

    @Update
    suspend fun updateMission(mission: MissionEntity)

    @Delete
    suspend fun deleteMission(mission: MissionEntity)

    // Reactive stream of active missions
    @Query("SELECT * FROM missions WHERE status = 'active'")
    fun getActiveMissionsFlow(): Flow<List<MissionEntity>>

    // Find by ID
    @Query("SELECT * FROM missions WHERE id = :id")
    suspend fun getMissionById(id: Int): MissionEntity?
}
