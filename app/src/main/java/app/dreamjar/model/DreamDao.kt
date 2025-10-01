package app.dreamjar.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DreamDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDream(dream: DreamEntity): Long

    @Update
    suspend fun updateDream(dream: DreamEntity)

    @Delete
    suspend fun deleteDream(dream: DreamEntity)

    // Reactive stream of active dreams (including rainy if not filtered)
    @Query("SELECT * FROM dreams WHERE isArchived = 0 AND status = 'active' ORDER BY id DESC")
    fun getActiveDreamsFlow(): Flow<List<DreamEntity>>

    // Flow excluding Rainy Day fund (for UI listing)
    @Query("SELECT * FROM dreams WHERE isRainyFund = 0 AND isArchived = 0 AND status = 'active' ORDER BY id DESC")
    fun getActiveNonRainyDreamsFlow(): Flow<List<DreamEntity>>

    // Snapshot list (used in seeding / synchronous checks)
    @Query("SELECT * FROM dreams WHERE isArchived = 0 AND status = 'active' ORDER BY id DESC")
    suspend fun getActiveDreamsFlowOnce(): List<DreamEntity>

    @Query("SELECT * FROM dreams WHERE isRainyFund = 0 AND isArchived = 0 AND status = 'active' ORDER BY id DESC")
    suspend fun getActiveNonRainyDreamsOnce(): List<DreamEntity>

    // Find by ID
    @Query("SELECT * FROM dreams WHERE id = :dreamId")
    suspend fun getDreamById(dreamId: Int): DreamEntity?

    // Find rainy fund if flagged
    @Query("SELECT * FROM dreams WHERE isRainyFund = 1 LIMIT 1")
    suspend fun getRainyFundOnce(): DreamEntity?

    // Find by exact name (helper)
    @Query("SELECT * FROM dreams WHERE name = :name LIMIT 1")
    suspend fun getDreamsByNameOnce(name: String): List<DreamEntity>
}
