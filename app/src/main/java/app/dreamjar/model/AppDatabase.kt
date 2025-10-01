package app.dreamjar.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.*
import org.json.JSONObject

@Database(
    entities = [
        UserEntity::class,
        DreamEntity::class,
        MissionEntity::class,
        DreamTransactionEntity::class,
        PhraseEntity::class,
        QuickSaveEntry::class,
        UserStats::class,
        DonationEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun dreamDao(): DreamDao
    abstract fun missionDao(): MissionDao
    abstract fun transactionDao(): TransactionDao
    abstract fun phraseDao(): PhraseDao
    abstract fun quickSaveDao(): QuickSaveDao
    abstract fun userStatsDao(): UserStatsDao
    abstract fun donationDao(): DonationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val inst = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dreamjar_db"
                )
                    .fallbackToDestructiveMigration() // dev-only; replace for prod
                    .addCallback(SeedCallback(context))
                    .build()
                INSTANCE = inst
                inst
            }
        }

        private class SeedCallback(private val context: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // onCreate called only when DB is created first time; seed there as well
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        safeSeed(context, database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                // onOpen may be called multiple times; ensure idempotent seeding
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        safeSeed(context, database)
                    }
                }
            }
        }

        private suspend fun safeSeed(context: Context, db: AppDatabase) {
            try {
                val dreamDao = db.dreamDao()
                val missionDao = db.missionDao()
                val txDao = db.transactionDao()
                val phraseDao = db.phraseDao()
                val quickSaveDao = db.quickSaveDao()
                val statsDao = db.userStatsDao()
                val donationDao = db.donationDao()

                // 1) Ensure a Rainy Day fund exists (flag isRainyFund)
                val rainy = dreamDao.getRainyFundOnce()
                if (rainy == null) {
                    val rainyInsertedId = dreamDao.insertDream(
                        DreamEntity(
                            name = "Rainy Day Fund",
                            targetAmount = 0L, // no limit
                            startingFund = 0,
                            savedAmount = 0,
                            startingDateIso = currentIsoDate(),
                            isRainyFund = true
                        )
                    )
                    // no further action
                }

                // 2) Seed a sample mission with 3-4 elements if no non-rainy dreams exist
                val nonRainy = dreamDao.getActiveNonRainyDreamsOnce()
                if (nonRainy.isEmpty()) {
                    val missionId = missionDao.insertMission(MissionEntity(name = "Trip to Paris")).toInt()
                    val dreams = listOf(
                        DreamEntity(missionId = missionId, name = "Tickets", targetAmount = 50000, startingDateIso = currentIsoDate()),
                        DreamEntity(missionId = missionId, name = "Hotels", targetAmount = 70000, startingDateIso = currentIsoDate()),
                        DreamEntity(missionId = missionId, name = "Shopping", targetAmount = 30000, startingDateIso = currentIsoDate()),
                        DreamEntity(missionId = missionId, name = "Food", targetAmount = 20000, startingDateIso = currentIsoDate())
                    )
                    dreams.forEach { dreamDao.insertDream(it) }
                }

                // 3) Seed one sample transaction if none exists
                val txCount = txDao.getTransactionsCountOnce()
                if (txCount == 0) {
                    // prefer rainy fund if available
                    val rainyFund = dreamDao.getRainyFundOnce()
                    val targetDreamId = rainyFund?.id ?: dreamDao.getActiveDreamsFlowOnce().firstOrNull()?.id ?: -1
                    if (targetDreamId != -1) {
                        txDao.insertTransaction(
                            DreamTransactionEntity(
                                dreamId = targetDreamId,
                                timestamp = System.currentTimeMillis(),
                                amountChange = 1000,
                                reason = "QuickSave",
                                note = "Initial sample save",
                                newBalance = 1000,
                                category = "Other",
                                cause = null
                            )
                        )
                        // update dream snapshot
                        val d = dreamDao.getDreamById(targetDreamId)
                        if (d != null) dreamDao.updateDream(d.copy(savedAmount = d.savedAmount + 1000))
                    }
                }

                // 4) Ensure user stats exists
                val stats = statsDao.getStatsOnce()
                if (stats == null) {
                    statsDao.insertStats(UserStats()) // defaults
                }

                // 5) Load phrases from assets if empty
                val phraseCount = phraseDao.getCountOnce()
                if (phraseCount == 0) {
                    seedPhrasesFromAssets(context, phraseDao)
                }

                // 6) optional: seed a sample quicksave (persisted)
                val lastQuick = quickSaveDao.getLastTenQuickSaves()
                // can't call Flow here easily - skip seeding quicksaves; transactions cover sample data

            } catch (t: Throwable) {
                t.printStackTrace()
            }
        }

        private fun currentIsoDate(): String = java.time.LocalDate.now().toString()

        private fun seedPhrasesFromAssets(context: Context, phraseDao: PhraseDao) {
            try {
                val inputStream = context.assets.open("phrases.json")
                val json = inputStream.bufferedReader().use { it.readText() }
                val obj = JSONObject(json)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val cat = keys.next()
                    val arr = obj.getJSONArray(cat)
                    for (i in 0 until arr.length()) {
                        val text = arr.getString(i)
                        CoroutineScope(Dispatchers.IO).launch {
                            phraseDao.insertPhrase(PhraseEntity(text = text, category = cat, language = "en"))
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
