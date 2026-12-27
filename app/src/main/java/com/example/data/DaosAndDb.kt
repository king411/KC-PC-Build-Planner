package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface PartDao {
    @Query("SELECT * FROM parts ORDER BY category ASC, priceInr ASC")
    fun observeAll(): Flow<List<PartEntity>>

    @Query("SELECT * FROM parts WHERE inStock = 1 ORDER BY category ASC, priceInr ASC")
    suspend fun getInStockOnce(): List<PartEntity>

    @Query("SELECT COUNT(*) FROM parts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(part: PartEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(parts: List<PartEntity>)

    @Update
    suspend fun update(part: PartEntity)

    @Delete
    suspend fun delete(part: PartEntity)

    @Query("DELETE FROM parts")
    suspend fun deleteAll()
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<QuoteEntity>>

    @Query(
        "SELECT * FROM quotes WHERE customerName LIKE '%' || :query || '%' " +
            "OR customerMobile LIKE '%' || :query || '%' " +
            "OR quoteNumber LIKE '%' || :query || '%' " +
            "ORDER BY createdAtMillis DESC"
    )
    fun search(query: String): Flow<List<QuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quote: QuoteEntity): Long

    @Delete
    suspend fun delete(quote: QuoteEntity)
}

@Database(
    entities = [PartEntity::class, QuoteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class KingDatabase : RoomDatabase() {
    abstract fun partDao(): PartDao
    abstract fun quoteDao(): QuoteDao

    companion object {
        @Volatile
        private var INSTANCE: KingDatabase? = null

        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): KingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { db ->
                    INSTANCE = db
                    // Also guarantee pre-population if app was opened with an empty DB
                    dbScope.launch {
                        if (db.partDao().count() == 0) {
                            db.partDao().insertAll(DefaultRateList.parts)
                        }
                    }
                }
            }
        }

        private fun buildDatabase(appContext: Context): KingDatabase {
            return Room.databaseBuilder(
                appContext,
                KingDatabase::class.java,
                "king_computer_planner.db"
            ).addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    dbScope.launch {
                        INSTANCE?.partDao()?.insertAll(DefaultRateList.parts)
                    }
                }
            }).build()
        }
    }
}
