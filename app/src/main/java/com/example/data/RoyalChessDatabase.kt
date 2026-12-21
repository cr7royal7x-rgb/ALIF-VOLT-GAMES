package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("DELETE FROM player_profile")
    suspend fun clearAll()
}

@Dao
interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY addedAtMs DESC")
    fun observeFriends(): Flow<List<FriendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriend(friend: FriendEntity)

    @Query("DELETE FROM friends WHERE playerId = :playerId")
    suspend fun deleteFriend(playerId: String)

    @Query("DELETE FROM friends")
    suspend fun clearAll()
}

@Dao
interface MissionClaimDao {
    @Query("SELECT * FROM mission_claims")
    fun observeClaims(): Flow<List<MissionClaimEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClaim(claim: MissionClaimEntity)

    @Query("DELETE FROM mission_claims")
    suspend fun clearAll()
}

@Database(
    entities = [PlayerProfileEntity::class, FriendEntity::class, MissionClaimEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RoyalChessDatabase : RoomDatabase() {
    abstract fun profileDao(): PlayerProfileDao
    abstract fun friendDao(): FriendDao
    abstract fun missionClaimDao(): MissionClaimDao

    companion object {
        @Volatile
        private var INSTANCE: RoyalChessDatabase? = null

        fun getInstance(context: Context): RoyalChessDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoyalChessDatabase::class.java,
                    "royal_chess.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
