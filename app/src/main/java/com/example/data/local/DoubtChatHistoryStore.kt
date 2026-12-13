package com.example.data.local

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val subject: String,
    val finalAnswer: String = "",
    val keyConcept: String = "",
    val modeName: String = "STEP_BY_STEP",
    val timestamp: String = "",
    val isBookmarked: Boolean = false
)

data class SavedDoubtSession(
    val sessionId: String,
    val title: String,
    val subject: String,
    val updatedAtMillis: Long,
    val turns: List<SavedChatTurn>
)

data class BookmarkedDoubtRecord(
    val id: String,
    val questionText: String,
    val answerText: String,
    val finalAnswer: String,
    val subject: String,
    val savedAtMillis: Long
)

class DoubtChatHistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSessions(): List<SavedDoubtSession> {
        val raw = prefs.getString(KEY_SESSIONS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val turnsArr = obj.optJSONArray("turns")
                    val turns = buildList {
                        if (turnsArr != null) {
                            for (j in 0 until turnsArr.length()) {
                                val t = turnsArr.optJSONObject(j) ?: continue
                                add(
                                    SavedChatTurn(
                                        id = t.optString("id"),
                                        isUser = t.optBoolean("isUser", false),
                                        text = t.optString("text"),
                                        subject = t.optString("subject"),
                                        finalAnswer = t.optString("finalAnswer"),
                                        keyConcept = t.optString("keyConcept"),
                                        modeName = t.optString("modeName", "STEP_BY_STEP"),
                                        timestamp = t.optString("timestamp"),
                                        isBookmarked = t.optBoolean("isBookmarked", false)
                                    )
                                )
                            }
                        }
                    }
                    if (turns.isNotEmpty()) {
                        add(
                            SavedDoubtSession(
                                sessionId = obj.optString("sessionId"),
                                title = obj.optString("title"),
                                subject = obj.optString("subject"),
                                updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                                turns = turns
                            )
                        )
                    }
                }
            }.sortedByDescending { it.updatedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSession(session: SavedDoubtSession): List<SavedDoubtSession> {
        val existing = loadSessions().filterNot { it.sessionId == session.sessionId }.toMutableList()
        existing.add(0, session)
        val trimmed = existing.take(MAX_SESSIONS)
        persistSessions(trimmed)
        return trimmed
    }

    fun deleteSession(sessionId: String): List<SavedDoubtSession> {
        val updated = loadSessions().filterNot { it.sessionId == sessionId }
        persistSessions(updated)
        return updated
    }

    fun loadBookmarks(): List<BookmarkedDoubtRecord> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        BookmarkedDoubtRecord(
                            id = obj.optString("id"),
                            questionText = obj.optString("questionText"),
                            answerText = obj.optString("answerText"),
                            finalAnswer = obj.optString("finalAnswer"),
                            subject = obj.optString("subject"),
                            savedAtMillis = obj.optLong("savedAtMillis", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.savedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun toggleBookmark(record: BookmarkedDoubtRecord): Pair<Boolean, List<BookmarkedDoubtRecord>> {
        val current = loadBookmarks().toMutableList()
        val existsIndex = current.indexOfFirst { it.id == record.id }
        val isNowBookmarked = if (existsIndex >= 0) {
            current.removeAt(existsIndex)
            false
        } else {
            current.add(0, record)
            true
        }
        val trimmed = current.take(MAX_BOOKMARKS)
        persistBookmarks(trimmed)
        return isNowBookmarked to trimmed
    }

    fun removeBookmark(id: String): List<BookmarkedDoubtRecord> {
        val updated = loadBookmarks().filterNot { it.id == id }
        persistBookmarks(updated)
        return updated
    }

    private fun persistSessions(sessions: List<SavedDoubtSession>) {
        val arr = JSONArray()
        sessions.forEach { s ->
            val turnsArr = JSONArray()
            s.turns.forEach { t ->
                turnsArr.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("isUser", t.isUser)
                        put("text", t.text)
                        put("subject", t.subject)
                        put("finalAnswer", t.finalAnswer)
                        put("keyConcept", t.keyConcept)
                        put("modeName", t.modeName)
                        put("timestamp", t.timestamp)
                        put("isBookmarked", t.isBookmarked)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("sessionId", s.sessionId)
                    put("title", s.title)
                    put("subject", s.subject)
                    put("updatedAtMillis", s.updatedAtMillis)
                    put("turns", turnsArr)
                }
            )
        }
        prefs.edit().putString(KEY_SESSIONS, arr.toString()).apply()
    }

    private fun persistBookmarks(bookmarks: List<BookmarkedDoubtRecord>) {
        val arr = JSONArray()
        bookmarks.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("questionText", b.questionText)
                    put("answerText", b.answerText)
                    put("finalAnswer", b.finalAnswer)
                    put("subject", b.subject)
                    put("savedAtMillis", b.savedAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "examsaathi_doubt_history_store"
        private const val KEY_SESSIONS = "saved_doubt_sessions_v1"
        private const val KEY_BOOKMARKS = "bookmarked_doubts_v1"
        private const val MAX_SESSIONS = 25
        private const val MAX_BOOKMARKS = 60
    }
}
