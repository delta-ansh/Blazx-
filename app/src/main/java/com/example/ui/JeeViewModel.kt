package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgress
import com.example.data.model.ConfidenceLevel
import com.example.data.model.StudyTask
import com.example.data.model.Subject
import com.example.data.repository.JeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    TODAY("Today"),
    CHAPTERS("Chapters"),
    BACKLOG("Backlog"),
    WEIGHTAGE("Weightage")
}

enum class WeightageSort(val label: String) {
    HIGHEST("Highest %"),
    CLASS_ORDER("Class Order"),
    PENDING_FIRST("Pending First")
}

@Immutable
data class SubjectStats(
    val subject: Subject,
    val totalChapters: Int,
    val doneChapters: Int,
    val totalWeightage: Int,
    val doneWeightage: Int
) {
    val weightedPercent: Int
        get() = if (totalWeightage == 0) 0 else ((doneWeightage * 100f) / totalWeightage).toInt()
    val chapterPercent: Int
        get() = if (totalChapters == 0) 0 else ((doneChapters * 100f) / totalChapters).toInt()
}

@Immutable
data class JeeUiState(
    val activeTab: AppTab = AppTab.TODAY,
    val allChapters: List<Chapter> = emptyList(),
    val progressMap: Map<String, ChapterProgress> = emptyMap(),
    val tasks: List<StudyTask> = emptyList(),
    val darkThemeOverride: Boolean? = null,
    // Chapters tab filters
    val searchQuery: String = "",
    val selectedSubject: Subject? = null,
    val selectedClass: Int? = null,
    val onlyBookmarked: Boolean = false,
    val onlyHighYield: Boolean = false,
    val expandedChapterTitle: String? = null,
    // Backlog tab
    val backlogGoalTitle: String = "Magnetism & EMI",
    val backlogPath: List<Chapter> = emptyList(),
    // Weightage tab
    val weightageSubject: Subject? = null,
    val weightageSort: WeightageSort = WeightageSort.HIGHEST,
    // Detail bottom sheet
    val detailChapterTitle: String? = null,
    // Feedback toast message
    val snackbarMessage: String? = null
) {
    val totalDoneCount: Int
        get() = allChapters.count { progressMap[it.title]?.isDone == true }

    val totalWeightageSum: Int
        get() = allChapters.sumOf { it.weightage }

    val doneWeightageSum: Int
        get() = allChapters
            .filter { progressMap[it.title]?.isDone == true }
            .sumOf { it.weightage }

    val overallWeightedPercent: Int
        get() = if (totalWeightageSum == 0) 0 else ((doneWeightageSum * 100f) / totalWeightageSum).toInt()

    val bookmarkedChapters: List<Chapter>
        get() = allChapters.filter { progressMap[it.title]?.isBookmarked == true }

    val completedTitles: Set<String>
        get() = progressMap.values.filter { it.isDone }.mapTo(mutableSetOf()) { it.chapterTitle }

    val filteredChapters: List<Chapter>
        get() {
            val q = searchQuery.trim().lowercase()
            return allChapters.filter { ch ->
                val matchesSubject = selectedSubject == null || ch.subject == selectedSubject
                val matchesClass = selectedClass == null || ch.classLevel == selectedClass
                val matchesBookmark = !onlyBookmarked || (progressMap[ch.title]?.isBookmarked == true)
                val matchesYield = !onlyHighYield || ch.isHighYield
                val matchesQuery = q.isEmpty() ||
                    ch.title.lowercase().contains(q) ||
                    ch.quickNote.lowercase().contains(q) ||
                    ch.topics.any { it.lowercase().contains(q) } ||
                    ch.formulas.any { it.lowercase().contains(q) } ||
                    ch.mainFocus.any { it.lowercase().contains(q) } ||
                    ch.prerequisites.any { it.lowercase().contains(q) }
                matchesSubject && matchesClass && matchesBookmark && matchesYield && matchesQuery
            }
        }

    val nextHighYieldChapters: List<Chapter>
        get() = allChapters
            .filter { progressMap[it.title]?.isDone != true && it.weightage > 0 }
            .sortedWith(compareByDescending<Chapter> { it.weightage }.thenBy { it.prerequisites.count { p -> p !in completedTitles } })
            .take(4)

    val weightageChapters: List<Chapter>
        get() {
            val base = allChapters.filter {
                it.weightage > 0 && (weightageSubject == null || it.subject == weightageSubject)
            }
            return when (weightageSort) {
                WeightageSort.HIGHEST -> base.sortedWith(compareByDescending<Chapter> { it.weightage }.thenBy { it.subject.ordinal })
                WeightageSort.CLASS_ORDER -> base.sortedWith(compareBy<Chapter> { it.subject.ordinal }.thenBy { it.classLevel }.thenByDescending { it.weightage })
                WeightageSort.PENDING_FIRST -> base.sortedWith(compareBy<Chapter> { progressMap[it.title]?.isDone == true }.thenByDescending { it.weightage })
            }
        }

    val subjectStatsList: List<SubjectStats>
        get() = Subject.entries.map { subject ->
            val group = allChapters.filter { it.subject == subject && it.weightage > 0 }
            val doneGroup = group.filter { progressMap[it.title]?.isDone == true }
            SubjectStats(
                subject = subject,
                totalChapters = group.size,
                doneChapters = doneGroup.size,
                totalWeightage = group.sumOf { it.weightage },
                doneWeightage = doneGroup.sumOf { it.weightage }
            )
        }

    val detailChapter: Chapter?
        get() = detailChapterTitle?.let { t -> allChapters.firstOrNull { it.title == t } }
}

private data class FilterState(
    val activeTab: AppTab = AppTab.TODAY,
    val searchQuery: String = "",
    val selectedSubject: Subject? = null,
    val selectedClass: Int? = null,
    val onlyBookmarked: Boolean = false,
    val onlyHighYield: Boolean = false,
    val expandedChapterTitle: String? = null,
    val backlogGoalTitle: String = "Magnetism & EMI",
    val weightageSubject: Subject? = null,
    val weightageSort: WeightageSort = WeightageSort.HIGHEST,
    val detailChapterTitle: String? = null,
    val snackbarMessage: String? = null
)

class JeeViewModel(private val repository: JeeRepository) : ViewModel() {

    private val localFilter = MutableStateFlow(FilterState())

    val uiState: StateFlow<JeeUiState> = combine(
        localFilter,
        repository.progressMap,
        repository.tasks,
        repository.darkThemeOverride
    ) { filter, progress, tasks, darkOverride ->
        JeeUiState(
            activeTab = filter.activeTab,
            allChapters = repository.chapters,
            progressMap = progress,
            tasks = tasks,
            darkThemeOverride = darkOverride,
            searchQuery = filter.searchQuery,
            selectedSubject = filter.selectedSubject,
            selectedClass = filter.selectedClass,
            onlyBookmarked = filter.onlyBookmarked,
            onlyHighYield = filter.onlyHighYield,
            expandedChapterTitle = filter.expandedChapterTitle,
            backlogGoalTitle = filter.backlogGoalTitle,
            backlogPath = repository.getBacklogPath(filter.backlogGoalTitle),
            weightageSubject = filter.weightageSubject,
            weightageSort = filter.weightageSort,
            detailChapterTitle = filter.detailChapterTitle,
            snackbarMessage = filter.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JeeUiState(
            allChapters = repository.chapters,
            backlogPath = repository.getBacklogPath("Magnetism & EMI")
        )
    )

    init {
        viewModelScope.launch {
            repository.seedStarterTasksIfNeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        localFilter.value = localFilter.value.copy(activeTab = tab)
    }

    fun updateSearch(query: String) {
        localFilter.value = localFilter.value.copy(searchQuery = query)
    }

    fun selectSubject(subject: Subject?) {
        localFilter.value = localFilter.value.copy(
            selectedSubject = if (localFilter.value.selectedSubject == subject) null else subject
        )
    }

    fun selectClass(cls: Int?) {
        localFilter.value = localFilter.value.copy(
            selectedClass = if (localFilter.value.selectedClass == cls) null else cls
        )
    }

    fun toggleBookmarkedFilter() {
        localFilter.value = localFilter.value.copy(onlyBookmarked = !localFilter.value.onlyBookmarked)
    }

    fun toggleHighYieldFilter() {
        localFilter.value = localFilter.value.copy(onlyHighYield = !localFilter.value.onlyHighYield)
    }

    fun clearAllFilters() {
        localFilter.value = localFilter.value.copy(
            searchQuery = "",
            selectedSubject = null,
            selectedClass = null,
            onlyBookmarked = false,
            onlyHighYield = false
        )
    }

    fun toggleExpandChapter(title: String) {
        localFilter.value = localFilter.value.copy(
            expandedChapterTitle = if (localFilter.value.expandedChapterTitle == title) null else title
        )
    }

    fun openChapterDetail(title: String) {
        localFilter.value = localFilter.value.copy(detailChapterTitle = title)
    }

    fun closeChapterDetail() {
        localFilter.value = localFilter.value.copy(detailChapterTitle = null)
    }

    fun jumpToBacklog(goalTitle: String) {
        localFilter.value = localFilter.value.copy(
            activeTab = AppTab.BACKLOG,
            backlogGoalTitle = goalTitle,
            detailChapterTitle = null
        )
    }

    fun selectBacklogGoal(goalTitle: String) {
        localFilter.value = localFilter.value.copy(backlogGoalTitle = goalTitle)
    }

    fun selectWeightageSubject(subject: Subject?) {
        localFilter.value = localFilter.value.copy(weightageSubject = subject)
    }

    fun selectWeightageSort(sort: WeightageSort) {
        localFilter.value = localFilter.value.copy(weightageSort = sort)
    }

    fun toggleChapterDone(title: String) {
        viewModelScope.launch {
            repository.toggleChapterDone(title)
        }
    }

    fun toggleBookmark(title: String) {
        viewModelScope.launch {
            repository.toggleBookmark(title)
        }
    }

    fun savePersonalNote(title: String, note: String) {
        viewModelScope.launch {
            repository.savePersonalNote(title, note)
            showMessage("Note saved for $title")
        }
    }

    fun setConfidence(title: String, level: ConfidenceLevel) {
        viewModelScope.launch {
            repository.setConfidence(title, level)
        }
    }

    fun addTask(title: String, subject: Subject, chapterTitle: String? = null) {
        viewModelScope.launch {
            repository.addTask(title, subject, chapterTitle)
        }
    }

    fun addBacklogPathToChecklist() {
        val state = uiState.value
        val remaining = state.backlogPath.filter { it.title !in state.completedTitles }
        if (remaining.isEmpty()) {
            showMessage("All chapters in this path are already done!")
            return
        }
        viewModelScope.launch {
            repository.addBacklogPathTasks(state.backlogPath, state.completedTitles)
            showMessage("Added ${remaining.size} chapters to Today's Checklist")
        }
    }

    fun setTaskCompleted(id: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setTaskCompleted(id, completed)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkThemeOverride(!currentlyDark)
        }
    }

    fun getUnlockedBy(chapterTitle: String): List<Chapter> = repository.getUnlockedBy(chapterTitle)

    fun showMessage(msg: String) {
        localFilter.value = localFilter.value.copy(snackbarMessage = msg)
    }

    fun consumeMessage() {
        localFilter.value = localFilter.value.copy(snackbarMessage = null)
    }

    class Factory(private val repository: JeeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JeeViewModel(repository) as T
        }
    }
}
