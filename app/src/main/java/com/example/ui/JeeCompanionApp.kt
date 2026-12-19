package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ChapterProgress
import com.example.ui.components.HighlighterTitle
import com.example.ui.components.dotGridBackground
import com.example.ui.screens.BacklogScreen
import com.example.ui.screens.ChapterDetailSheet
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeightageScreen
import com.example.ui.theme.JeeCompanionTheme
import com.example.ui.theme.LocalNotebookColors

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(AppTab.TODAY, "Today", Icons.Filled.Home, Icons.Outlined.Home, "nav_today"),
    NavItem(AppTab.CHAPTERS, "Chapters", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_chapters"),
    NavItem(AppTab.BACKLOG, "Backlog", Icons.Filled.Route, Icons.Outlined.Route, "nav_backlog"),
    NavItem(AppTab.WEIGHTAGE, "Weightage", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_weightage")
)

@Composable
fun JeeCompanionApp(viewModel: JeeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = state.darkThemeOverride ?: systemDark

    JeeCompanionTheme(darkTheme = isDark) {
        val colors = LocalNotebookColors.current
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(state.snackbarMessage) {
            state.snackbarMessage?.let { msg ->
                snackbarHostState.showSnackbar(
                    message = msg,
                    duration = SnackbarDuration.Short
                )
                viewModel.consumeMessage()
            }
        }

        // Back navigates from secondary tabs back to Today before exiting
        BackHandler(enabled = state.detailChapter == null && state.activeTab != AppTab.TODAY) {
            viewModel.selectTab(AppTab.TODAY)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .dotGridBackground(colors.bg, colors.gridDot)
        ) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = colors.card,
                        contentColor = colors.ink,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 0.dp, color = Color.Transparent)
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            IconButton(
                                onClick = { viewModel.toggleTheme(isDark) },
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = stringResource(R.string.cd_toggle_theme),
                                    tint = colors.ink
                                )
                            }
                            navItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.highlightInk,
                                        selectedTextColor = colors.ink,
                                        indicatorColor = colors.highlight,
                                        unselectedIconColor = colors.muted,
                                        unselectedTextColor = colors.muted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(colors.ink)
                    )

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = colors.ink,
                                    contentColor = colors.bg,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        },
                        topBar = {
                            NotebookTopBar(
                                isDark = isDark,
                                showThemeToggle = false,
                                subtitle = subtitleForTab(state.activeTab),
                                onToggleTheme = { viewModel.toggleTheme(isDark) }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            TabContentArea(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.widthIn(max = 860.dp)
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = colors.ink,
                                contentColor = colors.bg,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    },
                    topBar = {
                        NotebookTopBar(
                            isDark = isDark,
                            showThemeToggle = true,
                            subtitle = subtitleForTab(state.activeTab),
                            onToggleTheme = { viewModel.toggleTheme(isDark) }
                        )
                    },
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.card)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(colors.ink)
                            )
                            NavigationBar(
                                containerColor = colors.card,
                                contentColor = colors.ink,
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                navItems.forEach { item ->
                                    val selected = state.activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.highlightInk,
                                            selectedTextColor = colors.ink,
                                            indicatorColor = colors.highlight,
                                            unselectedIconColor = colors.muted,
                                            unselectedTextColor = colors.muted
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        TabContentArea(state = state, viewModel = viewModel)
                    }
                }
            }
        }

        // Chapter Detail Modal Sheet
        state.detailChapter?.let { chapter ->
            val progress = state.progressMap[chapter.title] ?: ChapterProgress(chapter.title)
            ChapterDetailSheet(
                chapter = chapter,
                progress = progress,
                completedTitles = state.completedTitles,
                unlockedChapters = viewModel.getUnlockedBy(chapter.title),
                onDismiss = { viewModel.closeChapterDetail() },
                onToggleDone = { viewModel.toggleChapterDone(chapter.title) },
                onToggleBookmark = { viewModel.toggleBookmark(chapter.title) },
                onSetConfidence = { level -> viewModel.setConfidence(chapter.title, level) },
                onSaveNote = { note -> viewModel.savePersonalNote(chapter.title, note) },
                onAddTask = {
                    viewModel.addTask(
                        title = "Revise ${chapter.title}",
                        subject = chapter.subject,
                        chapterTitle = chapter.title
                    )
                    viewModel.showMessage("Added ${chapter.title} to Checklist")
                },
                onOpenChapter = { targetTitle -> viewModel.openChapterDetail(targetTitle) },
                onTraceBacklog = { viewModel.jumpToBacklog(chapter.title) },
                onCopiedFeedback = { msg -> viewModel.showMessage(msg) }
            )
        }
    }
}

private fun subtitleForTab(tab: AppTab): String = when (tab) {
    AppTab.TODAY -> "Your JEE Main & Advanced study notebook"
    AppTab.CHAPTERS -> "38 chapters • Formulas, notes & prerequisites"
    AppTab.BACKLOG -> "Step-by-step prerequisite dependency chain"
    AppTab.WEIGHTAGE -> "Approximate JEE Main question share by topic"
}

@Composable
private fun NotebookTopBar(
    isDark: Boolean,
    showThemeToggle: Boolean,
    subtitle: String,
    onToggleTheme: () -> Unit
) {
    val colors = LocalNotebookColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            HighlighterTitle(
                text = stringResource(R.string.app_name),
                textStyle = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (showThemeToggle) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleTheme)
                    .testTag("theme_toggle_button"),
                shape = CircleShape,
                color = colors.card,
                border = BorderStroke(2.dp, colors.ink)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = colors.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContentArea(
    state: JeeUiState,
    viewModel: JeeViewModel,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = {
            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
        },
        label = "tab_content",
        modifier = modifier.fillMaxSize()
    ) { tab ->
        when (tab) {
            AppTab.TODAY -> TodayScreen(
                state = state,
                onAddTask = { title, subject -> viewModel.addTask(title, subject) },
                onToggleTask = { id, done -> viewModel.setTaskCompleted(id, done) },
                onDeleteTask = { id -> viewModel.deleteTask(id) },
                onClearDoneTasks = { viewModel.clearCompletedTasks() },
                onOpenChapter = { title -> viewModel.openChapterDetail(title) },
                onJumpToBacklog = { goal -> viewModel.jumpToBacklog(goal) },
                onOpenChaptersTab = { viewModel.selectTab(AppTab.CHAPTERS) }
            )
            AppTab.CHAPTERS -> ChaptersScreen(
                state = state,
                onSearchChange = viewModel::updateSearch,
                onSelectSubject = viewModel::selectSubject,
                onSelectClass = viewModel::selectClass,
                onToggleBookmarkedFilter = viewModel::toggleBookmarkedFilter,
                onToggleHighYieldFilter = viewModel::toggleHighYieldFilter,
                onClearFilters = viewModel::clearAllFilters,
                onToggleExpand = viewModel::toggleExpandChapter,
                onToggleDone = viewModel::toggleChapterDone,
                onToggleBookmark = viewModel::toggleBookmark,
                onOpenDetail = viewModel::openChapterDetail,
                onJumpToBacklog = viewModel::jumpToBacklog,
                onCopiedFeedback = viewModel::showMessage
            )
            AppTab.BACKLOG -> BacklogScreen(
                state = state,
                onSelectGoal = viewModel::selectBacklogGoal,
                onToggleDone = viewModel::toggleChapterDone,
                onOpenDetail = viewModel::openChapterDetail,
                onAddPathToChecklist = viewModel::addBacklogPathToChecklist
            )
            AppTab.WEIGHTAGE -> WeightageScreen(
                state = state,
                onSelectSubject = viewModel::selectWeightageSubject,
                onSelectSort = viewModel::selectWeightageSort,
                onOpenDetail = viewModel::openChapterDetail
            )
        }
    }
}
