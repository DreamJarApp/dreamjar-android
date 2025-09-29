package app.dreamjar.model

import androidx.room.*
import java.util.*

// ---------------- DREAMS ----------------
@Entity(tableName = "dreams")
data class DreamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val target: Int,
    val saved: Int = 0,
    val parentMissionId: Int? = null, // Null if standalone
    val targetDate: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "active" // active, completed, broken, archived
)

// ---------------- SUB-DREAMS (optional) ----------------
@Entity(tableName = "sub_dreams")
data class SubDreamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dreamId: Int, // parent dream
    val name: String,
    val target: Int,
    val saved: Int = 0,
    val targetDate: Long
)

// ---------------- SAVINGS ----------------
@Entity(tableName = "savings_entries")
data class SavingsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int,
    val categoryId: Int,
    val rainyDay: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val allocationJson: String // store split details
)

// ---------------- CATEGORIES ----------------
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isPredefined: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ---------------- TRANSFERS ----------------
@Entity(tableName = "transfers")
data class TransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fromDreamId: Int?,
    val toDreamId: Int?,
    val amount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// ---------------- LUMPSUMS ----------------
@Entity(tableName = "lumpsums")
data class LumpsumEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dreamId: Int,
    val expectedDate: Long,
    val amount: Int,
    val status: String = "pending" // pending, missed, done
)

// ---------------- BADGES ----------------
@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val unlockedAt: Long? = null
)

// ---------------- NOTIFICATIONS LOG ----------------
@Entity(tableName = "notifications_log")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ---------------- ANALYTICS EVENTS ----------------
@Entity(tableName = "analytics_events")
data class AnalyticsEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventType: String,
    val metadata: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ---------------- ARCHIVE ----------------
@Entity(tableName = "archive")
data class ArchiveEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dreamId: Int,
    val reason: String,
    val archivedAt: Long = System.currentTimeMillis()
)
