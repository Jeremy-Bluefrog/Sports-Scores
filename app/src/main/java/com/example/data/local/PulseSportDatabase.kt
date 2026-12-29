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
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_matches")
data class CachedMatchEntity(
    @PrimaryKey val id: String,
    val leagueId: String,
    val name: String,
    val shortName: String,
    val status: String,
    val statusDetail: String,
    val clock: String,
    val period: Int,
    val startTimeIso: String,
    val startTimeMillis: Long,
    val homeId: String,
    val homeName: String,
    val homeShortName: String,
    val homeAbbr: String,
    val homeLogo: String?,
    val homeColor: String?,
    val homeRecord: String,
    val homeScore: Int,
    val homeScoreText: String,
    val homeWinner: Boolean,
    val awayId: String,
    val awayName: String,
    val awayShortName: String,
    val awayAbbr: String,
    val awayLogo: String?,
    val awayColor: String?,
    val awayRecord: String,
    val awayScore: Int,
    val awayScoreText: String,
    val awayWinner: Boolean,
    val venue: String,
    val broadcastsCsv: String,
    val officialUrl: String?,
    val headline: String?,
    val hasHighlights: Boolean,
    val awayLinescoresCsv: String = "",
    val homeLinescoresCsv: String = "",
    val situationText: String? = null,
    val seriesOrRound: String? = null,
    val oddsDisplay: String? = null,
    val leaderSnippet: String? = null,
    val updatedAtMillis: Long
)

@Entity(tableName = "followed_matches")
data class FollowedMatchEntity(
    @PrimaryKey val matchId: String,
    val leagueId: String,
    val title: String,
    val alertScoring: Boolean,
    val alertKickoff: Boolean,
    val alertFinal: Boolean,
    val createdAt: Long
)

@Entity(tableName = "pinned_leagues")
data class PinnedLeagueEntity(
    @PrimaryKey val leagueId: String,
    val createdAt: Long
)

@Entity(tableName = "favorite_teams")
data class FavoriteTeamEntity(
    @PrimaryKey val teamKey: String,
    val teamId: String,
    val leagueId: String,
    val name: String,
    val abbreviation: String,
    val logoUrl: String?,
    val colorHex: String?,
    val createdAt: Long
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: String,
    val leagueId: String,
    val title: String,
    val body: String,
    val type: String,
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "alert_settings")
data class AlertSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val notificationsEnabled: Boolean = true,
    val scoreAlerts: Boolean = true,
    val leadChangeAlerts: Boolean = true,
    val kickoffReminders: Boolean = true,
    val finalScoreAlerts: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val autoPollSeconds: Int = 15,
    val darkTheme: Boolean = true,
    val dynamicColor: Boolean = true,
    val languageCode: String = "",
    val themeMode: String = "SYSTEM",
    val hideSpoilers: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val reminderLeadMinutes: Int = 30,
    val hideOdds: Boolean = false,
    val keepScreenOnLive: Boolean = false,
    val hideFinalScores: Boolean = false
)

@Entity(tableName = "saved_news")
data class SavedNewsEntity(
    @PrimaryKey val articleId: String,
    val leagueId: String,
    val headline: String,
    val description: String,
    val imageUrl: String?,
    val articleUrl: String?,
    val videoUrl: String?,
    val publishedDisplay: String,
    val isVideo: Boolean,
    val savedAt: Long
)

@Entity(tableName = "user_picks")
data class UserPickEntity(
    @PrimaryKey val matchId: String,
    val leagueId: String,
    val matchTitle: String,
    val pickedTeamId: String,
    val pickedTeamAbbr: String,
    val result: String,
    val createdAt: Long
)

@Dao
interface MatchCacheDao {
    @Query("SELECT * FROM cached_matches ORDER BY CASE status WHEN 'LIVE' THEN 0 WHEN 'UPCOMING' THEN 1 ELSE 2 END, startTimeMillis ASC")
    fun observeAll(): Flow<List<CachedMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedMatchEntity>)

    @Query("DELETE FROM cached_matches WHERE updatedAtMillis < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)

    @Transaction
    suspend fun upsertAndPrune(items: List<CachedMatchEntity>, cutoffMillis: Long?) {
        upsertAll(items)
        if (cutoffMillis != null) {
            pruneOlderThan(cutoffMillis)
        }
    }
}

@Dao
interface FollowedMatchDao {
    @Query("SELECT * FROM followed_matches ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FollowedMatchEntity>>

    @Query("SELECT * FROM followed_matches WHERE matchId = :matchId LIMIT 1")
    suspend fun getById(matchId: String): FollowedMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FollowedMatchEntity)

    @Query("DELETE FROM followed_matches WHERE matchId = :matchId")
    suspend fun deleteById(matchId: String)
}

@Dao
interface PinnedLeagueDao {
    @Query("SELECT * FROM pinned_leagues ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<PinnedLeagueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PinnedLeagueEntity)

    @Query("DELETE FROM pinned_leagues WHERE leagueId = :leagueId")
    suspend fun deleteById(leagueId: String)
}

@Dao
interface FavoriteTeamDao {
    @Query("SELECT * FROM favorite_teams ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteTeamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FavoriteTeamEntity)

    @Query("DELETE FROM favorite_teams WHERE teamKey = :teamKey")
    suspend fun deleteByKey(teamKey: String)
}

@Dao
interface NotificationLogDao {
    @Query("SELECT * FROM notification_logs ORDER BY timestamp DESC LIMIT 80")
    fun observeAll(): Flow<List<NotificationLogEntity>>

    @Query("SELECT COUNT(*) FROM notification_logs WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: NotificationLogEntity): Long

    @Query("UPDATE notification_logs SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notification_logs SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notification_logs")
    suspend fun clearAll()

    @Query("DELETE FROM notification_logs WHERE timestamp < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)

    @Query("DELETE FROM notification_logs WHERE id NOT IN (SELECT id FROM notification_logs ORDER BY timestamp DESC LIMIT :maxRows)")
    suspend fun pruneExcessKeepLatest(maxRows: Int = 200)
}

@Dao
interface AlertSettingsDao {
    @Query("SELECT * FROM alert_settings WHERE id = 1")
    fun observe(): Flow<AlertSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: AlertSettingsEntity)
}

@Dao
interface SavedNewsDao {
    @Query("SELECT * FROM saved_news ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<SavedNewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedNewsEntity)

    @Query("DELETE FROM saved_news WHERE articleId = :articleId")
    suspend fun deleteById(articleId: String)
}

@Dao
interface UserPickDao {
    @Query("SELECT * FROM user_picks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<UserPickEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: UserPickEntity)

    @Query("DELETE FROM user_picks WHERE matchId = :matchId")
    suspend fun deleteByMatchId(matchId: String)

    @Query("DELETE FROM user_picks")
    suspend fun clearAll()
}

@Database(
    entities = [
        CachedMatchEntity::class,
        FollowedMatchEntity::class,
        NotificationLogEntity::class,
        AlertSettingsEntity::class,
        PinnedLeagueEntity::class,
        FavoriteTeamEntity::class,
        SavedNewsEntity::class,
        UserPickEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class PulseSportDatabase : RoomDatabase() {
    abstract fun matchCacheDao(): MatchCacheDao
    abstract fun followedMatchDao(): FollowedMatchDao
    abstract fun notificationLogDao(): NotificationLogDao
    abstract fun alertSettingsDao(): AlertSettingsDao
    abstract fun pinnedLeagueDao(): PinnedLeagueDao
    abstract fun favoriteTeamDao(): FavoriteTeamDao
    abstract fun savedNewsDao(): SavedNewsDao
    abstract fun userPickDao(): UserPickDao

    companion object {
        @Volatile
        private var INSTANCE: PulseSportDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE alert_settings SET dynamicColor = 1 WHERE id = 1")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN languageCode TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN awayLinescoresCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN homeLinescoresCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN situationText TEXT")
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN seriesOrRound TEXT")
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN oddsDisplay TEXT")
                db.execSQL("ALTER TABLE cached_matches ADD COLUMN leaderSnippet TEXT")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `pinned_leagues` (`leagueId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`leagueId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorite_teams` (`teamKey` TEXT NOT NULL, `teamId` TEXT NOT NULL, `leagueId` TEXT NOT NULL, `name` TEXT NOT NULL, `abbreviation` TEXT NOT NULL, `logoUrl` TEXT, `colorHex` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`teamKey`))"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'SYSTEM'")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN hideSpoilers INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN hapticsEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN quietHoursEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN quietStartHour INTEGER NOT NULL DEFAULT 23")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN quietEndHour INTEGER NOT NULL DEFAULT 7")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN reminderLeadMinutes INTEGER NOT NULL DEFAULT 30")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_news` (`articleId` TEXT NOT NULL, `leagueId` TEXT NOT NULL, `headline` TEXT NOT NULL, `description` TEXT NOT NULL, `imageUrl` TEXT, `articleUrl` TEXT, `videoUrl` TEXT, `publishedDisplay` TEXT NOT NULL, `isVideo` INTEGER NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`articleId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_picks` (`matchId` TEXT NOT NULL, `leagueId` TEXT NOT NULL, `matchTitle` TEXT NOT NULL, `pickedTeamId` TEXT NOT NULL, `pickedTeamAbbr` TEXT NOT NULL, `result` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`matchId`))"
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN hideOdds INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN keepScreenOnLive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alert_settings ADD COLUMN hideFinalScores INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): PulseSportDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PulseSportDatabase::class.java,
                    "pulsesport.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
