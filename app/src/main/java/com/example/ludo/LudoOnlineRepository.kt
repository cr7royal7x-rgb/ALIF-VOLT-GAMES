package com.example.ludo

import android.content.Context
import com.example.R
import com.example.online.OperationType
import com.example.online.handleFirestoreError
import com.example.update.SecurityShield
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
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

class LudoOnlineRepository(context: Context) {

    private val databaseId = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val matchesCol = db.collection(COLLECTION_LUDO_MATCHES)

    suspend fun createRoom(
        playerName: String,
        avatarId: String,
        maxPlayers: Int
    ): Result<LudoOnlineMatch> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        val safeName = SecurityShield.sanitizeDisplayName(
            playerName.trim().ifEmpty { user.displayName ?: "Royal Player" }
        )
        val safeAvatar = avatarId.ifBlank { "av_king" }.take(40)
        val safeMax = if (maxPlayers == 2) 2 else 4

        return try {
            val code = generateUniqueRoomCode()
            val payload = hashMapOf<String, Any>(
                "hostUid" to user.uid,
                "hostName" to safeName,
                "maxPlayers" to safeMax,
                "playerUids" to listOf(user.uid),
                "playerNames" to listOf(safeName),
                "playerAvatars" to listOf(safeAvatar),
                "playerColors" to listOf(LudoColor.RED.name),
                "boardState" to LudoEngine.INITIAL_BOARD_STRING,
                "currentTurnIndex" to 0,
                "diceValue" to 0,
                "phase" to "roll",
                "consecutiveSixes" to 0,
                "moveCount" to 0,
                "lastAction" to "Room $code created",
                "status" to LudoOnlineMatch.STATUS_WAITING,
                "winnerUid" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            matchesCol.document(code).set(payload).await()
            Result.success(
                LudoOnlineMatch(
                    id = code,
                    hostUid = user.uid,
                    hostName = safeName,
                    maxPlayers = safeMax,
                    playerUids = listOf(user.uid),
                    playerNames = listOf(safeName),
                    playerAvatars = listOf(safeAvatar),
                    playerColors = listOf(LudoColor.RED.name),
                    boardState = LudoEngine.INITIAL_BOARD_STRING,
                    lastAction = "Room $code created",
                    status = LudoOnlineMatch.STATUS_WAITING
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, COLLECTION_LUDO_MATCHES))
        }
    }

    suspend fun joinRoomByCode(
        rawCode: String,
        playerName: String,
        avatarId: String
    ): Result<LudoOnlineMatch> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        val code = SecurityShield.sanitizeRoomCode(rawCode)
        if (!SecurityShield.isValidRoomCode(code)) {
            return Result.failure(IllegalStateException("Enter a valid 6-character room code."))
        }
        val safeName = SecurityShield.sanitizeDisplayName(
            playerName.trim().ifEmpty { user.displayName ?: "Player" }
        )
        val safeAvatar = avatarId.ifBlank { "av_knight" }.take(40)

        return try {
            val docRef = matchesCol.document(code)
            val snap = docRef.get().await()
            val existing = fromSnapshot(snap)
                ?: return Result.failure(IllegalStateException("Ludo room $code not found."))

            if (user.uid in existing.playerUids) {
                return Result.success(existing)
            }
            if (!existing.isWaiting || existing.playerUids.size >= existing.maxPlayers) {
                return Result.failure(IllegalStateException("Room $code is already full or started."))
            }

            val nextColor = assignNextColor(existing.maxPlayers, existing.playerColors)
            val newUids = existing.playerUids + user.uid
            val newNames = existing.playerNames + safeName
            val newAvatars = existing.playerAvatars + safeAvatar
            val newColors = existing.playerColors + nextColor.name
            val nextStatus = if (newUids.size >= existing.maxPlayers) {
                LudoOnlineMatch.STATUS_ACTIVE
            } else {
                LudoOnlineMatch.STATUS_WAITING
            }
            val action = "$safeName joined as ${nextColor.displayName}".take(85)

            docRef.update(
                mapOf(
                    "playerUids" to newUids,
                    "playerNames" to newNames,
                    "playerAvatars" to newAvatars,
                    "playerColors" to newColors,
                    "status" to nextStatus,
                    "lastAction" to action,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                existing.copy(
                    playerUids = newUids,
                    playerNames = newNames,
                    playerAvatars = newAvatars,
                    playerColors = newColors,
                    status = nextStatus,
                    lastAction = action
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_LUDO_MATCHES/$code"))
        }
    }

    suspend fun startRoomMatch(matchId: String): Result<Unit> {
        return try {
            matchesCol.document(matchId).update(
                mapOf(
                    "status" to LudoOnlineMatch.STATUS_ACTIVE,
                    "lastAction" to "Match started! Roll the dice!",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_LUDO_MATCHES/$matchId"))
        }
    }

    suspend fun submitAction(
        matchId: String,
        boardState: String,
        currentTurnIndex: Int,
        diceValue: Int,
        phase: String,
        consecutiveSixes: Int,
        newMoveCount: Int,
        lastAction: String,
        status: String = LudoOnlineMatch.STATUS_ACTIVE,
        winnerUid: String = ""
    ): Result<Unit> {
        return try {
            matchesCol.document(matchId).update(
                mapOf(
                    "boardState" to boardState,
                    "currentTurnIndex" to currentTurnIndex,
                    "diceValue" to diceValue.coerceIn(0, 6),
                    "phase" to phase,
                    "consecutiveSixes" to consecutiveSixes.coerceIn(0, 3),
                    "moveCount" to newMoveCount,
                    "lastAction" to lastAction.take(85),
                    "status" to status,
                    "winnerUid" to winnerUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_LUDO_MATCHES/$matchId"))
        }
    }

    suspend fun leaveMatch(matchId: String, playerName: String): Result<Unit> {
        return try {
            matchesCol.document(matchId).update(
                mapOf(
                    "status" to LudoOnlineMatch.STATUS_ABANDONED,
                    "winnerUid" to "",
                    "lastAction" to "$playerName left the table".take(85),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_LUDO_MATCHES/$matchId"))
        }
    }

    suspend fun deleteWaitingRoom(matchId: String): Result<Unit> {
        return try {
            matchesCol.document(matchId).delete().await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_LUDO_MATCHES/$matchId"))
        }
    }

    fun observeMatch(matchId: String): Flow<LudoOnlineMatch?> = callbackFlow {
        if (Firebase.auth.currentUser == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val registration: ListenerRegistration = matchesCol.document(matchId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "$COLLECTION_LUDO_MATCHES/$matchId")
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.let { fromSnapshot(it) })
            }
        awaitClose { registration.remove() }
    }

    fun observeOpenRooms(): Flow<List<LudoOnlineMatch>> = callbackFlow {
        val currentUid = Firebase.auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val query: Query = matchesCol
            .whereEqualTo("status", LudoOnlineMatch.STATUS_WAITING)
            .limit(20)
        val registration: ListenerRegistration = query.addSnapshotListener { snapshots, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, COLLECTION_LUDO_MATCHES)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshots?.documents
                ?.mapNotNull { fromSnapshot(it) }
                ?.filter { currentUid !in it.playerUids && it.playerUids.size < it.maxPlayers }
                ?.sortedByDescending { it.updatedAtMillis }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    private fun assignNextColor(maxPlayers: Int, taken: List<String>): LudoColor {
        val order = if (maxPlayers == 2) {
            listOf(LudoColor.RED, LudoColor.YELLOW)
        } else {
            listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
        }
        return order.firstOrNull { it.name !in taken } ?: LudoColor.GREEN
    }

    private suspend fun generateUniqueRoomCode(): String {
        repeat(6) {
            val candidate = buildString(6) {
                repeat(6) { append(ROOM_ALPHABET[Random.nextInt(ROOM_ALPHABET.length)]) }
            }
            val snap = matchesCol.document(candidate).get().await()
            if (!snap.exists()) return candidate
        }
        return buildString(6) {
            repeat(6) { append(ROOM_ALPHABET[Random.nextInt(ROOM_ALPHABET.length)]) }
        }
    }

    private fun fromSnapshot(doc: DocumentSnapshot): LudoOnlineMatch? {
        if (!doc.exists()) return null
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        @Suppress("UNCHECKED_CAST")
        val uids = (data["playerUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val names = (data["playerNames"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val avatars = (data["playerAvatars"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val colors = (data["playerColors"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val updatedTs = data["updatedAt"] as? com.google.firebase.Timestamp

        return LudoOnlineMatch(
            id = doc.id,
            hostUid = (data["hostUid"] as? String).orEmpty(),
            hostName = (data["hostName"] as? String).orEmpty(),
            maxPlayers = (data["maxPlayers"] as? Number)?.toInt() ?: 4,
            playerUids = uids,
            playerNames = names,
            playerAvatars = avatars,
            playerColors = colors,
            boardState = (data["boardState"] as? String).orEmpty().ifBlank { LudoEngine.INITIAL_BOARD_STRING },
            currentTurnIndex = (data["currentTurnIndex"] as? Number)?.toInt() ?: 0,
            diceValue = (data["diceValue"] as? Number)?.toInt() ?: 0,
            phase = (data["phase"] as? String).orEmpty().ifBlank { "roll" },
            consecutiveSixes = (data["consecutiveSixes"] as? Number)?.toInt() ?: 0,
            moveCount = (data["moveCount"] as? Number)?.toInt() ?: 0,
            lastAction = (data["lastAction"] as? String).orEmpty(),
            status = (data["status"] as? String).orEmpty().ifBlank { LudoOnlineMatch.STATUS_WAITING },
            winnerUid = (data["winnerUid"] as? String).orEmpty(),
            updatedAtMillis = updatedTs?.toDate()?.time ?: 0L
        )
    }

    companion object {
        const val COLLECTION_LUDO_MATCHES = "ludoMatches"
        private const val ROOM_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
    }
}
