package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "allowed_apps")
data class AllowedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isGame: Boolean,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "allowed_websites")
data class AllowedWebsiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "usage_logs", primaryKeys = ["dateKey", "appKey"])
data class UsageLogEntity(
    val dateKey: String,
    val appKey: String,
    val appLabel: String,
    val durationSeconds: Long
)

@Dao
interface KidyDao {
    @Query("SELECT * FROM allowed_apps ORDER BY addedAt ASC")
    fun observeAllowedApps(): Flow<List<AllowedAppEntity>>

    @Query("SELECT * FROM allowed_apps")
    suspend fun getAllAllowedAppsSync(): List<AllowedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllowedApp(app: AllowedAppEntity)

    @Query("DELETE FROM allowed_apps WHERE packageName = :packageName")
    suspend fun deleteAllowedApp(packageName: String)

    @Query("SELECT * FROM allowed_websites ORDER BY addedAt DESC")
    fun observeAllowedWebsites(): Flow<List<AllowedWebsiteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebsite(site: AllowedWebsiteEntity)

    @Query("DELETE FROM allowed_websites WHERE id = :id")
    suspend fun deleteWebsite(id: Int)

    @Query("SELECT * FROM usage_logs WHERE dateKey = :dateKey ORDER BY durationSeconds DESC")
    fun observeUsageForDate(dateKey: String): Flow<List<UsageLogEntity>>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM usage_logs WHERE dateKey = :dateKey")
    fun observeTotalSecondsForDate(dateKey: String): Flow<Long>

    @Query("SELECT * FROM usage_logs WHERE dateKey = :dateKey AND appKey = :appKey LIMIT 1")
    suspend fun getUsageEntry(dateKey: String, appKey: String): UsageLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsage(entry: UsageLogEntity)

    @Query("DELETE FROM usage_logs WHERE dateKey = :dateKey")
    suspend fun clearUsageForDate(dateKey: String)
}

@Database(
    entities = [AllowedAppEntity::class, AllowedWebsiteEntity::class, UsageLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KidyDatabase : RoomDatabase() {
    abstract fun kidyDao(): KidyDao

    companion object {
        @Volatile
        private var INSTANCE: KidyDatabase? = null

        fun getInstance(context: Context): KidyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KidyDatabase::class.java,
                    "kidy_launcher.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
