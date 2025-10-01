package app.dreamjar.model

import androidx.room.*

@Dao
interface PhraseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhrase(phrase: PhraseEntity)

    @Query("SELECT COUNT(*) FROM phrases")
    suspend fun getCountOnce(): Int

    @Query("SELECT * FROM phrases WHERE category = :category AND language = :language ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomPhrase(category: String, language: String = "en"): PhraseEntity?
}
