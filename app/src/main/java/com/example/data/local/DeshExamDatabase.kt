package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import com.example.data.repository.DeshExamRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        SubjectEntity::class,
        ChapterEntity::class,
        TopicEntity::class,
        QuestionEntity::class,
        QuestionAttemptEntity::class,
        UserProgressEntity::class,
        DailyQuestEntity::class,
        BookmarkEntity::class,
        RecentlyViewedEntity::class,
        VideoProgressEntity::class,
        BoardEntity::class,
        AcademicClassEntity::class
    ],
    version = 48,
    exportSchema = false
)
abstract class DeshExamDatabase : RoomDatabase() {

    abstract fun deshExamDao(): DeshExamDao

    companion object {
        private const val TAG = "DeshExamDatabase"
        const val SEED_TARGET_VERSION = 50

        @Volatile
        private var INSTANCE: DeshExamDatabase? = null

        private val seedMutex = Mutex()

        fun getDatabase(context: Context, scope: CoroutineScope): DeshExamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeshExamDatabase::class.java,
                    "deshexam_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance ->
                        INSTANCE = instance
                        scope.launch(Dispatchers.IO) {
                            syncAssetsIfNeeded(
                                context = context.applicationContext,
                                database = instance,
                                forceRefresh = false
                            )
                        }
                    }
            }
        }

        /**
         * Single serialized, atomic entry point for seeding or refreshing local assets.
         * Prevents concurrent DELETEs while Room cursors are reading (which caused
         * `SQLiteConnection: startPos N > actual rows 0`).
         */
        suspend fun syncAssetsIfNeeded(
            context: Context,
            database: DeshExamDatabase? = INSTANCE,
            forceRefresh: Boolean = false
        ) {
            val db = database ?: return
            seedMutex.withLock {
                try {
                    val dao = db.deshExamDao()
                    val prefs = context.applicationContext.getSharedPreferences(
                        "desh_exam_prefs",
                        Context.MODE_PRIVATE
                    )
                    val seededVersion = prefs.getInt("db_seeded_version", 0)
                    val lastApkTime = prefs.getLong("last_apk_build_timestamp", 0L)
                    val currentApkTime = try {
                        val apkFile = java.io.File(context.applicationContext.packageCodePath)
                        if (apkFile.exists()) apkFile.lastModified() else 0L
                    } catch (_: Exception) {
                        0L
                    }
                    val isNewBuild = currentApkTime > 0L && currentApkTime != lastApkTime
                    val subjectsEmpty = dao.getAllSubjectsOnce().isEmpty()
                    val qCount = dao.getQuestionsCount()

                    val shouldSeed = forceRefresh ||
                        seededVersion < SEED_TARGET_VERSION ||
                        isNewBuild ||
                        subjectsEmpty ||
                        qCount < 500

                    if (!shouldSeed) return

                    Log.d(
                        TAG,
                        "Syncing database assets atomically (seeded=$seededVersion, target=$SEED_TARGET_VERSION, qCount=$qCount, isNewBuild=$isNewBuild, force=$forceRefresh)"
                    )

                    populateDataFromAssets(
                        context = context.applicationContext,
                        database = db,
                        forceRefresh = true
                    )

                    prefs.edit()
                        .putInt("db_seeded_version", SEED_TARGET_VERSION)
                        .putLong("last_apk_build_timestamp", currentApkTime)
                        .putInt("pref_asset_sync_version", SEED_TARGET_VERSION)
                        .apply()

                    Log.d(TAG, "Database seeded successfully. Total questions: ${dao.getQuestionsCount()}")
                } catch (e: Exception) {
                    Log.e(TAG, "Error during atomic database populate check: ${e.message}", e)
                }
            }
        }

        /**
         * Parses all asset files into memory first, then commits DELETE + bulk INSERT
         * inside a single Room WAL transaction so active cursors never observe an empty table.
         */
        suspend fun populateDataFromAssets(
            context: Context,
            database: DeshExamDatabase,
            forceRefresh: Boolean = false
        ) {
            val dao = database.deshExamDao()
            val gson = com.google.gson.Gson()
            val assetManager = context.assets

            // 0. Seed Education Boards & Academic Classes locally if empty
            try {
                val existingBoards = dao.getAllBoardsOnce()
                if (existingBoards.isEmpty()) {
                    val boardEntities = com.example.data.model.AcademicClassProvider.DEFAULT_BOARDS.mapIndexed { index, b ->
                        BoardEntity(
                            id = b.id,
                            shortName = b.shortName,
                            fullNameBengali = b.fullNameBengali,
                            fullNameEnglish = b.fullNameEnglish,
                            subtitleBengali = b.subtitleBengali,
                            levelBadge = b.levelBadge,
                            classRangeDescription = b.classRangeDescription,
                            iconName = b.iconName,
                            orderIndex = index
                        )
                    }
                    dao.insertAllBoards(boardEntities)
                } else {
                    com.example.data.model.AcademicClassProvider.updateBoards(existingBoards.map { b ->
                        com.example.data.model.EducationBoard(
                            id = b.id,
                            shortName = b.shortName,
                            fullNameBengali = b.fullNameBengali,
                            fullNameEnglish = b.fullNameEnglish,
                            subtitleBengali = b.subtitleBengali,
                            levelBadge = b.levelBadge,
                            classRangeDescription = b.classRangeDescription,
                            iconName = b.iconName
                        )
                    })
                }

                val existingClasses = dao.getAllClassesOnce()
                if (existingClasses.isEmpty()) {
                    val classEntities = com.example.data.model.AcademicClassProvider.DEFAULT_CLASSES.mapIndexed { index, c ->
                        AcademicClassEntity(
                            id = c.id,
                            classNumber = c.classNumber,
                            nameBengali = c.nameBengali,
                            nameEnglish = c.nameEnglish,
                            board = c.board,
                            targetExam = c.targetExam,
                            descriptionBengali = c.descriptionBengali,
                            orderIndex = index
                        )
                    }
                    dao.insertAllClasses(classEntities)
                } else {
                    com.example.data.model.AcademicClassProvider.updateClasses(existingClasses.map { c ->
                        com.example.data.model.AcademicClass(
                            id = c.id,
                            classNumber = c.classNumber,
                            nameBengali = c.nameBengali,
                            nameEnglish = c.nameEnglish,
                            board = c.board,
                            targetExam = c.targetExam,
                            descriptionBengali = c.descriptionBengali
                        )
                    })
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed seeding boards/classes: ${e.message}")
            }

            // Stage all parsed records in memory before modifying SQLite
            val stagedSubjects = mutableListOf<SubjectEntity>()
            val stagedChapters = mutableListOf<ChapterEntity>()
            val stagedTopics = mutableListOf<TopicEntity>()
            val stagedQuestions = mutableListOf<QuestionEntity>()

            val chapterListType = object : com.google.gson.reflect.TypeToken<List<ChapterEntity>>() {}.type
            val topicListType = object : com.google.gson.reflect.TypeToken<List<TopicEntity>>() {}.type
            val solListType = object : com.google.gson.reflect.TypeToken<List<DeshExamRepository.TopicSolutionsWrapper>>() {}.type
            val videoListType = object : com.google.gson.reflect.TypeToken<List<com.example.data.model.VideoLesson>>() {}.type
            val questionListType = object : com.google.gson.reflect.TypeToken<List<QuestionEntity>>() {}.type

            fun loadFromFolder(path: String) {
                val files = try {
                    assetManager.list(path)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to list files at $path: ${e.message}")
                    null
                } ?: return

                if (files.contains("subject.json")) {
                    val inferredClassId = when {
                        path.contains("class_11") -> "class_11_wbchse"
                        path.contains("class_12") -> "class_12_wbchse"
                        path.contains("class_10") && path.contains("cbse") -> "class_10_cbse"
                        path.contains("cbse_10") -> "class_10_cbse"
                        path.contains("class_10") -> "class_10_wbbse"
                        path.contains("class_5") -> "class_5_wbbse"
                        path.contains("class_6") -> "class_6_wbbse"
                        path.contains("class_7") -> "class_7_wbbse"
                        path.contains("class_8") -> "class_8_wbbse"
                        path.contains("class_9") -> "class_9_wbbse"
                        path.contains("class_kg") -> "class_kg_wbbpe"
                        path.contains("class_1") -> "class_1_wbbpe"
                        path.contains("class_2") -> "class_2_wbbpe"
                        path.contains("class_3") -> "class_3_wbbpe"
                        path.contains("class_4") -> "class_4_wbbpe"
                        else -> "class_10_wbbse"
                    }

                    // 1. Load Subject
                    try {
                        assetManager.open("$path/subject.json").use { subjectStream ->
                            val subject = gson.fromJson(java.io.InputStreamReader(subjectStream), SubjectEntity::class.java)
                            if (subject != null) {
                                stagedSubjects.add(
                                    subject.copy(
                                        id = subject.id ?: "",
                                        code = subject.code ?: subject.id ?: "",
                                        name = subject.name ?: "",
                                        classId = subject.classId ?: inferredClassId,
                                        stream = subject.stream ?: "common",
                                        textbookName = subject.textbookName ?: ""
                                    )
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed loading subject from $path/subject.json: ${e.message}")
                    }

                    // 2. Load Chapters
                    try {
                        if (files.contains("chapters.json")) {
                            assetManager.open("$path/chapters.json").use { chaptersStream ->
                                val chapters: List<ChapterEntity>? = gson.fromJson(java.io.InputStreamReader(chaptersStream), chapterListType)
                                if (!chapters.isNullOrEmpty()) {
                                    chapters.mapTo(stagedChapters) { ch ->
                                        ch.copy(
                                            id = ch.id ?: "",
                                            subjectId = ch.subjectId ?: "",
                                            title = ch.title ?: "",
                                            description = ch.description ?: "",
                                            classId = ch.classId ?: inferredClassId,
                                            contentData = ch.contentData,
                                            solutionData = ch.solutionData
                                        )
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed loading chapters from $path/chapters.json: ${e.message}")
                    }

                    // 3. Load Topics & Solutions
                    try {
                        if (files.contains("topics.json")) {
                            assetManager.open("$path/topics.json").use { topicsStream ->
                                val rawTopics: List<TopicEntity>? = gson.fromJson(java.io.InputStreamReader(topicsStream), topicListType)
                                if (!rawTopics.isNullOrEmpty()) {
                                    var topics = rawTopics.map { top ->
                                        top.copy(
                                            id = top.id ?: "",
                                            chapterId = top.chapterId ?: "",
                                            subjectId = top.subjectId ?: "",
                                            title = top.title ?: "",
                                            summary = top.summary ?: "",
                                            keyPointsJson = top.keyPointsJson ?: "",
                                            classId = top.classId ?: inferredClassId,
                                            contentData = top.contentData,
                                            solutionData = top.solutionData,
                                            videoUrl = top.videoUrl,
                                            playlistJson = top.playlistJson,
                                            summative = top.summative,
                                            author = top.author ?: ""
                                        )
                                    }

                                    if (files.contains("solutions.json")) {
                                        try {
                                            assetManager.open("$path/solutions.json").use { solStream ->
                                                val wrappers: List<DeshExamRepository.TopicSolutionsWrapper>? =
                                                    gson.fromJson(java.io.InputStreamReader(solStream), solListType)
                                                if (!wrappers.isNullOrEmpty()) {
                                                    val solMap = wrappers.associateBy { it.topicId }
                                                    topics = topics.map { topic ->
                                                        val wrapper = solMap[topic.id]
                                                        if (wrapper != null && (topic.solutionData.isNullOrBlank() || topic.solutionData.contains("এর প্রশ্নোত্তরগুলো এখানে থাকবে"))) {
                                                            val sb = java.lang.StringBuilder()
                                                            sb.append("## 📝 পাঠ্যবইয়ের হাতে-কলমে সমাধান ও প্রশ্নোত্তর\n\n")
                                                            wrapper.solutions.forEach { item ->
                                                                sb.append("**${item.question}** `[${item.type} • মান: ${item.marks}]`\n\n")
                                                                if (!item.options.isNullOrEmpty()) {
                                                                    item.options.forEachIndexed { optIdx, opt ->
                                                                        val optNum = optIdx + 1
                                                                        val isCorrect = item.correctOption == optNum
                                                                        val marker = if (isCorrect) " ✅ [সঠিক উত্তর]" else ""
                                                                        sb.append("* $optNum. $opt$marker\n")
                                                                    }
                                                                    sb.append("\n")
                                                                }
                                                                if (!item.matchingPairs.isNullOrEmpty()) {
                                                                    item.matchingPairs.forEach { pair ->
                                                                        sb.append("- ${pair.columnA}  ──>  ${pair.columnB}\n")
                                                                    }
                                                                    sb.append("\n")
                                                                }
                                                                sb.append("**উত্তর:** ${item.answer}\n\n---\n\n")
                                                            }
                                                            topic.copy(solutionData = sb.toString().trim())
                                                        } else {
                                                            topic
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (e: Exception) {
                                            Log.w(TAG, "Failed merging solutions.json for $path: ${e.message}")
                                        }
                                    }

                                    if (files.contains("videos.json")) {
                                        try {
                                            assetManager.open("$path/videos.json").use { vidStream ->
                                                val rawVideoLessons: List<com.example.data.model.VideoLesson>? =
                                                    gson.fromJson(java.io.InputStreamReader(vidStream), videoListType)
                                                if (!rawVideoLessons.isNullOrEmpty()) {
                                                    val videoLessons = rawVideoLessons.filterNotNull()
                                                    com.example.data.model.VideoLessonProvider.registerLessons(videoLessons)
                                                    val videoMap = videoLessons.associateBy { it.safeTopicId }
                                                    topics = topics.map { topic ->
                                                        val vid = videoMap[topic.id]
                                                        if (vid != null) {
                                                            topic.copy(
                                                                videoUrl = vid.getEffectiveVideoSource(),
                                                                playlistJson = if (vid.safePlaylist.isNotEmpty()) gson.toJson(vid.safePlaylist) else topic.playlistJson
                                                            )
                                                        } else {
                                                            topic
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (e: Exception) {
                                            Log.w(TAG, "Failed merging videos.json for $path: ${e.message}")
                                        }
                                    }

                                    stagedTopics.addAll(topics)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed loading topics from $path/topics.json: ${e.message}", e)
                    }

                    // 4. Load Questions
                    try {
                        val questionsFiles = try { assetManager.list("$path/questions") } catch (_: Exception) { null }
                        if (!questionsFiles.isNullOrEmpty()) {
                            for (qFile in questionsFiles) {
                                if (qFile.endsWith(".json")) {
                                    try {
                                        assetManager.open("$path/questions/$qFile").use { questionsStream ->
                                            val rawQuestions: List<QuestionEntity>? =
                                                gson.fromJson(java.io.InputStreamReader(questionsStream), questionListType)
                                            if (!rawQuestions.isNullOrEmpty()) {
                                                rawQuestions.mapTo(stagedQuestions) { q ->
                                                    q.copy(
                                                        id = q.id ?: "",
                                                        topicId = q.topicId ?: "",
                                                        chapterId = q.chapterId ?: "",
                                                        subjectId = q.subjectId ?: "",
                                                        type = q.type ?: "MCQ",
                                                        difficulty = q.difficulty ?: "MEDIUM",
                                                        question = q.question ?: "",
                                                        optionsJson = q.optionsJson ?: "",
                                                        correctAnswerText = q.correctAnswerText ?: "",
                                                        explanation = q.explanation ?: "",
                                                        marks = if (q.marks > 0) q.marks else 1,
                                                        tagsJson = q.tagsJson ?: "",
                                                        pyqYear = q.pyqYear ?: "",
                                                        classId = if (!q.classId.isNullOrBlank()) q.classId else inferredClassId,
                                                        podcastUrl = q.podcastUrl ?: "",
                                                        podcastTitle = q.podcastTitle ?: ""
                                                    )
                                                }
                                            }
                                        }
                                    } catch (qErr: Exception) {
                                        Log.e(TAG, "Error loading $path/questions/$qFile: ${qErr.message}", qErr)
                                    }
                                }
                            }
                        } else if (files.contains("questions.json")) {
                            try {
                                assetManager.open("$path/questions.json").use { questionsStream ->
                                    val rawQuestions: List<QuestionEntity>? =
                                        gson.fromJson(java.io.InputStreamReader(questionsStream), questionListType)
                                    if (!rawQuestions.isNullOrEmpty()) {
                                        rawQuestions.mapTo(stagedQuestions) { q ->
                                            q.copy(
                                                id = q.id ?: "",
                                                topicId = q.topicId ?: "",
                                                chapterId = q.chapterId ?: "",
                                                subjectId = q.subjectId ?: "",
                                                type = q.type ?: "MCQ",
                                                difficulty = q.difficulty ?: "MEDIUM",
                                                question = q.question ?: "",
                                                optionsJson = q.optionsJson ?: "",
                                                correctAnswerText = q.correctAnswerText ?: "",
                                                explanation = q.explanation ?: "",
                                                marks = if (q.marks > 0) q.marks else 1,
                                                tagsJson = q.tagsJson ?: "",
                                                pyqYear = q.pyqYear ?: "",
                                                classId = if (!q.classId.isNullOrBlank()) q.classId else inferredClassId,
                                                podcastUrl = q.podcastUrl ?: "",
                                                podcastTitle = q.podcastTitle ?: ""
                                            )
                                        }
                                    }
                                }
                            } catch (qErr: Exception) {
                                Log.e(TAG, "Error loading $path/questions.json: ${qErr.message}", qErr)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed loading questions from $path: ${e.message}", e)
                    }
                } else {
                    for (file in files) {
                        if (!file.contains(".")) {
                            loadFromFolder("$path/$file")
                        }
                    }
                }
            }

            try {
                loadFromFolder("data")
            } catch (e: Exception) {
                Log.e(TAG, "Error traversing assets/data: ${e.message}", e)
            }

            // Atomically replace academic content tables in ONE SQLite transaction
            if (stagedSubjects.isNotEmpty() || stagedQuestions.isNotEmpty()) {
                database.withTransaction {
                    if (forceRefresh) {
                        dao.deleteAllSubjects()
                        dao.deleteAllChapters()
                        dao.deleteAllTopics()
                        dao.deleteAllQuestions()
                    }
                    stagedSubjects.chunked(200).forEach { dao.insertSubjects(it) }
                    stagedChapters.chunked(200).forEach { dao.insertChapters(it) }
                    stagedTopics.chunked(200).forEach { dao.insertTopics(it) }
                    stagedQuestions.chunked(500).forEach { dao.insertQuestions(it) }
                }
            }

            // Initial quests and user progress if missing
            try {
                dao.insertQuests(SeedData.getInitialQuests())
                val currentProgress = dao.getUserProgressOnce()
                if (currentProgress == null) {
                    dao.insertOrUpdateProgress(UserProgressEntity())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error seeding quests or progress: ${e.message}")
            }
        }
    }
}
