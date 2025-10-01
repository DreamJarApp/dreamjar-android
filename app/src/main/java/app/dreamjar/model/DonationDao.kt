package app.dreamjar.model

import androidx.room.*

@Dao
interface DonationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonation(d: DonationEntity): Long

    @Query("SELECT * FROM donations ORDER BY timestamp DESC")
    suspend fun getAllDonationsOnce(): List<DonationEntity>
}
