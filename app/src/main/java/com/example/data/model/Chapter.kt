package com.example.data.model

import androidx.compose.runtime.Immutable

enum class Subject(val code: String, val displayName: String, val shortLabel: String) {
    PHYSICS("P", "Physics", "PHY"),
    CHEMISTRY("C", "Chemistry", "CHEM"),
    MATHS("M", "Maths", "MATH");

    companion object {
        fun fromCode(code: String): Subject = entries.firstOrNull { it.code == code } ?: PHYSICS
    }
}

enum class AdvTier(val code: String, val label: String, val description: String) {
    HIGH("H", "High", "Frequently asked in JEE Advanced"),
    MEDIUM("M", "Medium", "Regularly tested in JEE Advanced"),
    LOW("L", "Low", "Occasional / foundation in Advanced");

    companion object {
        fun fromCode(code: String): AdvTier = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class ConfidenceLevel(val value: Int, val label: String) {
    UNSET(0, "Not rated"),
    WEAK(1, "Needs Work"),
    REVIEW(2, "Reviewing"),
    CONFIDENT(3, "Confident");

    companion object {
        fun fromValue(v: Int): ConfidenceLevel = entries.firstOrNull { it.value == v } ?: UNSET
    }
}

@Immutable
data class Chapter(
    val title: String,
    val subject: Subject,
    val classLevel: Int,
    val weightage: Int,
    val advTier: AdvTier,
    val prerequisites: List<String>,
    val topics: List<String>,
    val formulas: List<String>,
    val quickNote: String,
    val mainFocus: List<String>
) {
    val classLabel: String
        get() = when (classLevel) {
            9 -> "Class 9–10"
            else -> "Class $classLevel"
        }

    val isHighYield: Boolean
        get() = weightage >= 7 || advTier == AdvTier.HIGH
}

@Immutable
data class ChapterProgress(
    val chapterTitle: String,
    val isDone: Boolean = false,
    val isBookmarked: Boolean = false,
    val personalNote: String = "",
    val confidence: ConfidenceLevel = ConfidenceLevel.UNSET,
    val updatedAt: Long = 0L
)

@Immutable
data class StudyTask(
    val id: Long,
    val title: String,
    val subject: Subject,
    val chapterTitle: String?,
    val isCompleted: Boolean,
    val createdAt: Long
)
