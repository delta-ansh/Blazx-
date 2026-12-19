package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Chapter
import com.example.data.model.Subject
import com.example.ui.JeeUiState
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCheckbox
import com.example.ui.components.NeoPillButton
import com.example.ui.components.NeoProgressBar
import com.example.ui.components.NeoTag
import com.example.ui.components.accentColor
import com.example.ui.theme.LocalNotebookColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BacklogScreen(
    state: JeeUiState,
    onSelectGoal: (String) -> Unit,
    onToggleDone: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onAddPathToChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotebookColors.current
    var pickerExpanded by remember { mutableStateOf(false) }

    val path = state.backlogPath
    val completedInPath = path.count { it.title in state.completedTitles }
    val pendingInPath = path.size - completedInPath
    val progressFraction = if (path.isEmpty()) 0f else completedInPath.toFloat() / path.size
    val totalPathWeight = path.sumOf { it.weightage }
    val goalChapter = path.lastOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("backlog_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Target chapter picker + summary card
        item(key = "backlog_header") {
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_backlog_goal),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.muted
                    )

                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { pickerExpanded = true }
                                .testTag("backlog_goal_picker"),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bg,
                            border = BorderStroke(2.dp, colors.ink)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    goalChapter?.let { ch ->
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(ch.subject.accentColor())
                                                .border(1.5.dp, colors.ink, CircleShape)
                                        )
                                    }
                                    Text(
                                        text = state.backlogGoalTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Choose target chapter",
                                    tint = colors.ink
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = pickerExpanded,
                            onDismissRequest = { pickerExpanded = false },
                            modifier = Modifier
                                .background(colors.card)
                                .border(2.dp, colors.ink, RoundedCornerShape(8.dp))
                        ) {
                            Subject.entries.forEachIndexed { sIdx, subject ->
                                val group = state.allChapters.filter { it.subject == subject }
                                if (sIdx > 0) {
                                    HorizontalDivider(color = colors.gridDot)
                                }
                                DropdownMenuItem(
                                    enabled = false,
                                    text = {
                                        Text(
                                            text = subject.displayName.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = subject.accentColor(),
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    },
                                    onClick = {}
                                )
                                group.forEach { ch ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ch.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.ink,
                                                    fontWeight = if (ch.title == state.backlogGoalTitle) FontWeight.Bold else FontWeight.Normal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                if (ch.weightage > 0) {
                                                    Text(
                                                        text = "~${ch.weightage}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.muted
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            onSelectGoal(ch.title)
                                            pickerExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Progress readout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$completedInPath / ${path.size} chapters cleared",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.ink
                        )
                        NeoTag(
                            text = "Unlocks ~$totalPathWeight% wt",
                            highlighted = true
                        )
                    }

                    NeoProgressBar(
                        progress = progressFraction,
                        fillColor = colors.highlight,
                        height = 14.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (pendingInPath == 0) {
                                "Path complete! You're ready to master this goal."
                            } else {
                                "Follow top → bottom so each concept builds smoothly."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    NeoPillButton(
                        text = if (pendingInPath == 0) "All Done" else "Add $pendingInPath to Checklist",
                        selected = pendingInPath > 0,
                        selectedBg = colors.ink,
                        selectedText = colors.bg,
                        onClick = onAddPathToChecklist,
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Filled.AddTask,
                                contentDescription = null,
                                tint = if (pendingInPath > 0) colors.bg else colors.ink,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("add_backlog_to_checklist_button")
                    )
                }
            }
        }

        // 2. Quick Jump Popular Goal Chips
        item(key = "popular_goals") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Popular Backlog Chains",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.muted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Magnetism & EMI", "Organic Reactions", "Integration", "Modern Physics", "Vectors & 3D").forEach { title ->
                        val ch = state.allChapters.firstOrNull { it.title == title }
                        NeoPillButton(
                            text = title,
                            selected = state.backlogGoalTitle == title,
                            selectedBg = colors.highlight,
                            selectedText = colors.highlightInk,
                            accentDot = ch?.subject?.accentColor(),
                            onClick = { onSelectGoal(title) }
                        )
                    }
                }
            }
        }

        // 3. Vertical Dependency Timeline (matches HTML prototype `.path`)
        itemsIndexed(
            items = path,
            key = { _, ch -> "path_${ch.title}" }
        ) { index, chapter ->
            val isGoal = index == path.lastIndex
            val isDone = chapter.title in state.completedTitles
            BacklogTimelineNode(
                stepNumber = index + 1,
                chapter = chapter,
                isFirst = index == 0,
                isLast = isGoal,
                isDone = isDone,
                onToggleDone = { onToggleDone(chapter.title) },
                onOpenDetail = { onOpenDetail(chapter.title) }
            )
        }

        item(key = "backlog_tip") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.card,
                border = BorderStroke(1.5.dp, colors.ink)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = colors.physics,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tip: Tap any step in the path to inspect its key formulas, quick notes, and JEE Main focus before checking it off.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun BacklogTimelineNode(
    stepNumber: Int,
    chapter: Chapter,
    isFirst: Boolean,
    isLast: Boolean,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val colors = LocalNotebookColors.current
    val accent = chapter.subject.accentColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        // Left timeline rail & circle node
        Box(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            // Vertical ink line connector
            Column(modifier = Modifier.fillMaxHeight()) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .background(if (isFirst) Color.Transparent else colors.ink)
                        .align(Alignment.CenterHorizontally)
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .weight(1f)
                        .background(if (isLast) Color.Transparent else colors.ink)
                        .align(Alignment.CenterHorizontally)
                )
            }

            // Node dot
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .size(if (isLast) 22.dp else 18.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isLast -> colors.highlight
                            isDone -> accent
                            else -> colors.card
                        }
                    )
                    .border(
                        width = 3.dp,
                        color = if (isLast) colors.ink else accent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLast) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = "Goal chapter",
                        tint = colors.highlightInk,
                        modifier = Modifier.size(12.dp)
                    )
                } else if (isDone) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Right chapter card
        NeoCard(
            modifier = Modifier
                .weight(1f)
                .padding(end = 3.dp, bottom = 3.dp)
                .clickable(onClick = onOpenDetail)
                .testTag("backlog_node_${chapter.title}"),
            containerColor = if (isLast) colors.highlight.copy(alpha = if (colors.isDark) 0.18f else 0.35f) else colors.card,
            stripeColor = accent,
            shadowOffset = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoCheckbox(
                    checked = isDone,
                    accentColor = accent,
                    contentDescription = "Toggle ${chapter.title} completed",
                    onCheckedChange = onToggleDone
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLast) "GOAL • STEP $stepNumber" else "STEP $stepNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLast) colors.ink else accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (chapter.weightage > 0) {
                            NeoTag(
                                text = "~${chapter.weightage}%",
                                highlighted = isLast || chapter.weightage >= 7
                            )
                        }
                    }
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = colors.ink.copy(alpha = if (isDone) 0.65f else 1f)
                    )
                    Text(
                        text = "${chapter.subject.displayName} • ${chapter.classLabel} • ${chapter.formulas.size} formulas",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
    }
}
