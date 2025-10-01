package app.dreamjar.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dreams")
data class DreamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val missionId: Int? = null,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long = 0,
    val startingFund: Long = 0,
    val expectedLumpSum: Long? = null,
    val expectedDateIso: String? = null,
    val targetDateIso: String? = null,
    val startingDateIso: String,
    val isArchived: Boolean = false,
    val status: String = "active",
    val notifyEnabled: Boolean = true,
    val notifyPrimaryDateIso: String? = null,
    val notifySecondaryDateIso: String? = null,
    val notifyTertiaryDateIso: String? = null,
    val notificationAcknowledged: Boolean = false,
    val isRainyFund: Boolean = false // explicit flag for Rainy Day fund
)
