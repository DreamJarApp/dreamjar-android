package app.dreamjar.model

import androidx.room.*

@Dao
interface DreamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDream(dream: DreamEntity)

    @Query("SELECT * FROM dreams WHERE status = :status")
    suspend fun getDreamsByStatus(status: String = "active"): List<DreamEntity>
}

@Dao
interface SavingsDao {
    @Insert
    suspend fun insertSaving(entry: SavingsEntryEntity)

    @Query("SELECT * FROM savings_entries ORDER BY timestamp DESC")
    suspend fun getAllSavings(): List<SavingsEntryEntity>
}

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Query("SELECT * FROM categories ORDER BY isPredefined DESC, name ASC")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE name LIKE :query LIMIT 10")
    suspend fun searchCategories(query: String): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int
}
