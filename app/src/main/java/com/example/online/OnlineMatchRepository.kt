package com.example.online

import android.content.Context
import com.example.R
import com.example.chess.ChessEngine
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class OnlineMatchRepository(context: Context) {

    private val databaseId = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val matchesCol = db.collection(COLLECTION_MATCHES)

    suspend fun createRoom(
        playerName: String,
        avatarId: String,
        timeControlSeconds: Int
    ): Result<OnlineMatch> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        val safeName = playerName.trim().ifEmpty { user.displayName ?: "Player" }.take(40)
        val safeAvatar = avatarId.ifBlank { "av_crown" }.take(40)
        val safeClock = timeControlSeconds.coerceIn(0, 3600)

        return try {
            val code = generateUniqueRoomCode()
            val payload = hashMapOf<String, Any>(
                "hostUid" to user.uid,
                "hostName" to safeName,
                "hostAvatarId" to safeAvatar,
                "guestUid" to "",
                "guestName" to "",
                "guestAvatarId" to "",
                "playerUids" to listOf(user.uid),
                "fen" to ChessEngine.STARTING_FEN,
                "turn" to "WHITE",
                "status" to OnlineMatch.STATUS_WAITING,
                "winnerUid" to "",
                "lastMoveUci" to "",
                "moveCount" to 0,
                "timeControlSeconds" to safeClock,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            matchesCol.document(code).set(payload).await()
            val created = OnlineMatch(
                id = code,
                hostUid = user.uid,
                hostName = safeName,
                hostAvatarId = safeAvatar,
                playerUids = listOf(user.uid),
                fen = ChessEngine.STARTING_FEN,
                turn = "WHITE",
                status = OnlineMatch.STATUS_WAITING,
                moveCount = 0,
                timeControlSeconds = safeClock
            )
            Result.success(created)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, COLLECTION_MATCHES))
        }
    }

    suspend fun joinRoomByCode(
        rawCode: String,
        playerName: String,
        avatarId: String
    ): Result<OnlineMatch> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        val code = rawCode.trim().uppercase()
        if (!ROOM_CODE_REGEX.matches(code)) {
            return Result.failure(IllegalStateException("Enter a valid 6-character room code."))
        }
        val safeName = playerName.trim().ifEmpty { user.displayName ?: "Player" }.take(40)
        val safeAvatar = avatarId.ifBlank { "av_knight" }.take(40)

        return try {
            val docRef = matchesCol.document(code)
            val snap = docRef.get().await()
            val existing = OnlineMatch.fromSnapshot(snap)
                ?: return Result.failure(IllegalStateException("Room $code was not found."))

            if (existing.hostUid == user.uid) {
                return Result.failure(IllegalStateException("You created this room. Share code $code with a friend!"))
            }
            if (!existing.isWaiting) {
                return Result.failure(IllegalStateException("Room $code is already full or finished."))
            }

            docRef.update(
                mapOf(
                    "guestUid" to user.uid,
                    "guestName" to safeName,
                    "guestAvatarId" to safeAvatar,
                    "playerUids" to listOf(existing.hostUid, user.uid),
                    "status" to OnlineMatch.STATUS_ACTIVE,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                existing.copy(
                    guestUid = user.uid,
                    guestName = safeName,
                    guestAvatarId = safeAvatar,
                    playerUids = listOf(existing.hostUid, user.uid),
                    status = OnlineMatch.STATUS_ACTIVE
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_MATCHES/$code"))
        }
    }

    suspend fun submitMove(
        matchId: String,
        newFen: String,
        nextTurn: String,
        status: String,
        winnerUid: String,
        lastMoveUci: String,
        newMoveCount: Int
    ): Result<Unit> {
        return try {
            matchesCol.document(matchId).update(
                mapOf(
                    "fen" to newFen,
                    "turn" to nextTurn,
                    "status" to status,
                    "winnerUid" to winnerUid,
                    "lastMoveUci" to lastMoveUci,
                    "moveCount" to newMoveCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_MATCHES/$matchId"))
        }
    }

    suspend fun resignMatch(matchId: String, winnerUid: String): Result<Unit> {
        return try {
            matchesCol.document(matchId).update(
                mapOf(
                    "status" to OnlineMatch.STATUS_RESIGNED,
                    "winnerUid" to winnerUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_MATCHES/$matchId"))
        }
    }

    suspend fun cancelWaitingRoom(matchId: String): Result<Unit> {
        return try {
            matchesCol.document(matchId).delete().await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_MATCHES/$matchId"))
        }
    }

    fun observeMatch(matchId: String): Flow<OnlineMatch?> = callbackFlow {
        if (Firebase.auth.currentUser == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val registration: ListenerRegistration = matchesCol.document(matchId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "$COLLECTION_MATCHES/$matchId")
                    trySend(null)
                    return@addSnapshotListener
                }
                val match = snapshot?.let { OnlineMatch.fromSnapshot(it) }
                trySend(match)
            }
        awaitClose { registration.remove() }
    }

    fun observeOpenRooms(): Flow<List<OnlineMatch>> = callbackFlow {
        val currentUid = Firebase.auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val query: Query = matchesCol
            .whereEqualTo("status", OnlineMatch.STATUS_WAITING)
            .limit(20)
        val registration: ListenerRegistration = query.addSnapshotListener { snapshots, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, COLLECTION_MATCHES)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshots?.documents
                ?.mapNotNull { OnlineMatch.fromSnapshot(it) }
                ?.filter { it.hostUid != currentUid }
                ?.sortedByDescending { it.updatedAtMillis }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    private suspend fun generateUniqueRoomCode(): String {
        repeat(6) {
            val candidate = buildString(6) {
                repeat(6) {
                    append(ROOM_ALPHABET[Random.nextInt(ROOM_ALPHABET.length)])
                }
            }
            val snap = matchesCol.document(candidate).get().await()
            if (!snap.exists()) return candidate
        }
        return buildString(6) {
            repeat(6) {
                append(ROOM_ALPHABET[Random.nextInt(ROOM_ALPHABET.length)])
            }
        }
    }

    companion object {
        const val COLLECTION_MATCHES = "onlineMatches"
        private const val ROOM_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
    }
}
