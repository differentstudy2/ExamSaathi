package com.example.data.realtime

import android.content.Context
import android.util.Log
import com.example.util.ExamSaathiConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class RealtimeBattlePlayerScore(
    val uid: String = "",
    val score: Int = 0,
    val questionIndex: Int = 0,
    val finished: Boolean = false
)

data class RealtimeBattleRoom(
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val classId: String = "",
    val subjectId: String = "",
    val status: String = "waiting",
    val createdAt: Long = 0L,
    val scores: Map<String, RealtimeBattlePlayerScore> = emptyMap()
)

data class LiveSquadMember(
    val uid: String = "",
    val name: String = "",
    val subject: String = "",
    val activeSince: Long = 0L
)

/**
 * Low-latency Firebase Realtime Database service for:
 * 1. Live student online presence (`presence/{uid}`) with automatic `onDisconnect()` cleanup.
 * 2. Real-time 1v1 multiplayer quiz battle rooms (`battle_rooms/{roomCode}`).
 * 3. Live study squad active member presence (`squad_presence/{squadId}/{uid}`).
 *
 * Gracefully degrades if Realtime Database has not yet been created in Firebase Console.
 */
class RealtimeDatabaseService(private val context: Context) {

    private val appContext = context.applicationContext

    private val databaseInstance: FirebaseDatabase? by lazy {
        try {
            val isUnitTest = try {
                Class.forName("org.robolectric.Robolectric") != null
            } catch (_: Throwable) {
                false
            }
            if (isUnitTest || FirebaseApp.getApps(appContext).isEmpty()) {
                null
            } else {
                Firebase.database
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Realtime Database unavailable (create RTDB instance in Firebase Console): ${e.message}")
            null
        }
    }

    val isAvailable: Boolean
        get() = databaseInstance != null

    /**
     * Marks a 13+ signed-in student as online and registers an automatic `onDisconnect().removeValue()`
     * hook so their presence disappears immediately if the app closes or network drops.
     */
    fun setUserOnlinePresence(userId: String, classId: String) {
        if (userId.isBlank()) return
        val db = databaseInstance ?: return
        try {
            val userRef = db.getReference(NODE_PRESENCE).child(userId)
            userRef.onDisconnect().removeValue()
            userRef.setValue(
                mapOf(
                    "online" to true,
                    "classId" to classId.ifBlank { "class_10_wbbse" }.take(40),
                    "lastSeen" to ServerValue.TIMESTAMP
                )
            ).addOnFailureListener { e ->
                Log.d(TAG, "RTDB presence update deferred: ${e.message}")
            }
        } catch (e: Throwable) {
            Log.d(TAG, "RTDB setUserOnlinePresence skipped: ${e.message}")
        }
    }

    fun clearUserPresence(userId: String) {
        if (userId.isBlank()) return
        val db = databaseInstance ?: return
        try {
            db.getReference(NODE_PRESENCE).child(userId).removeValue()
        } catch (_: Throwable) {}
    }

    /**
     * Streams the live count of currently online students from `presence/`.
     */
    fun observeOnlineStudentsCount(): Flow<Int> = callbackFlow {
        val db = databaseInstance
        if (db == null) {
            close()
            return@callbackFlow
        }
        val ref = db.getReference(NODE_PRESENCE)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.childrenCount.toInt())
            }

            override fun onCancelled(error: DatabaseError) {
                Log.d(TAG, "RTDB presence observer cancelled: ${error.message}")
            }
        }
        try {
            ref.addValueEventListener(listener)
        } catch (e: Throwable) {
            Log.d(TAG, "RTDB presence observer unavailable: ${e.message}")
            close()
            return@callbackFlow
        }
        awaitClose {
            runCatching { ref.removeEventListener(listener) }
        }
    }

    /**
     * Creates a new low-latency 1v1 quiz battle room in `battle_rooms/{roomCode}`.
     */
    suspend fun createBattleRoom(
        roomCode: String,
        hostUid: String,
        hostName: String,
        classId: String,
        subjectId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val db = databaseInstance
            ?: return@withContext Result.failure(IllegalStateException("Realtime Database unavailable"))
        if (roomCode.isBlank() || hostUid.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Invalid room or host"))
        }
        try {
            val safeCode = sanitizeKey(roomCode)
            val ref = db.getReference(NODE_BATTLE_ROOMS).child(safeCode)
            val payload = mapOf(
                "roomCode" to safeCode,
                "hostUid" to hostUid,
                "hostName" to ExamSaathiConfig.toLeaderboardFirstName(hostName),
                "guestUid" to "",
                "guestName" to "",
                "classId" to classId,
                "subjectId" to subjectId,
                "status" to "waiting",
                "createdAt" to ServerValue.TIMESTAMP
            )
            ref.setValue(payload).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Log.w(TAG, "createBattleRoom failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Joins an existing waiting 1v1 battle room and transitions it to `active`.
     */
    suspend fun joinBattleRoom(
        roomCode: String,
        guestUid: String,
        guestName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val db = databaseInstance
            ?: return@withContext Result.failure(IllegalStateException("Realtime Database unavailable"))
        if (roomCode.isBlank() || guestUid.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Invalid room or guest"))
        }
        try {
            val safeCode = sanitizeKey(roomCode)
            val ref = db.getReference(NODE_BATTLE_ROOMS).child(safeCode)
            ref.updateChildren(
                mapOf(
                    "guestUid" to guestUid,
                    "guestName" to ExamSaathiConfig.toLeaderboardFirstName(guestName),
                    "status" to "active"
                )
            ).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Log.w(TAG, "joinBattleRoom failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Updates a player's live score and question progress inside a battle room.
     */
    suspend fun updateBattleScore(
        roomCode: String,
        playerUid: String,
        score: Int,
        questionIndex: Int,
        finished: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val db = databaseInstance
            ?: return@withContext Result.failure(IllegalStateException("Realtime Database unavailable"))
        if (roomCode.isBlank() || playerUid.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Invalid room or player"))
        }
        try {
            val safeCode = sanitizeKey(roomCode)
            val scoreRef = db.getReference(NODE_BATTLE_ROOMS)
                .child(safeCode)
                .child("scores")
                .child(playerUid)
            scoreRef.setValue(
                mapOf(
                    "uid" to playerUid,
                    "score" to score.coerceIn(0, 1000),
                    "questionIndex" to questionIndex.coerceAtLeast(0),
                    "finished" to finished,
                    "updatedAt" to ServerValue.TIMESTAMP
                )
            ).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Log.w(TAG, "updateBattleScore failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Observes real-time room state & opponent score updates with sub-second latency.
     */
    fun observeBattleRoom(roomCode: String): Flow<RealtimeBattleRoom?> = callbackFlow {
        val db = databaseInstance
        if (db == null || roomCode.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val safeCode = sanitizeKey(roomCode)
        val ref = db.getReference(NODE_BATTLE_ROOMS).child(safeCode)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    trySend(null)
                    return
                }
                val scoresMap = mutableMapOf<String, RealtimeBattlePlayerScore>()
                snapshot.child("scores").children.forEach { child ->
                    val uid = child.key ?: return@forEach
                    scoresMap[uid] = RealtimeBattlePlayerScore(
                        uid = uid,
                        score = child.child("score").getValue(Int::class.java) ?: 0,
                        questionIndex = child.child("questionIndex").getValue(Int::class.java) ?: 0,
                        finished = child.child("finished").getValue(Boolean::class.java) ?: false
                    )
                }
                val room = RealtimeBattleRoom(
                    roomCode = snapshot.child("roomCode").getValue(String::class.java) ?: safeCode,
                    hostUid = snapshot.child("hostUid").getValue(String::class.java) ?: "",
                    hostName = snapshot.child("hostName").getValue(String::class.java) ?: "",
                    guestUid = snapshot.child("guestUid").getValue(String::class.java) ?: "",
                    guestName = snapshot.child("guestName").getValue(String::class.java) ?: "",
                    classId = snapshot.child("classId").getValue(String::class.java) ?: "",
                    subjectId = snapshot.child("subjectId").getValue(String::class.java) ?: "",
                    status = snapshot.child("status").getValue(String::class.java) ?: "waiting",
                    createdAt = snapshot.child("createdAt").getValue(Long::class.java) ?: 0L,
                    scores = scoresMap
                )
                trySend(room)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.d(TAG, "observeBattleRoom cancelled: ${error.message}")
            }
        }
        ref.addValueEventListener(listener)
        awaitClose {
            runCatching { ref.removeEventListener(listener) }
        }
    }

    /**
     * Publishes live presence inside a Study Squad room with automatic `onDisconnect()` removal.
     */
    fun joinSquadPresence(squadId: String, uid: String, displayName: String, activeSubject: String) {
        if (squadId.isBlank() || uid.isBlank()) return
        val db = databaseInstance ?: return
        try {
            val memberRef = db.getReference(NODE_SQUAD_PRESENCE)
                .child(sanitizeKey(squadId))
                .child(uid)
            memberRef.onDisconnect().removeValue()
            memberRef.setValue(
                mapOf(
                    "uid" to uid,
                    "name" to ExamSaathiConfig.toLeaderboardFirstName(displayName).take(40),
                    "subject" to activeSubject.take(40),
                    "activeSince" to ServerValue.TIMESTAMP
                )
            )
        } catch (e: Throwable) {
            Log.d(TAG, "joinSquadPresence skipped: ${e.message}")
        }
    }

    fun leaveSquadPresence(squadId: String, uid: String) {
        if (squadId.isBlank() || uid.isBlank()) return
        val db = databaseInstance ?: return
        try {
            db.getReference(NODE_SQUAD_PRESENCE)
                .child(sanitizeKey(squadId))
                .child(uid)
                .removeValue()
        } catch (_: Throwable) {}
    }

    fun observeSquadMembers(squadId: String): Flow<List<LiveSquadMember>> = callbackFlow {
        val db = databaseInstance
        if (db == null || squadId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val ref = db.getReference(NODE_SQUAD_PRESENCE).child(sanitizeKey(squadId))
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val members = snapshot.children.mapNotNull { child ->
                    val uid = child.key ?: return@mapNotNull null
                    LiveSquadMember(
                        uid = uid,
                        name = child.child("name").getValue(String::class.java) ?: "Student",
                        subject = child.child("subject").getValue(String::class.java) ?: "",
                        activeSince = child.child("activeSince").getValue(Long::class.java) ?: 0L
                    )
                }
                trySend(members)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.d(TAG, "observeSquadMembers cancelled: ${error.message}")
            }
        }
        ref.addValueEventListener(listener)
        awaitClose {
            runCatching { ref.removeEventListener(listener) }
        }
    }

    private fun sanitizeKey(raw: String): String {
        return raw.trim().replace(Regex("[.#$\\[\\]/\\s]+"), "_").take(64)
    }

    companion object {
        private const val TAG = "RealtimeDatabaseService"
        private const val NODE_PRESENCE = "presence"
        private const val NODE_BATTLE_ROOMS = "battle_rooms"
        private const val NODE_SQUAD_PRESENCE = "squad_presence"
    }
}
