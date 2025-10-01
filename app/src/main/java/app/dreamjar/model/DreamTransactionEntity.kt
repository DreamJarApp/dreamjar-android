package app.dreamjar.model

import androidx.room.*

@Entity(
    tableName = "dream_transactions",
    foreignKeys = [ForeignKey(
        entity = DreamEntity::class,
        parentColumns = ["id"],
        childColumns = ["dreamId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("dreamId")]
)
data class DreamTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dreamId: Int,
    val timestamp: Long,
    val amountChange: Long,
    val reason: String,        // QuickSave / Manual / Transfer / LumpSum / Edit
    val note: String?,         // user note for manual edits
    val newBalance: Long,
    val category: String? = null, // null for transfers
    val cause: String? = null     // transfer description
)
