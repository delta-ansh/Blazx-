package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AdvTier
import com.example.data.model.Chapter
import com.example.data.model.Subject
import com.example.ui.JeeUiState
import com.example.ui.SubjectStats
import com.example.ui.WeightageSort
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoPillButton
import com.example.ui.components.NeoProgressBar
import com.example.ui.components.NeoTag
import com.example.ui.components.accentColor
import com.example.ui.theme.LocalNotebookColors

@Composable
fun WeightageScreen(
    state: JeeUiState,
    onSelectSubject: (Subject?) -> Unit,
    onSelectSort: (WeightageSort) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotebookColors.current
    val list = state.weightageChapters
    val maxWeight = (list.maxOfOrNull { it.weightage } ?: 12).coerceAtLeast(1)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("weightage_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Subject Weighted Readiness Strip
        item(key = "subject_stats_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.subjectStatsList.forEach { stat ->
                    SubjectStatMiniCard(
                        stat = stat,
                        selected = state.weightageSubject == stat.subject,
                        onClick = {
                            onSelectSubject(
                                if (state.weightageSubject == stat.subject) null else stat.subject
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Subject Filter + Sort Pills
        item(key = "weightage_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        NeoPillButton(
                            text = "All Subjects",
                            selected = state.weightageSubject == null,
                            onClick = { onSelectSubject(null) }
                        )
                    }
                    items(Subject.entries) { subj ->
                        NeoPillButton(
                            text = subj.displayName,
                            selected = state.weightageSubject == subj,
                            selectedBg = subj.accentColor(),
                            selectedText = Color.White,
                            accentDot = subj.accentColor(),
                            onClick = { onSelectSubject(subj) }
                        )
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(WeightageSort.entries) { sort ->
                        NeoPillButton(
                            text = sort.label,
                            selected = state.weightageSort == sort,
                            selectedBg = colors.highlight,
                            selectedText = colors.highlightInk,
                            onClick = { onSelectSort(sort) }
                        )
                    }
                }
            }
        }

        // 3. Horizontal Bar Chart Card (matches HTML prototype `.panel` + `.row` + `.track` + `.fill`)
        item(key = "weightage_chart_panel") {
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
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
                                text = "JEE Main Approx. Weightage",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = "Tap any bar for formulas & notes",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted
                            )
                        }
                        NeoTag(
                            text = "${list.size} ch",
                            highlighted = true
                        )
                    }

                    list.forEach { chapter ->
                        val isDone = chapter.title in state.completedTitles
                        WeightageBarRow(
                            chapter = chapter,
                            maxWeight = maxWeight,
                            isDone = isDone,
                            onClick = { onOpenDetail(chapter.title) }
                        )
                    }
                }
            }
        }

        // 4. Advanced Tier Legend
        item(key = "adv_legend") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.card,
                border = BorderStroke(1.8.dp, colors.ink)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "About Weightage & Advanced Tier",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NeoTag(text = "Adv H", highlighted = true)
                        Text(
                            text = "High frequency in JEE Advanced",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NeoTag(text = "Adv M")
                        Text(
                            text = "Regularly asked in JEE Advanced",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NeoTag(text = "Adv L")
                        Text(
                            text = "Occasional / foundation chapter",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.weightage_disclaimer),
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
private fun SubjectStatMiniCard(
    stat: SubjectStats,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNotebookColors.current
    val accent = stat.subject.accentColor()

    NeoCard(
        modifier = modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .clickable(onClick = onClick)
            .testTag("weightage_stat_${stat.subject.shortLabel}"),
        containerColor = if (selected) accent else colors.card,
        shadowOffset = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stat.subject.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.9f) else accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "${stat.weightedPercent}%",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = if (selected) Color.White else colors.ink,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "${stat.doneChapters}/${stat.totalChapters} done",
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) Color.White.copy(alpha = 0.85f) else colors.muted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            NeoProgressBar(
                progress = stat.weightedPercent / 100f,
                fillColor = if (selected) colors.highlight else accent,
                trackColor = if (selected) Color.White.copy(alpha = 0.25f) else colors.bg,
                height = 8.dp
            )
        }
    }
}

@Composable
private fun WeightageBarRow(
    chapter: Chapter,
    maxWeight: Int,
    isDone: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalNotebookColors.current
    val accent = chapter.subject.accentColor()
    val fraction = (chapter.weightage.toFloat() / maxWeight.toFloat()).coerceIn(0.06f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Completed",
                        tint = colors.chemistry,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                }
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (chapter.advTier == AdvTier.HIGH) {
                    Surface(
                        shape = CircleShape,
                        color = colors.highlight,
                        border = BorderStroke(1.dp, colors.ink)
                    ) {
                        Text(
                            text = "H",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.highlightInk,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "~${chapter.weightage}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(colors.bg)
                .border(1.5.dp, colors.ink, RoundedCornerShape(5.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(accent)
            )
        }
    }
}
