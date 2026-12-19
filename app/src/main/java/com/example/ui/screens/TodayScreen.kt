package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Chapter
import com.example.data.model.StudyTask
import com.example.data.model.Subject
import com.example.ui.JeeUiState
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCheckbox
import com.example.ui.components.NeoPillButton
import com.example.ui.components.NeoProgressBar
import com.example.ui.components.NeoTag
import com.example.ui.components.accentColor
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LightMaths
import com.example.ui.theme.LightPhysics
import com.example.ui.theme.LocalNotebookColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    state: JeeUiState,
    onAddTask: (String, Subject) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearDoneTasks: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onJumpToBacklog: (String) -> Unit,
    onOpenChaptersTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotebookColors.current
    var newTaskText by remember { mutableStateOf("") }
    var newTaskSubject by remember { mutableStateOf(Subject.PHYSICS) }

    val submitTask = {
        if (newTaskText.isNotBlank()) {
            onAddTask(newTaskText, newTaskSubject)
            newTaskText = ""
        }
    }

    val doneTasksCount = state.tasks.count { it.isCompleted }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("today_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Gradient Hero Banner matching HTML prototype `.hero`
        item(key = "hero_banner") {
            val heroShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
                    .drawBehind {
                        val o = 4.dp.toPx()
                        val cr = 16.dp.toPx()
                        drawRoundRect(
                            color = colors.shadow,
                            topLeft = Offset(o, o),
                            size = size,
                            cornerRadius = CornerRadius(cr, cr)
                        )
                    }
                    .clip(heroShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LightPhysics, LightMaths)
                        )
                    )
                    .border(2.5.dp, colors.ink, heroShape)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "JEE Main Readiness",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${state.overallWeightedPercent}%",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 48.sp,
                                    lineHeight = 52.sp
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${state.totalDoneCount} of ${state.allChapters.size} chapters completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        NeoTag(
                            text = "${state.doneWeightageSum}% wt done",
                            backgroundColor = colors.highlight,
                            contentColor = colors.highlightInk,
                            borderColor = colors.ink
                        )
                    }

                    // Subject progress pills inside hero
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.subjectStatsList.forEach { stat ->
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.5.dp, colors.ink)
                            ) {
                                Text(
                                    text = "${stat.subject.shortLabel} ${stat.doneChapters}/${stat.totalChapters}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.highlightInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    NeoProgressBar(
                        progress = state.overallWeightedPercent / 100f,
                        fillColor = colors.highlight,
                        trackColor = Color.White.copy(alpha = 0.28f),
                        height = 12.dp
                    )
                }
            }
        }

        // 2. Editorial study illustration card
        item(key = "study_art_banner") {
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp),
                containerColor = Color(0xFFF1EDFF),
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Clear backlogs step by step",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.highlightInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pick any tough chapter to trace every prerequisite in order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF564F7B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button) {
                                    onJumpToBacklog(state.backlogGoalTitle)
                                }
                                .testTag("hero_trace_backlog_button"),
                            shape = CircleShape,
                            color = colors.highlight,
                            border = BorderStroke(1.5.dp, colors.highlightInk)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Route,
                                    contentDescription = null,
                                    tint = colors.highlightInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Backlog Path",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.highlightInk
                                )
                            }
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_study_desk),
                        contentDescription = stringResource(R.string.cd_hero_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(132.dp)
                            .height(82.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        }

        // 3. Backlog Study Checklist (matches `.todo` in HTML prototype)
        item(key = "study_checklist_card") {
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
                    .animateContentSize(spring())
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.label_study_plan),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = "${state.tasks.count { !it.isCompleted }} left • $doneTasksCount done",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted
                            )
                        }
                        if (doneTasksCount > 0) {
                            TextButton(
                                onClick = onClearDoneTasks,
                                modifier = Modifier.testTag("clear_done_tasks_button")
                            ) {
                                Text(
                                    text = "Clear done",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.maths
                                )
                            }
                        }
                    }

                    // Subject picker + quick add input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Subject.entries.forEach { subj ->
                            NeoPillButton(
                                text = subj.shortLabel,
                                selected = newTaskSubject == subj,
                                onClick = { newTaskSubject = subj },
                                selectedBg = subj.accentColor(),
                                selectedText = Color.White,
                                accentDot = subj.accentColor()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            placeholder = {
                                Text(
                                    text = "Add a chapter or problem goal…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.muted
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = newTaskSubject.accentColor(),
                                unfocusedBorderColor = colors.ink,
                                focusedTextColor = colors.ink,
                                unfocusedTextColor = colors.ink,
                                focusedContainerColor = colors.bg,
                                unfocusedContainerColor = colors.bg
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitTask() }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_task_input")
                        )

                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = stringResource(R.string.cd_add_task),
                                    onClick = submitTask
                                )
                                .testTag("add_task_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.highlight,
                            border = BorderStroke(2.dp, colors.ink)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_add_task),
                                    tint = colors.highlightInk
                                )
                            }
                        }
                    }

                    if (state.tasks.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_empty_todo),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.label_empty_todo_tip),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.tasks.forEach { task ->
                                TodoTaskRow(
                                    task = task,
                                    onToggle = { onToggleTask(task.id, !task.isCompleted) },
                                    onDelete = { onDeleteTask(task.id) },
                                    onOpenLinkedChapter = {
                                        task.chapterTitle?.let(onOpenChapter)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. High-Yield Next Up
        item(key = "high_yield_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High-Yield Next Up",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                TextButton(
                    onClick = onOpenChaptersTab,
                    modifier = Modifier.testTag("view_all_chapters_button")
                ) {
                    Text(
                        text = "All chapters",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.physics
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = colors.physics,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        item(key = "high_yield_row") {
            if (state.nextHighYieldChapters.isEmpty()) {
                NeoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp, bottom = 4.dp),
                    containerColor = colors.highlight
                ) {
                    Text(
                        text = "Every weighted chapter is marked complete. Ready for full mock tests!",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.highlightInk,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 4.dp, bottom = 4.dp)
                ) {
                    items(
                        items = state.nextHighYieldChapters,
                        key = { it.title }
                    ) { chapter ->
                        val pendingPrereqs = chapter.prerequisites.count { it !in state.completedTitles }
                        HighYieldNextCard(
                            chapter = chapter,
                            pendingPrereqs = pendingPrereqs,
                            onClick = { onOpenChapter(chapter.title) }
                        )
                    }
                }
            }
        }

        // 5. Bookmarked Quick Formula Peek (if user bookmarked any chapters)
        if (state.bookmarkedChapters.isNotEmpty()) {
            item(key = "saved_formulas_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = colors.highlightInk,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.highlight)
                            .padding(3.dp)
                    )
                    Text(
                        text = "Saved Formula Sheets",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                }
            }
            items(
                items = state.bookmarkedChapters.take(3),
                key = { "saved_${it.title}" }
            ) { chapter ->
                NeoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp, bottom = 4.dp)
                        .clickable { onOpenChapter(chapter.title) },
                    stripeColor = chapter.subject.accentColor(),
                    shadowOffset = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            NeoTag(text = "~${chapter.weightage}%", highlighted = chapter.isHighYield)
                        }
                        chapter.formulas.firstOrNull()?.let { formula ->
                            Text(
                                text = formula,
                                style = FormulaTextStyle,
                                color = chapter.subject.accentColor(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Disclaimer footer
        item(key = "today_footer") {
            Text(
                text = stringResource(R.string.weightage_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TodoTaskRow(
    task: StudyTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onOpenLinkedChapter: () -> Unit
) {
    val colors = LocalNotebookColors.current
    val accent = task.subject.accentColor()
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(colors.bg)
            .border(1.8.dp, colors.ink, shape)
            .alpha(if (task.isCompleted) 0.65f else 1f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(7.dp)
                .fillMaxHeight()
                .background(accent)
        )
        NeoCheckbox(
            checked = task.isCompleted,
            accentColor = accent,
            contentDescription = if (task.isCompleted) "Mark ${task.title} incomplete" else "Mark ${task.title} complete",
            onCheckedChange = onToggle
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = task.chapterTitle != null, onClick = onOpenLinkedChapter)
                .padding(vertical = 8.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(task.subject.displayName)
                    if (task.chapterTitle != null) {
                        append(" • Tap for notes")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_task_${task.id}")
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_task),
                tint = colors.muted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HighYieldNextCard(
    chapter: Chapter,
    pendingPrereqs: Int,
    onClick: () -> Unit
) {
    val colors = LocalNotebookColors.current
    val accent = chapter.subject.accentColor()

    NeoCard(
        modifier = Modifier
            .width(216.dp)
            .clickable(onClick = onClick)
            .testTag("next_up_card_${chapter.title}"),
        stripeColor = accent,
        shadowOffset = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoTag(
                    text = chapter.subject.shortLabel,
                    backgroundColor = accent,
                    contentColor = Color.White,
                    borderColor = colors.ink
                )
                NeoTag(
                    text = "~${chapter.weightage}%",
                    highlighted = true
                )
            }
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (pendingPrereqs == 0) {
                        "Prerequisites ready"
                    } else {
                        "$pendingPrereqs prereq${if (pendingPrereqs > 1) "s" else ""} left"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (pendingPrereqs == 0) colors.chemistry else colors.muted
                )
            }
        }
    }
}
