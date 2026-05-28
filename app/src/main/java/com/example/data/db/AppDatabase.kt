package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. Entities (Data Models)
// ==========================================

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Single instance row
    val xp: Int = 0,
    val level: Int = 1,
    val gems: Int = 50, // Starting capital
    val streak: Int = 0,
    val lastActiveTime: Long = 0L,
    val equippedAvatar: String = "cyber_tajweed"
)

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelNumber: Int,
    val isUnlocked: Boolean,
    val starsEarned: Int, // 0 to 3 stars
    val isCompleted: Boolean,
    val score: Int = 0
)

@Entity(tableName = "daily_challenges")
data class DailyChallenge(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val target: Int,
    val current: Int,
    val gemReward: Int,
    val xpReward: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean
)

@Entity(tableName = "leaderboard_users")
data class LeaderboardUser(
    @PrimaryKey val name: String,
    val xp: Int,
    val avatar: String,
    val badge: String,
    val rank: Int = 0,
    val isRealUser: Boolean = false
)

@Entity(tableName = "unlocked_avatars")
data class UnlockedAvatar(
    @PrimaryKey val avatarId: String
)

// ==========================================
// 2. DAOs (Data Access Objects)
// ==========================================

@Dao
interface GameDao {
    // --- User Stats ---
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStatsDirect(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    // --- Level Progress ---
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun getAllLevelProgress(): Flow<List<LevelProgress>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :lvl LIMIT 1")
    suspend fun getLevelProgress(lvl: Int): LevelProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevelProgress(progress: LevelProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLevelProgress(list: List<LevelProgress>)

    // --- Daily Challenges ---
    @Query("SELECT * FROM daily_challenges ORDER BY id ASC")
    fun getDailyChallenges(): Flow<List<DailyChallenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChallenges(challenges: List<DailyChallenge>)

    @Update
    suspend fun updateChallenge(challenge: DailyChallenge)

    // --- Leaderboard ---
    @Query("SELECT * FROM leaderboard_users ORDER BY xp DESC")
    fun getLeaderboard(): Flow<List<LeaderboardUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardUsers(users: List<LeaderboardUser>)

    @Update
    suspend fun updateLeaderboardUser(user: LeaderboardUser)

    // --- Unlocked Avatars ---
    @Query("SELECT * FROM unlocked_avatars")
    fun getUnlockedAvatars(): Flow<List<UnlockedAvatar>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun unlockAvatar(avatar: UnlockedAvatar)
}

// ==========================================
// 3. Room Database
// ==========================================

@Database(
    entities = [
        UserStats::class,
        LevelProgress::class,
        DailyChallenge::class,
        LeaderboardUser::class,
        UnlockedAvatar::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val gameDao: GameDao
}
