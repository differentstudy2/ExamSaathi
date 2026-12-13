package com.example.data.model

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class PlaylistItem(
    val id: String? = "",
    val partNumber: Int = 1,
    val title: String? = "",
    val titleBengali: String? = null,
    val duration: String? = "",
    val youtubeVideoId: String? = "",
    val videoUrl: String? = "",
    val instructorName: String? = "বিষয়ভিত্তিক শিক্ষক",
    val description: String? = ""
) {
    fun getEffectiveVideoSource(): String {
        val direct = videoUrl?.trim()
        if (!direct.isNullOrBlank()) return direct
        val yt = youtubeVideoId?.trim()
        if (!yt.isNullOrBlank()) return yt
        return ""
    }

    fun isDirectMp4(): Boolean {
        return VideoLesson.isDirectMediaUrl(getEffectiveVideoSource())
    }

    fun getEffectiveVideoId(): String = VideoLesson.extractYoutubeId(getEffectiveVideoSource())

    val safeId: String get() = id ?: ""
    val safeTitle: String get() = titleBengali?.takeIf { it.isNotBlank() } ?: title?.takeIf { it.isNotBlank() } ?: "পর্ব $partNumber"
    val safeDuration: String get() = duration?.takeIf { it.isNotBlank() } ?: ""
    val safeInstructorName: String get() = instructorName?.takeIf { it.isNotBlank() } ?: "বিষয় বিশেষজ্ঞ শিক্ষক"
    val safeDescription: String get() = description ?: ""
}

data class VideoLesson(
    val id: String? = "",
    val topicId: String? = "",
    val chapterId: String? = "",
    val subjectId: String? = "",
    val title: String? = "",
    val titleBengali: String? = null,
    val instructorName: String? = "ExamSaathi Academy",
    val channelOrSource: String? = "ExamSaathi Academy",
    val duration: String? = "",
    val youtubeVideoId: String? = "",
    val videoUrl: String? = "",
    val summary: String? = "",
    val playlist: List<PlaylistItem>? = emptyList(),
    val keyTakeaways: List<String>? = emptyList()
) {
    fun getEffectiveVideoSource(): String {
        val direct = videoUrl?.trim()
        if (!direct.isNullOrBlank()) return direct
        val yt = youtubeVideoId?.trim()
        if (!yt.isNullOrBlank()) return yt
        return safePlaylist.firstOrNull { it.getEffectiveVideoSource().isNotBlank() }
            ?.getEffectiveVideoSource()
            .orEmpty()
    }

    fun isDirectMp4(): Boolean {
        return isDirectMediaUrl(getEffectiveVideoSource())
    }

    fun getEffectiveVideoId(): String {
        return extractYoutubeId(getEffectiveVideoSource())
    }

    val safeId: String get() = id?.takeIf { it.isNotBlank() } ?: "video_${safeTopicId}"
    val safeTopicId: String get() = topicId ?: ""
    val safeChapterId: String get() = chapterId ?: ""
    val safeSubjectId: String get() = subjectId ?: ""
    val safeTitle: String get() = titleBengali?.takeIf { it.isNotBlank() } ?: title?.takeIf { it.isNotBlank() } ?: "ভিডিও ক্লাস"
    val safeInstructorName: String get() = instructorName?.takeIf { it.isNotBlank() } ?: "ExamSaathi Academy"
    val safeChannelOrSource: String get() = channelOrSource?.takeIf { it.isNotBlank() } ?: "ExamSaathi Academy"
    val safeDuration: String get() = duration?.takeIf { it.isNotBlank() } ?: ""
    val safeSummary: String get() = summary?.takeIf { it.isNotBlank() } ?: ""
    val safePlaylist: List<PlaylistItem> get() = playlist?.filterNotNull()?.filter { it.getEffectiveVideoSource().isNotBlank() } ?: emptyList()
    val safeKeyTakeaways: List<String> get() = keyTakeaways?.filterNotNull() ?: emptyList()

    companion object {
        fun isDirectMediaUrl(url: String?): Boolean {
            if (url == null) return false
            val lower = url.lowercase().trim()
            if (lower.isBlank()) return false
            return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mkv") ||
                lower.endsWith(".m4v") || lower.endsWith(".mov") || lower.endsWith(".mp3") ||
                lower.endsWith(".m3u8") || lower.contains("/video/") || lower.contains(".mp4?") ||
                lower.contains("storage.googleapis.com") || lower.contains("cloudinary.com") ||
                lower.contains("supabase.co/storage") || lower.contains("firebasestorage.googleapis.com") ||
                (lower.startsWith("http") && !lower.contains("youtube.com") && !lower.contains("youtu.be"))
        }

        fun extractYoutubeId(urlOrId: String?): String {
            if (urlOrId == null) return ""
            val trimmed = urlOrId.trim()
            if (trimmed.isBlank()) return ""
            if (!trimmed.contains("/") && !trimmed.contains("?") && !trimmed.contains("=")) {
                return trimmed
            }
            val patterns = listOf(
                "(?:v=|/v/|youtu\\.be/|/embed/|/shorts/|/e/|watch\\?v=)([^#&?\\s]+)".toRegex(),
                "(?<=watch\\?v=)[^#&?\\s]+".toRegex(),
                "(?<=youtu\\.be/)[^#&?\\s]+".toRegex(),
                "(?<=embed/)[^#&?\\s]+".toRegex(),
                "(?<=shorts/)[^#&?\\s]+".toRegex()
            )
            for (pattern in patterns) {
                val match = pattern.find(trimmed)
                if (match != null) {
                    val groupVal = if (match.groupValues.size > 1) match.groupValues[1] else match.value
                    if (groupVal.isNotBlank()) return groupVal.trim()
                }
            }
            return trimmed
        }
    }
}

object VideoLessonProvider {
    private val gson = Gson()
    private val customTopicVideos = mutableMapOf<String, String>()
    private val registeredJsonLessons = mutableMapOf<String, VideoLesson>()

    fun registerLessons(lessons: List<VideoLesson>) {
        lessons.forEach { lesson ->
            val tId = lesson.safeTopicId
            if (tId.isNotBlank() && lesson.getEffectiveVideoSource().isNotBlank()) {
                registeredJsonLessons[tId] = lesson
            }
        }
    }

    fun getLessonsForSubject(subjectId: String): List<VideoLesson> {
        return registeredJsonLessons.values.filter { it.subjectId == subjectId }
    }

    fun setCustomVideoUrl(topicId: String, urlOrId: String) {
        if (urlOrId.isNotBlank()) {
            customTopicVideos[topicId] = urlOrId.trim()
        }
    }

    fun getVideoForTopic(topic: TopicItem): VideoLesson {
        return getVideoForTopic(
            topicId = topic.id,
            topicTitle = topic.titleBengali.ifBlank { topic.titleEnglish },
            subjectId = topic.subjectId,
            topicVideoUrl = topic.videoUrl,
            topicPlaylistJson = topic.playlistJson
        )
    }

    /**
     * Resolves ONLY the videos genuinely attached to the selected topic:
     * primary `videoUrl` followed by real backup/playlist entries from `playlistJson`
     * (plus any registered topic video from `videos.json`).
     * Never injects hardcoded fallback videos or synthetic placeholder playlists.
     */
    fun getVideoForTopic(
        topicId: String,
        topicTitle: String = "",
        subjectId: String = "",
        topicVideoUrl: String? = null,
        topicPlaylistJson: String? = null
    ): VideoLesson {
        val title = topicTitle.ifBlank { "ভিডিও ক্লাস" }
        val customId = customTopicVideos[topicId]?.trim().orEmpty()
        val jsonLesson = registeredJsonLessons[topicId]

        val resolvedItems = mutableListOf<PlaylistItem>()
        val seenSources = mutableSetOf<String>()

        fun normalizeDedupKey(rawSource: String): String {
            val trimmed = rawSource.trim()
            if (trimmed.isBlank()) return ""
            return if (VideoLesson.isDirectMediaUrl(trimmed)) {
                trimmed.lowercase()
            } else {
                VideoLesson.extractYoutubeId(trimmed).lowercase()
            }
        }

        fun addIfNew(item: PlaylistItem) {
            val source = item.getEffectiveVideoSource()
            val key = normalizeDedupKey(source)
            if (key.isNotBlank() && seenSources.add(key)) {
                resolvedItems.add(item.copy(partNumber = resolvedItems.size + 1))
            }
        }

        // 1. Runtime custom video override (if any)
        if (customId.isNotBlank()) {
            addIfNew(
                PlaylistItem(
                    id = "${topicId}_custom",
                    partNumber = 1,
                    title = title,
                    titleBengali = title,
                    youtubeVideoId = if (VideoLesson.isDirectMediaUrl(customId)) "" else customId,
                    videoUrl = if (VideoLesson.isDirectMediaUrl(customId)) customId else ""
                )
            )
        }

        // 2. Primary topic.videoUrl from topics.json
        val primaryUrl = topicVideoUrl?.trim().orEmpty()
        if (primaryUrl.isNotBlank()) {
            val isDirect = VideoLesson.isDirectMediaUrl(primaryUrl)
            addIfNew(
                PlaylistItem(
                    id = "${topicId}_primary",
                    partNumber = 1,
                    title = title,
                    titleBengali = title,
                    youtubeVideoId = if (isDirect) "" else primaryUrl,
                    videoUrl = if (isDirect) primaryUrl else ""
                )
            )
        }

        // 3. Real playlist/backup videos parsed from topic.playlistJson
        if (!topicPlaylistJson.isNullOrBlank()) {
            try {
                val listType = object : TypeToken<List<PlaylistItem>>() {}.type
                val parsed: List<PlaylistItem>? = gson.fromJson(topicPlaylistJson, listType)
                parsed?.filterNotNull()?.forEachIndexed { idx, item ->
                    if (item.getEffectiveVideoSource().isNotBlank()) {
                        addIfNew(
                            item.copy(
                                id = item.id?.takeIf { it.isNotBlank() } ?: "${topicId}_pl_${idx + 1}",
                                title = item.title?.takeIf { it.isNotBlank() } ?: "$title — ভিডিও ${idx + 1}",
                                titleBengali = item.titleBengali?.takeIf { it.isNotBlank() }
                                    ?: item.title?.takeIf { it.isNotBlank() }
                                    ?: "$title — পর্ব ${idx + 1}"
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Ignore malformed JSON instead of injecting fake videos
            }
        }

        // 4. Dedicated videos.json entries registered for this topicId
        if (jsonLesson != null) {
            if (jsonLesson.safePlaylist.isNotEmpty()) {
                jsonLesson.safePlaylist.forEach { addIfNew(it) }
            } else {
                val src = jsonLesson.getEffectiveVideoSource()
                if (src.isNotBlank()) {
                    val isDirect = VideoLesson.isDirectMediaUrl(src)
                    addIfNew(
                        PlaylistItem(
                            id = jsonLesson.safeId,
                            partNumber = 1,
                            title = jsonLesson.safeTitle,
                            titleBengali = jsonLesson.safeTitle,
                            duration = jsonLesson.safeDuration,
                            youtubeVideoId = if (isDirect) "" else src,
                            videoUrl = if (isDirect) src else "",
                            instructorName = jsonLesson.safeInstructorName,
                            description = jsonLesson.safeSummary
                        )
                    )
                }
            }
        }

        val firstSource = resolvedItems.firstOrNull()?.getEffectiveVideoSource().orEmpty()
        val firstIsDirect = VideoLesson.isDirectMediaUrl(firstSource)

        return VideoLesson(
            id = "video_$topicId",
            topicId = topicId,
            subjectId = subjectId,
            title = title,
            titleBengali = title,
            instructorName = jsonLesson?.safeInstructorName ?: "ExamSaathi Academy",
            channelOrSource = jsonLesson?.safeChannelOrSource ?: "ExamSaathi Academy",
            duration = resolvedItems.firstOrNull()?.safeDuration.orEmpty(),
            youtubeVideoId = if (firstIsDirect) "" else firstSource,
            videoUrl = if (firstIsDirect) firstSource else "",
            summary = jsonLesson?.safeSummary.orEmpty(),
            playlist = resolvedItems,
            keyTakeaways = jsonLesson?.safeKeyTakeaways ?: emptyList()
        )
    }
}
