package app.dreamjar.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: DreamTransactionEntity): Long

    @Update
    suspend fun updateTransaction(tx: DreamTransactionEntity)

    @Delete
    suspend fun deleteTransaction(tx: DreamTransactionEntity)

    @Query("SELECT * FROM dream_transactions WHERE dreamId = :dreamId ORDER BY timestamp DESC")
    fun getTransactionsForDream(dreamId: Int): Flow<List<DreamTransactionEntity>>

    @Query("SELECT COUNT(*) FROM dream_transactions")
    suspend fun getTransactionsCountOnce(): Int
}
