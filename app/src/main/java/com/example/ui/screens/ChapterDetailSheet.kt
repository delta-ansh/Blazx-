package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgress
import com.example.data.model.ConfidenceLevel
import com.example.ui.components.NeoPillButton
import com.example.ui.components.NeoTag
import com.example.ui.components.accentColor
import com.example.ui.components.softContainerColor
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalNotebookColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChapterDetailSheet(
    chapter: Chapter,
    progress: ChapterProgress,
    completedTitles: Set<String>,
    unlockedChapters: List<Chapter>,
    onDismiss: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSetConfidence: (ConfidenceLevel) -> Unit,
    onSaveNote: (String) -> Unit,
    onAddTask: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onTraceBacklog: () -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = LocalNotebookColors.current
    val accent = chapter.subject.accentColor()
    val softBg = chapter.subject.softContainerColor()
    val clipboard = LocalClipboardManager.current

    var noteDraft by remember(chapter.title) { mutableStateOf(progress.personalNote) }
    LaunchedEffect(chapter.title, progress.personalNote) {
        if (noteDraft.isEmpty() && progress.personalNote.isNotEmpty()) {
            noteDraft = progress.personalNote
        }
    }

    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NeoTag(
                            text = chapter.subject.displayName,
                            backgroundColor = accent,
                            contentColor = Color.White,
                            borderColor = colors.ink
                        )
                        NeoTag(text = chapter.classLabel, backgroundColor = colors.bg)
                        if (chapter.weightage > 0) {
                            NeoTag(text = "~${chapter.weightage}% Main", highlighted = true)
                        }
                        NeoTag(text = "Adv: ${chapter.advTier.label}")
                    }
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (progress.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (progress.isBookmarked) colors.maths else colors.muted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close sheet",
                            tint = colors.ink
                        )
                    }
                }
            }

            // Quick Action Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeoPillButton(
                    text = if (progress.isDone) "Completed" else "Mark Done",
                    selected = progress.isDone,
                    selectedBg = colors.chemistry,
                    selectedText = Color.White,
                    onClick = onToggleDone,
                    leadingContent = {
                        Icon(
                            imageVector = if (progress.isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = null,
                            tint = if (progress.isDone) Color.White else colors.ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                NeoPillButton(
                    text = "Backlog Path",
                    selected = true,
                    selectedBg = colors.highlight,
                    selectedText = colors.highlightInk,
                    onClick = onTraceBacklog,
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
                    text = "Add to Checklist",
                    selected = false,
                    onClick = onAddTask,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Filled.AddTask,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            // Confidence Rating
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Confidence Level",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(ConfidenceLevel.WEAK, ConfidenceLevel.REVIEW, ConfidenceLevel.CONFIDENT).forEach { level ->
                        NeoPillButton(
                            text = level.label,
                            selected = progress.confidence == level,
                            selectedBg = when (level) {
                                ConfidenceLevel.WEAK -> colors.maths
                                ConfidenceLevel.REVIEW -> colors.highlight
                                ConfidenceLevel.CONFIDENT -> colors.chemistry
                                ConfidenceLevel.UNSET -> colors.ink
                            },
                            selectedText = if (level == ConfidenceLevel.REVIEW) colors.highlightInk else Color.White,
                            onClick = { onSetConfidence(level) }
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.gridDot, thickness = 1.5.dp)

            // Main focus
            if (chapter.mainFocus.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.section_main_focus),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chapter.mainFocus.forEach { focus ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = softBg,
                            border = BorderStroke(1.2.dp, accent)
                        ) {
                            Text(
                                text = focus,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Important Topics
            Text(
                text = stringResource(R.string.section_important_topics),
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                chapter.topics.forEach { topic ->
                    Text(
                        text = "• $topic",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink
                    )
                }
            }

            // Key Formulas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_formulas),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.bg)
                    .border(2.dp, colors.ink, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                chapter.formulas.forEach { f ->
                    Text(
                        text = "• $f",
                        style = FormulaTextStyle,
                        color = colors.ink
                    )
                }
            }

            // Quick Notes
            Text(
                text = stringResource(R.string.section_quick_notes),
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = softBg,
                border = BorderStroke(1.5.dp, accent)
            ) {
                Text(
                    text = chapter.quickNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Prerequisites
            if (chapter.prerequisites.isNotEmpty()) {
                Text(
                    text = "Prerequisites (tap to open)",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chapter.prerequisites.forEach { prereq ->
                        val isDone = prereq in completedTitles
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onOpenChapter(prereq) },
                            shape = CircleShape,
                            color = if (isDone) colors.chemistrySoft else colors.card,
                            border = BorderStroke(1.5.dp, if (isDone) colors.chemistry else colors.ink)
                        ) {
                            Text(
                                text = if (isDone) "✓ $prereq" else prereq,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDone) colors.chemistry else colors.ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Unlocks
            if (unlockedChapters.isNotEmpty()) {
                Text(
                    text = "Unlocks These Chapters",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.muted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    unlockedChapters.forEach { nextCh ->
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onOpenChapter(nextCh.title) },
                            shape = CircleShape,
                            color = colors.bg,
                            border = BorderStroke(1.2.dp, colors.ink)
                        ) {
                            Text(
                                text = "→ ${nextCh.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Personal Margin Note editor (persisted to Room)
            Text(
                text = stringResource(R.string.section_my_notes),
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                placeholder = {
                    Text(
                        text = "Jot down tricky PYQ mistakes, exceptions, or teacher shortcuts…",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = colors.ink,
                    focusedContainerColor = colors.bg,
                    unfocusedContainerColor = colors.bg,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("personal_note_input")
            )
            NeoPillButton(
                text = "Save Note",
                selected = true,
                selectedBg = colors.ink,
                selectedText = colors.bg,
                onClick = { onSaveNote(noteDraft.trim()) },
                modifier = Modifier.testTag("save_note_button")
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
