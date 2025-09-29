package app.dreamjar.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DreamEntity::class,
        SubDreamEntity::class,
        SavingsEntryEntity::class,
        CategoryEntity::class,
        TransferEntity::class,
        LumpsumEntity::class,
        BadgeEntity::class,
        NotificationLogEntity::class,
        AnalyticsEventEntity::class,
        ArchiveEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dreamDao(): DreamDao
    abstract fun savingsDao(): SavingsDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dreamjar_db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Pre-seed predefined categories on first DB creation
            CoroutineScope(Dispatchers.IO).launch {
                INSTANCE?.categoryDao()?.apply {
                    val predefined = listOf(
                        "Food",
                        "Clothes",
                        "Gadgets",
                        "Entertainment",
                        "Gifts",
                        "Guilty Pleasure",
                        "Travel",
                        "Subscriptions",
                        "Other"
                    )
                    predefined.forEach { name ->
                        insertCategory(
                            CategoryEntity(
                                name = name,
                                isPredefined = true
                            )
                        )
                    }
                }
            }
        }
    }
}
