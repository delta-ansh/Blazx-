package com.example.data.repository

import com.example.data.SyllabusData
import com.example.data.local.AppPreferenceEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.JeeDao
import com.example.data.local.StudyTaskEntity
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgress
import com.example.data.model.ConfidenceLevel
import com.example.data.model.StudyTask
import com.example.data.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class JeeRepository(private val dao: JeeDao) {

    val chapters: List<Chapter> = SyllabusData.allChapters

    val progressMap: Flow<Map<String, ChapterProgress>> =
        dao.observeAllProgress().map { list ->
            list.associate { entity ->
                entity.chapterTitle to ChapterProgress(
                    chapterTitle = entity.chapterTitle,
                    isDone = entity.isDone,
                    isBookmarked = entity.isBookmarked,
                    personalNote = entity.personalNote,
                    confidence = ConfidenceLevel.fromValue(entity.confidence),
                    updatedAt = entity.updatedAt
                )
            }
        }

    val tasks: Flow<List<StudyTask>> =
        dao.observeAllTasks().map { list ->
            list.map { entity ->
                StudyTask(
                    id = entity.id,
                    title = entity.title,
                    subject = Subject.fromCode(entity.subjectCode),
                    chapterTitle = entity.chapterTitle,
                    isCompleted = entity.isCompleted,
                    createdAt = entity.createdAt
                )
            }
        }

    val darkThemeOverride: Flow<Boolean?> =
        dao.observePreference(PREF_DARK_THEME).map { raw ->
            when (raw) {
                "dark" -> true
                "light" -> false
                else -> null
            }
        }

    suspend fun toggleChapterDone(title: String) {
        val current = dao.getProgress(title) ?: ChapterProgressEntity(chapterTitle = title)
        dao.upsertProgress(
            current.copy(
                isDone = !current.isDone,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setChapterDone(title: String, done: Boolean) {
        val current = dao.getProgress(title) ?: ChapterProgressEntity(chapterTitle = title)
        dao.upsertProgress(
            current.copy(
                isDone = done,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleBookmark(title: String) {
        val current = dao.getProgress(title) ?: ChapterProgressEntity(chapterTitle = title)
        dao.upsertProgress(
            current.copy(
                isBookmarked = !current.isBookmarked,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun savePersonalNote(title: String, note: String) {
        val current = dao.getProgress(title) ?: ChapterProgressEntity(chapterTitle = title)
        dao.upsertProgress(
            current.copy(
                personalNote = note,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setConfidence(title: String, level: ConfidenceLevel) {
        val current = dao.getProgress(title) ?: ChapterProgressEntity(chapterTitle = title)
        dao.upsertProgress(
            current.copy(
                confidence = level.value,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addTask(title: String, subject: Subject, chapterTitle: String? = null) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        dao.insertTask(
            StudyTaskEntity(
                title = trimmed,
                subjectCode = subject.code,
                chapterTitle = chapterTitle
            )
        )
    }

    suspend fun addBacklogPathTasks(chapters: List<Chapter>, completedTitles: Set<String>) {
        chapters.filter { it.title !in completedTitles }.forEach { ch ->
            dao.insertTask(
                StudyTaskEntity(
                    title = "Revise ${ch.title}",
                    subjectCode = ch.subject.code,
                    chapterTitle = ch.title
                )
            )
        }
    }

    suspend fun setTaskCompleted(id: Long, completed: Boolean) {
        dao.setTaskCompleted(id, completed)
    }

    suspend fun deleteTask(id: Long) {
        dao.deleteTask(id)
    }

    suspend fun clearCompletedTasks() {
        dao.clearCompletedTasks()
    }

    suspend fun seedStarterTasksIfNeeded() {
        val seeded = dao.getPreference(PREF_SEEDED)
        if (seeded == null && dao.countTasks() == 0) {
            dao.setPreference(AppPreferenceEntity(PREF_SEEDED, "1"))
            val starters = listOf(
                StudyTaskEntity(
                    title = "Review Laws of Motion & Friction FBDs",
                    subjectCode = "P",
                    chapterTitle = "Laws of Motion & Friction"
                ),
                StudyTaskEntity(
                    title = "Revise GOC carbocation stability & acidity",
                    subjectCode = "C",
                    chapterTitle = "General Organic Chemistry"
                ),
                StudyTaskEntity(
                    title = "Practice 10 Integration King's property Qs",
                    subjectCode = "M",
                    chapterTitle = "Integration"
                )
            )
            starters.forEach { dao.insertTask(it) }
        } else if (seeded == null) {
            dao.setPreference(AppPreferenceEntity(PREF_SEEDED, "1"))
        }
    }

    suspend fun setDarkThemeOverride(isDark: Boolean) {
        dao.setPreference(
            AppPreferenceEntity(
                key = PREF_DARK_THEME,
                value = if (isDark) "dark" else "light"
            )
        )
    }

    fun getBacklogPath(goalTitle: String): List<Chapter> = SyllabusData.getBacklogPath(goalTitle)

    fun getUnlockedBy(chapterTitle: String): List<Chapter> = SyllabusData.getUnlockedBy(chapterTitle)

    companion object {
        private const val PREF_DARK_THEME = "dark_theme_override"
        private const val PREF_SEEDED = "starter_tasks_seeded"
    }
}
