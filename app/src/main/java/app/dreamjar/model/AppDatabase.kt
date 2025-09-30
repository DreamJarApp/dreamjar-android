// AppDatabase.kt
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
    entities = [DreamEntity::class, CategoryEntity::class, QuickSaveEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dreamDao(): DreamDao
    abstract fun categoryDao(): CategoryDao
    abstract fun quickSaveDao(): QuickSaveDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dreamjar.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Insert demo dreams when DB is first created
                            CoroutineScope(Dispatchers.IO).launch {
                                getDatabase(context).dreamDao().insertAll(
                                    DreamEntity(name = "New Phone", target = 50000, saved = 15000, targetDate = "2025-12-31"),
                                    DreamEntity(name = "Europe Trip", target = 200000, saved = 60000, targetDate = "2026-06-01"),
                                    DreamEntity(name = "Guitar", target = 15000, saved = 4000, targetDate = "2025-11-20")
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
