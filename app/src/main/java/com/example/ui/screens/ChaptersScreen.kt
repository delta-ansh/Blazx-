package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdvTier
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgress
import com.example.data.model.Subject
import com.example.ui.JeeUiState
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCheckbox
import com.example.ui.components.NeoPillButton
import com.example.ui.components.NeoTag
import com.example.ui.components.accentColor
import com.example.ui.components.softContainerColor
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalNotebookColors

@Composable
fun ChaptersScreen(
    state: JeeUiState,
    onSearchChange: (String) -> Unit,
    onSelectSubject: (Subject?) -> Unit,
    onSelectClass: (Int?) -> Unit,
    onToggleBookmarkedFilter: () -> Unit,
    onToggleHighYieldFilter: () -> Unit,
    onClearFilters: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onToggleDone: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onJumpToBacklog: (String) -> Unit,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotebookColors.current
    val filtered = state.filteredChapters
    val hasFilters = state.searchQuery.isNotBlank() ||
        state.selectedSubject != null ||
        state.selectedClass != null ||
        state.onlyBookmarked ||
        state.onlyHighYield

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("chapters_screen")
    ) {
        // Search + Filters header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = colors.ink
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = colors.ink
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.ink,
                    unfocusedBorderColor = colors.ink,
                    focusedContainerColor = colors.card,
                    unfocusedContainerColor = colors.card,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapters_search_input")
            )

            // Subject pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 6.dp)
            ) {
                item {
                    NeoPillButton(
                        text = stringResource(R.string.subject_all),
                        selected = state.selectedSubject == null,
                        onClick = { onSelectSubject(null) },
                        selectedBg = colors.ink,
                        selectedText = colors.bg
                    )
                }
                items(Subject.entries) { subj ->
                    NeoPillButton(
                        text = subj.displayName,
                        selected = state.selectedSubject == subj,
                        onClick = { onSelectSubject(subj) },
                        selectedBg = subj.accentColor(),
                        selectedText = Color.White,
                        accentDot = subj.accentColor()
                    )
                }
            }

            // Secondary filter chips (Class, High Yield, Bookmarked)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    NeoPillButton(
                        text = "11th",
                        selected = state.selectedClass == 11,
                        onClick = { onSelectClass(11) },
                        selectedBg = colors.highlight,
                        selectedText = colors.highlightInk
                    )
                }
                item {
                    NeoPillButton(
                        text = "12th",
                        selected = state.selectedClass == 12,
                        onClick = { onSelectClass(12) },
                        selectedBg = colors.highlight,
                        selectedText = colors.highlightInk
                    )
                }
                item {
                    NeoPillButton(
                        text = "High Yield",
                        selected = state.onlyHighYield,
                        onClick = onToggleHighYieldFilter,
                        selectedBg = colors.highlight,
                        selectedText = colors.highlightInk
                    )
                }
                item {
                    NeoPillButton(
                        text = "Saved",
                        selected = state.onlyBookmarked,
                        onClick = onToggleBookmarkedFilter,
                        selectedBg = colors.highlight,
                        selectedText = colors.highlightInk
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filtered.size} chapter${if (filtered.size == 1) "" else "s"} • Tap to expand formulas & notes",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                if (hasFilters) {
                    TextButton(
                        onClick = onClearFilters,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.maths
                        )
                    }
                }
            }
        }

        // Chapters Accordion List
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                NeoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_empty_search),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Text(
                            text = stringResource(R.string.label_empty_search_tip),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                        if (hasFilters) {
                            Spacer(modifier = Modifier.height(4.dp))
                            NeoPillButton(
                                text = "Clear filters",
                                selected = true,
                                selectedBg = colors.highlight,
                                selectedText = colors.highlightInk,
                                onClick = onClearFilters
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.title }
                ) { chapter ->
                    val progress = state.progressMap[chapter.title] ?: ChapterProgress(chapter.title)
                    val expanded = state.expandedChapterTitle == chapter.title
                    ChapterAccordionCard(
                        chapter = chapter,
                        progress = progress,
                        completedTitles = state.completedTitles,
                        expanded = expanded,
                        onToggleExpand = { onToggleExpand(chapter.title) },
                        onToggleDone = { onToggleDone(chapter.title) },
                        onToggleBookmark = { onToggleBookmark(chapter.title) },
                        onOpenDetail = { onOpenDetail(chapter.title) },
                        onPrerequisiteClick = { prereq -> onOpenDetail(prereq) },
                        onJumpToBacklog = { onJumpToBacklog(chapter.title) },
                        onCopiedFeedback = onCopiedFeedback
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterAccordionCard(
    chapter: Chapter,
    progress: ChapterProgress,
    completedTitles: Set<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenDetail: () -> Unit,
    onPrerequisiteClick: (String) -> Unit,
    onJumpToBacklog: () -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    val colors = LocalNotebookColors.current
    val accent = chapter.subject.accentColor()
    val softBg = chapter.subject.softContainerColor()
    val clipboard = LocalClipboardManager.current

    NeoCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 3.dp, bottom = 3.dp)
            .testTag("chapter_card_${chapter.title}"),
        stripeColor = accent,
        shadowOffset = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Summary Row (clickable header)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 2.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoCheckbox(
                    checked = progress.isDone,
                    accentColor = accent,
                    contentDescription = stringResource(R.string.cd_toggle_done),
                    onCheckedChange = onToggleDone
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NeoTag(
                            text = chapter.classLabel,
                            backgroundColor = colors.bg
                        )
                        if (chapter.weightage > 0) {
                            NeoTag(
                                text = "~${chapter.weightage}% Main",
                                highlighted = chapter.weightage >= 7
                            )
                        }
                        NeoTag(
                            text = "Adv ${chapter.advTier.code}",
                            backgroundColor = when (chapter.advTier) {
                                AdvTier.HIGH -> softBg
                                else -> colors.card
                            },
                            contentColor = when (chapter.advTier) {
                                AdvTier.HIGH -> accent
                                else -> colors.muted
                            },
                            borderColor = when (chapter.advTier) {
                                AdvTier.HIGH -> accent
                                else -> colors.ink
                            }
                        )
                        if (progress.personalNote.isNotBlank()) {
                            NeoTag(
                                text = "Note",
                                backgroundColor = softBg,
                                contentColor = accent,
                                borderColor = accent
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${chapter.title}")
                ) {
                    Icon(
                        imageVector = if (progress.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (progress.isBookmarked) colors.maths else colors.muted
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.cd_expand),
                    tint = colors.ink,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }

            // Expandable Body
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring()) + fadeIn(),
                exit = shrinkVertically(spring()) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = colors.gridDot, thickness = 1.5.dp)

                    // High-yield Main focus chips
                    if (chapter.mainFocus.isNotEmpty()) {
                        SectionMiniTitle(stringResource(R.string.section_main_focus), accent)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chapter.mainFocus.forEach { focus ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = softBg,
                                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = focus,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = colors.ink,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Key Formulas block in JetBrains Mono
                    SectionMiniTitle(stringResource(R.string.section_formulas), accent)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.bg,
                        border = BorderStroke(1.5.dp, colors.ink)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Formula Sheet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString(
                                                "${chapter.title} Formulas:\n" + chapter.formulas.joinToString("\n")
                                            )
                                        )
                                        onCopiedFeedback("Copied ${chapter.title} formulas")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy formulas",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            chapter.formulas.forEach { f ->
                                Text(
                                    text = "• $f",
                                    style = FormulaTextStyle,
                                    color = colors.ink
                                )
                            }
                        }
                    }

                    // Quick Note
                    SectionMiniTitle(stringResource(R.string.section_quick_notes), accent)
                    Text(
                        text = chapter.quickNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink
                    )

                    // Prerequisites clickable chips
                    if (chapter.prerequisites.isNotEmpty()) {
                        SectionMiniTitle(stringResource(R.string.section_prerequisites), accent)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chapter.prerequisites.forEach { prereq ->
                                val isDone = prereq in completedTitles
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onPrerequisiteClick(prereq) },
                                    shape = CircleShape,
                                    color = if (isDone) colors.chemistrySoft else colors.card,
                                    border = BorderStroke(1.5.dp, if (isDone) colors.chemistry else accent)
                                ) {
                                    Text(
                                        text = if (isDone) "✓ $prereq" else prereq,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isDone) colors.chemistry else accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Action row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeoPillButton(
                            text = "Backlog Path",
                            selected = true,
                            selectedBg = colors.highlight,
                            selectedText = colors.highlightInk,
                            onClick = onJumpToBacklog,
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Outlined.Route,
                                    contentDescription = null,
                                    tint = colors.highlightInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                        NeoPillButton(
                            text = if (progress.personalNote.isNotBlank()) "Edit Note" else "Full Sheet",
                            selected = false,
                            onClick = onOpenDetail,
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionMiniTitle(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = color,
        fontWeight = FontWeight.Bold
    )
}
