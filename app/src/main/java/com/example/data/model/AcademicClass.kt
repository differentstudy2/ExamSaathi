package com.example.data.model

import com.example.data.local.SubjectEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AcademicClass(
    val id: String,
    val classNumber: Int,
    val nameBengali: String = "",
    val nameEnglish: String = nameBengali,
    val board: String = "WBBSE",
    val targetExam: String = "",
    val descriptionBengali: String = "",
    val descriptionEnglish: String = descriptionBengali
) {
    val name: String get() = if (nameBengali.isNotBlank()) nameBengali else nameEnglish
    val description: String get() = if (descriptionBengali.isNotBlank()) descriptionBengali else descriptionEnglish

    constructor(
        id: String,
        classNumber: Int,
        name: String,
        board: String,
        targetExam: String,
        description: String = ""
    ) : this(
        id = id,
        classNumber = classNumber,
        nameBengali = name,
        nameEnglish = name,
        board = board,
        targetExam = targetExam,
        descriptionBengali = description,
        descriptionEnglish = description
    )
}

data class AcademicStream(
    val id: String,
    val nameBengali: String = "",
    val nameEnglish: String = nameBengali,
    val iconName: String = "School"
) {
    val name: String get() = if (nameBengali.isNotBlank()) nameBengali else nameEnglish

    constructor(
        id: String,
        name: String,
        iconName: String = "School"
    ) : this(
        id = id,
        nameBengali = name,
        nameEnglish = name,
        iconName = iconName
    )
}

object AcademicStreams {
    val ALL = AcademicStream("all", "সকল বিষয় (All Streams)", "All Streams", "Apps")
    val SCIENCE = AcademicStream("science", "বিজ্ঞান শাখা (Science)", "Science Stream", "Science")
    val ARTS = AcademicStream("arts", "কলা বিভাগ (Arts / Humanities)", "Arts Stream", "AutoStories")
    val COMMERCE = AcademicStream("commerce", "বাণিজ্য শাখা (Commerce)", "Commerce Stream", "AccountBalanceWallet")

    val LIST = listOf(ALL, SCIENCE, ARTS, COMMERCE)
    val HS_STREAMS = listOf(SCIENCE, ARTS, COMMERCE, ALL)
}

data class EducationBoard(
    val id: String,
    val shortName: String,
    val fullNameBengali: String,
    val fullNameEnglish: String = fullNameBengali,
    val subtitleBengali: String = "",
    val levelBadge: String = "",
    val classRangeDescription: String = "",
    val iconName: String = "MenuBook"
)

object AcademicClassProvider {
    const val SUPPORTED_BOARD_ID = "WBBSE"
    val SUPPORTED_CLASS_RANGE = 5..10
    val UNDER_13_CLASS_RANGE = 5..7

    val DEFAULT_BOARDS: List<EducationBoard> = listOf(
        EducationBoard(
            id = SUPPORTED_BOARD_ID,
            shortName = "WBBSE",
            fullNameBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ",
            fullNameEnglish = "West Bengal Board of Secondary Education",
            subtitleBengali = "মাধ্যমিক শিক্ষা পর্ষদ",
            levelBadge = "৫ম – ১০ম শ্রেণি",
            classRangeDescription = "পঞ্চম থেকে দশম শ্রেণি",
            iconName = "MenuBook"
        )
    )

    private val _dynamicBoards = MutableStateFlow<List<EducationBoard>>(DEFAULT_BOARDS)
    val ALL_BOARDS_FLOW: StateFlow<List<EducationBoard>> = _dynamicBoards.asStateFlow()
    val ALL_BOARDS: List<EducationBoard> get() = _dynamicBoards.value

    val DEFAULT_CLASSES: List<AcademicClass> = listOf(
        // === WBBSE (পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ: ৫ম - ১০ম শ্রেণি) ===
        AcademicClass(
            id = "class_5_wbbse",
            classNumber = 5,
            nameBengali = "পঞ্চম শ্রেণি",
            nameEnglish = "Class 5",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Class 5 Exam",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ পঞ্চম শ্রেণির সিলেবাস ও পরীক্ষা"
        ),
        AcademicClass(
            id = "class_6_wbbse",
            classNumber = 6,
            nameBengali = "ষষ্ঠ শ্রেণি",
            nameEnglish = "Class 6",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Class 6 Exam",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ ষষ্ঠ শ্রেণির সিলেবাস ও পরীক্ষা"
        ),
        AcademicClass(
            id = "class_7_wbbse",
            classNumber = 7,
            nameBengali = "সপ্তম শ্রেণি",
            nameEnglish = "Class 7",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Class 7 Exam",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ সপ্তম শ্রেণির সিলেবাস ও পরীক্ষা"
        ),
        AcademicClass(
            id = "class_8_wbbse",
            classNumber = 8,
            nameBengali = "অষ্টম শ্রেণি",
            nameEnglish = "Class 8",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Class 8 Exam",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ অষ্টম শ্রেণির সিলেবাস ও পরীক্ষা"
        ),
        AcademicClass(
            id = "class_9_wbbse",
            classNumber = 9,
            nameBengali = "নবম শ্রেণি",
            nameEnglish = "Class 9",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Class 9 Exam",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ নবম শ্রেণির সিলেবাস ও পরীক্ষা"
        ),
        AcademicClass(
            id = "class_10_wbbse",
            classNumber = 10,
            nameBengali = "দশম শ্রেণি",
            nameEnglish = "Class 10",
            board = SUPPORTED_BOARD_ID,
            targetExam = "WBBSE Madhyamik 2026",
            descriptionBengali = "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ দশম শ্রেণির সম্পূর্ণ সিলেবাস ও মাধ্যমিক পরীক্ষার প্রস্তুতি"
        )
    )

    private val _dynamicClasses = MutableStateFlow<List<AcademicClass>>(DEFAULT_CLASSES)
    val ALL_CLASSES_FLOW: StateFlow<List<AcademicClass>> = _dynamicClasses.asStateFlow()
    val ALL_CLASSES: List<AcademicClass> get() = _dynamicClasses.value

    fun isSupportedClass(cls: AcademicClass): Boolean {
        return cls.board.equals(SUPPORTED_BOARD_ID, ignoreCase = true) && cls.classNumber in SUPPORTED_CLASS_RANGE
    }

    fun isAllowedForAgeBand(cls: AcademicClass, isUnder13: Boolean): Boolean {
        if (!isSupportedClass(cls)) return false
        return if (isUnder13) cls.classNumber in UNDER_13_CLASS_RANGE else true
    }

    fun getClassesForAgeBand(
        isUnder13: Boolean,
        source: List<AcademicClass> = ALL_CLASSES
    ): List<AcademicClass> {
        return source.filter { isAllowedForAgeBand(it, isUnder13) }
    }

    fun normalizeToWbbseClassId(classId: String?): String {
        val clean = classId?.trim()?.lowercase().orEmpty()
        if (clean.isBlank()) return "class_10_wbbse"
        val exact = ALL_CLASSES.find { it.id.equals(clean, ignoreCase = true) }
        if (exact != null) return exact.id
        return when {
            clean.contains("class_5") || clean.contains("পঞ্চম") -> "class_5_wbbse"
            clean.contains("class_6") || clean.contains("ষষ্ঠ") -> "class_6_wbbse"
            clean.contains("class_7") || clean.contains("সপ্তম") -> "class_7_wbbse"
            clean.contains("class_8") || clean.contains("অষ্টম") -> "class_8_wbbse"
            clean.contains("class_9") || clean.contains("নবম") -> "class_9_wbbse"
            clean.contains("class_10") || clean.contains("দশম") -> "class_10_wbbse"
            clean.contains("wbbpe") || clean.contains("kg") ||
                clean.contains("class_1_") || clean.contains("class_2_") ||
                clean.contains("class_3_") || clean.contains("class_4_") -> "class_5_wbbse"
            else -> "class_10_wbbse"
        }
    }

    fun normalizeClassIdForAgeBand(classId: String?, isUnder13: Boolean): String {
        val normalized = normalizeToWbbseClassId(classId)
        if (!isUnder13) return normalized
        val cls = ALL_CLASSES.find { it.id.equals(normalized, ignoreCase = true) }
        return if (cls != null && cls.classNumber in UNDER_13_CLASS_RANGE) {
            cls.id
        } else {
            "class_5_wbbse"
        }
    }

    fun updateBoards(boards: List<EducationBoard>) {
        val wbbseOnly = boards.filter { it.id.equals(SUPPORTED_BOARD_ID, ignoreCase = true) }
        _dynamicBoards.value = if (wbbseOnly.isNotEmpty()) {
            (wbbseOnly + DEFAULT_BOARDS).distinctBy { it.id.uppercase() }
        } else {
            DEFAULT_BOARDS
        }
    }

    fun updateClasses(classes: List<AcademicClass>) {
        val wbbseClasses = classes.filter { isSupportedClass(it) }
        _dynamicClasses.value = (wbbseClasses + DEFAULT_CLASSES)
            .distinctBy { it.id.lowercase() }
            .sortedBy { it.classNumber }
    }

    fun addBoard(board: EducationBoard) {
        if (!board.id.equals(SUPPORTED_BOARD_ID, ignoreCase = true)) return
        _dynamicBoards.value = listOf(board)
    }

    fun addClass(academicClass: AcademicClass) {
        if (!isSupportedClass(academicClass)) return
        val current = _dynamicClasses.value.toMutableList()
        val index = current.indexOfFirst { it.id.equals(academicClass.id, ignoreCase = true) }
        if (index >= 0) {
            current[index] = academicClass
        } else {
            current.add(academicClass)
        }
        _dynamicClasses.value = current.sortedBy { it.classNumber }
    }

    fun deleteBoard(boardId: String) {
        if (boardId.equals(SUPPORTED_BOARD_ID, ignoreCase = true)) return
    }

    fun deleteClass(classId: String) {
        val current = _dynamicClasses.value.filterNot { it.id.equals(classId, ignoreCase = true) }
        if (current.isNotEmpty()) {
            _dynamicClasses.value = current
        }
    }

    fun getBoardById(boardId: String): EducationBoard? {
        return ALL_BOARDS.find { it.id.equals(boardId, ignoreCase = true) } ?: ALL_BOARDS.firstOrNull()
    }

    fun getClassById(classId: String): AcademicClass? {
        val normalized = normalizeToWbbseClassId(classId)
        return ALL_CLASSES.find { it.id.equals(normalized, ignoreCase = true) }
            ?: ALL_CLASSES.lastOrNull()
    }

    fun getClassName(classId: String, isBengali: Boolean): String {
        val found = getClassById(classId)
        return if (found != null) {
            if (isBengali) found.nameBengali else found.nameEnglish
        } else {
            if (isBengali) "দশম শ্রেণি" else "Class 10"
        }
    }

    fun getBengaliClassShortBadge(classNumber: Int): String {
        return when (classNumber) {
            5 -> "৫ম শ্রেণি"
            6 -> "৬ষ্ঠ শ্রেণি"
            7 -> "৭ম শ্রেণি"
            8 -> "৮ম শ্রেণি"
            9 -> "৯ম শ্রেণি"
            10 -> "১০ম শ্রেণি"
            else -> "১০ম শ্রেণি"
        }
    }
}

