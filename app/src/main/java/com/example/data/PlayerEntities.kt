package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String,
    val playerId: String,
    val coins: Int,
    val xp: Int,
    val level: Int,
    val totalGames: Int,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val hintsCount: Int,
    val undosCount: Int,
    val selectedAvatarId: String,
    val selectedFrameId: String,
    val selectedBoardId: String,
    val selectedPieceSetId: String,
    val ownedAvatarsCsv: String,
    val ownedFramesCsv: String,
    val ownedBoardsCsv: String,
    val ownedPieceSetsCsv: String,
    val solvedPuzzlesCsv: String,
    val soundEnabled: Boolean,
    val hapticsEnabled: Boolean,
    val showHintsDefault: Boolean,
    val showCoordsDefault: Boolean,
    val dailyClaimDay: Int,
    val lastDailyClaimEpochDay: Long,
    val shopPurchasesCount: Int,
    val botWinsCount: Int,
    val puzzlesSolvedCount: Int
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val playerId: String,
    val displayName: String,
    val avatarId: String,
    val frameId: String,
    val rating: Int,
    val addedAtMs: Long
)

@Entity(tableName = "mission_claims")
data class MissionClaimEntity(
    @PrimaryKey val missionId: String,
    val claimedAtMs: Long
)
