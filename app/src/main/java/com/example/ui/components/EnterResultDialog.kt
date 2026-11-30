package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Card
import com.example.data.MatchConverters
import com.example.data.MatchEntity
import com.example.data.Scorer
import com.example.formatDate
import com.example.parseCardsTextInput
import com.example.parseScorersTextInput
import com.example.ui.icons.IosIcons
import com.example.ui.theme.TurfGreenPrimary
import com.example.ui.theme.TurfGreenTertiary

private enum class MatchOutcomeMode {
    PLAYED,
    ABANDONED,
    POSTPONED,
    NO_RESULT
}

@Composable
fun EnterResultDialog(
    match: MatchEntity,
    onDismiss: () -> Unit,
    onSave: (
        hGoals: Int?,
        aGoals: Int?,
        isAbandoned: Boolean,
        abandonedMinute: Int?,
        isPostponed: Boolean,
        isNoResult: Boolean,
        scorers: List<Scorer>,
        yellows: List<Card>,
        reds: List<Card>,
        motm: String
    ) -> Unit,
    onClearScore: () -> Unit,
    showToast: (String) -> Unit
) {
    val initialMode = remember(match.id) {
        when {
            match.isAbandoned -> MatchOutcomeMode.ABANDONED
            match.isPostponed -> MatchOutcomeMode.POSTPONED
            match.isNoResult -> MatchOutcomeMode.NO_RESULT
            else -> MatchOutcomeMode.PLAYED
        }
    }

    var outcomeMode by remember(match.id) { mutableStateOf(initialMode) }
    var hGoalsStr by remember(match.id) { mutableStateOf(match.hGoals?.toString() ?: "0") }
    var aGoalsStr by remember(match.id) { mutableStateOf(match.aGoals?.toString() ?: "0") }
    var abandonedMinStr by remember(match.id) { mutableStateOf(match.abandonedMinute?.toString() ?: "") }

    val initScorers = remember(match.id, match.scorersRaw) { MatchConverters.stringToScorers(match.scorersRaw) }
    var scorersText by remember(match.id) {
        mutableStateOf(initScorers.joinToString("\n") { "${it.name} ${it.team} ${it.minute}".trim() })
    }
    val initYellows = remember(match.id, match.yellowsRaw) { MatchConverters.stringToCards(match.yellowsRaw) }
    var yellowsText by remember(match.id) {
        mutableStateOf(initYellows.joinToString("\n") { "${it.name} ${it.team}".trim() })
    }
    val initReds = remember(match.id, match.redsRaw) { MatchConverters.stringToCards(match.redsRaw) }
    var redsText by remember(match.id) {
        mutableStateOf(initReds.joinToString("\n") { "${it.name} ${it.team}".trim() })
    }
    var motm by remember(match.id) { mutableStateOf(match.motm) }

    val hasAnyEvents = scorersText.isNotBlank() || yellowsText.isNotBlank() || redsText.isNotBlank() || motm.isNotBlank()
    var showEventsSection by remember(match.id) { mutableStateOf(hasAnyEvents) }
    var showClearConfirm by remember(match.id) { mutableStateOf(false) }

    val hasExistingRecord = match.hGoals != null || match.isAbandoned || match.isPostponed || match.isNoResult ||
        match.scorersRaw.isNotBlank() || match.yellowsRaw.isNotBlank() || match.redsRaw.isNotBlank() || match.motm.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 440.dp)
                .heightIn(max = 650.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Compact iOS Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "WEEK ${match.week}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "• ${formatDate(match.dateStr)}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Log Match Outcome",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f), CircleShape)
                            .testTag("close_enter_result_btn")
                    ) {
                        Icon(
                            imageVector = IosIcons.XMark,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Outcome Mode 2x2 iOS Pill Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutcomePillButton(
                                label = "Played",
                                icon = IosIcons.SoccerBall,
                                selected = outcomeMode == MatchOutcomeMode.PLAYED,
                                accentColor = TurfGreenPrimary,
                                onClick = { outcomeMode = MatchOutcomeMode.PLAYED },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("outcome_played_pill")
                            )
                            OutcomePillButton(
                                label = "Abandoned",
                                icon = IosIcons.ExclamationTriangle,
                                selected = outcomeMode == MatchOutcomeMode.ABANDONED,
                                accentColor = Color(0xFFD32F2F),
                                onClick = { outcomeMode = MatchOutcomeMode.ABANDONED },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("outcome_abandoned_pill")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutcomePillButton(
                                label = "Postponed",
                                icon = IosIcons.Clock,
                                selected = outcomeMode == MatchOutcomeMode.POSTPONED,
                                accentColor = Color(0xFFE65100),
                                onClick = { outcomeMode = MatchOutcomeMode.POSTPONED },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("outcome_postponed_pill")
                            )
                            OutcomePillButton(
                                label = "No Result",
                                icon = IosIcons.SlashCircle,
                                selected = outcomeMode == MatchOutcomeMode.NO_RESULT,
                                accentColor = TurfGreenTertiary,
                                onClick = { outcomeMode = MatchOutcomeMode.NO_RESULT },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("outcome_no_result_pill")
                            )
                        }
                    }

                    // Compact Scoreboard Input (Played or Abandoned scoreline)
                    AnimatedVisibility(
                        visible = outcomeMode == MatchOutcomeMode.PLAYED || outcomeMode == MatchOutcomeMode.ABANDONED,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                border = BorderStroke(
                                    0.75.dp,
                                    if (outcomeMode == MatchOutcomeMode.ABANDONED) {
                                        Color(0xFFD32F2F).copy(alpha = 0.3f)
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        TeamScoreStepper(
                                            teamName = match.homeTeamName,
                                            roleLabel = "HOME",
                                            scoreText = hGoalsStr,
                                            onScoreTextChange = { hGoalsStr = it.filter { c -> c.isDigit() }.take(2) },
                                            testTagPrefix = "home_score",
                                            modifier = Modifier.weight(1f)
                                        )

                                        Text(
                                            text = ":",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )

                                        TeamScoreStepper(
                                            teamName = match.awayTeamName,
                                            roleLabel = "AWAY",
                                            scoreText = aGoalsStr,
                                            onScoreTextChange = { aGoalsStr = it.filter { c -> c.isDigit() }.take(2) },
                                            testTagPrefix = "away_score",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Minute Abandoned Input + Quick Minute Presets
                                    AnimatedVisibility(
                                        visible = outcomeMode == MatchOutcomeMode.ABANDONED,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = Color(0xFFD32F2F).copy(alpha = 0.2f)
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = IosIcons.Clock,
                                                        contentDescription = null,
                                                        tint = Color(0xFFD32F2F),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = "Stopped at minute",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFFB71C1C)
                                                    )
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.35f)),
                                                    modifier = Modifier.width(86.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        BasicTextField(
                                                            value = abandonedMinStr,
                                                            onValueChange = { abandonedMinStr = it.filter { c -> c.isDigit() }.take(3) },
                                                            singleLine = true,
                                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                            textStyle = TextStyle(
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                textAlign = TextAlign.Center
                                                            ),
                                                            cursorBrush = SolidColor(Color(0xFFD32F2F)),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("abandoned_minute_input"),
                                                            decorationBox = { innerTextField ->
                                                                Box(contentAlignment = Alignment.Center) {
                                                                    if (abandonedMinStr.isEmpty()) {
                                                                        Text(
                                                                            "67",
                                                                            fontSize = 14.sp,
                                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                                        )
                                                                    }
                                                                    innerTextField()
                                                                }
                                                            }
                                                        )
                                                        Text(
                                                            text = "'",
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFD32F2F)
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf(45, 60, 75, 80).forEach { preset ->
                                                    val isCurrent = abandonedMinStr == preset.toString()
                                                    Surface(
                                                        onClick = { abandonedMinStr = preset.toString() },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (isCurrent) Color(0xFFD32F2F).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(
                                                            0.5.dp,
                                                            if (isCurrent) Color(0xFFD32F2F).copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = "${preset}'",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = if (isCurrent) Color(0xFFB71C1C) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = 5.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Collapsible Events & Metadata Section (keeps dialog small & clean)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clickable { showEventsSection = !showEventsSection }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("toggle_events_accordion"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = IosIcons.Clipboard,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Scorers, Cards & MOTM",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                val sCount = parseScorersTextInput(scorersText).size
                                                val yCount = parseCardsTextInput(yellowsText).size
                                                val rCount = parseCardsTextInput(redsText).size
                                                val summary = buildList {
                                                    if (sCount > 0) add("$sCount goal${if (sCount > 1) "s" else ""}")
                                                    if (yCount > 0) add("${yCount} YC")
                                                    if (rCount > 0) add("${rCount} RC")
                                                    if (motm.isNotBlank()) add("MOTM")
                                                }.joinToString(" • ")
                                                if (summary.isNotBlank()) {
                                                    Text(
                                                        text = summary,
                                                        fontSize = 10.5.sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                        Icon(
                                            imageVector = if (showEventsSection) IosIcons.ChevronUp else IosIcons.ChevronDown,
                                            contentDescription = "Toggle Events",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = showEventsSection,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (scorersText.isNotBlank()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    TextButton(
                                                        onClick = {
                                                            scorersText = ""
                                                            showToast("Scorers cleared — tap Save to apply")
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = IosIcons.ArrowCounterClockwise,
                                                            contentDescription = null,
                                                            tint = Color.Red,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Clear Scorers", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                            }
                                            OutlinedTextField(
                                                value = scorersText,
                                                onValueChange = { scorersText = it },
                                                label = { Text("Goal Scorers (Name Team Min)", fontSize = 11.5.sp) },
                                                placeholder = { Text("e.g. Chikwanda Flesk 23", fontSize = 11.5.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 2,
                                                maxLines = 4,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            OutlinedTextField(
                                                value = yellowsText,
                                                onValueChange = { yellowsText = it },
                                                label = { Text("Yellow Cards (Name Team)", fontSize = 11.5.sp) },
                                                placeholder = { Text("e.g. Mubaiwa Whispers", fontSize = 11.5.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 1,
                                                maxLines = 3,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            OutlinedTextField(
                                                value = redsText,
                                                onValueChange = { redsText = it },
                                                label = { Text("Red Cards (Name Team)", fontSize = 11.5.sp) },
                                                placeholder = { Text("e.g. Sithole Prison", fontSize = 11.5.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 1,
                                                maxLines = 3,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            OutlinedTextField(
                                                value = motm,
                                                onValueChange = { motm = it },
                                                label = { Text("Man of the Match", fontSize = 11.5.sp) },
                                                placeholder = { Text("e.g. John Moyo - Safeguard", fontSize = 11.5.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Postponed Notice
                    AnimatedVisibility(
                        visible = outcomeMode == MatchOutcomeMode.POSTPONED,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFE65100).copy(alpha = 0.08f),
                            border = BorderStroke(0.75.dp, Color(0xFFE65100).copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = IosIcons.Clock,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${match.homeTeamName} vs ${match.awayTeamName}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Marked as Postponed (PPD) in scores. Zero points awarded and fixture remains pending for replay.",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    // No Result / Unfulfilled Notice
                    AnimatedVisibility(
                        visible = outcomeMode == MatchOutcomeMode.NO_RESULT,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = TurfGreenTertiary.copy(alpha = 0.1f),
                            border = BorderStroke(0.75.dp, TurfGreenTertiary.copy(alpha = 0.32f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = IosIcons.SlashCircle,
                                    contentDescription = null,
                                    tint = TurfGreenTertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${match.homeTeamName} vs ${match.awayTeamName}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Recorded as played without a result. Neither team receives points (P+1, Pts+0) and the match will not be replayed.",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact iOS Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasExistingRecord) {
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("clear_match_score_btn"),
                            shape = RoundedCornerShape(13.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                        ) {
                            Icon(
                                imageVector = IosIcons.ArrowCounterClockwise,
                                contentDescription = "Clear Match Score",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Clear", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = {
                            when (outcomeMode) {
                                MatchOutcomeMode.PLAYED -> {
                                    val hg = hGoalsStr.toIntOrNull()
                                    val ag = aGoalsStr.toIntOrNull()
                                    if (hg == null || ag == null || hg < 0 || ag < 0) {
                                        showToast("Enter valid non-negative goals for both teams")
                                        return@Button
                                    }
                                    onSave(
                                        hg,
                                        ag,
                                        false,
                                        null,
                                        false,
                                        false,
                                        parseScorersTextInput(scorersText),
                                        parseCardsTextInput(yellowsText),
                                        parseCardsTextInput(redsText),
                                        motm.trim()
                                    )
                                }
                                MatchOutcomeMode.ABANDONED -> {
                                    val hg = hGoalsStr.toIntOrNull()
                                    val ag = aGoalsStr.toIntOrNull()
                                    val min = abandonedMinStr.toIntOrNull()
                                    if (hg == null || ag == null || hg < 0 || ag < 0) {
                                        showToast("Enter valid scoreline at abandonment")
                                        return@Button
                                    }
                                    if (min == null || min !in 1..130) {
                                        showToast("Enter minute abandoned (e.g. 67)")
                                        return@Button
                                    }
                                    onSave(
                                        hg,
                                        ag,
                                        true,
                                        min,
                                        false,
                                        false,
                                        parseScorersTextInput(scorersText),
                                        parseCardsTextInput(yellowsText),
                                        parseCardsTextInput(redsText),
                                        motm.trim()
                                    )
                                }
                                MatchOutcomeMode.POSTPONED -> {
                                    onSave(null, null, false, null, true, false, emptyList(), emptyList(), emptyList(), "")
                                }
                                MatchOutcomeMode.NO_RESULT -> {
                                    onSave(null, null, false, null, false, true, emptyList(), emptyList(), emptyList(), "")
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("save_match_record_btn"),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (outcomeMode) {
                                MatchOutcomeMode.ABANDONED -> Color(0xFFD32F2F)
                                MatchOutcomeMode.POSTPONED -> Color(0xFFE65100)
                                MatchOutcomeMode.NO_RESULT -> TurfGreenTertiary
                                MatchOutcomeMode.PLAYED -> TurfGreenPrimary
                            }
                        )
                    ) {
                        Icon(
                            imageVector = IosIcons.Checkmark,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (outcomeMode) {
                                MatchOutcomeMode.PLAYED -> "Save Score"
                                MatchOutcomeMode.ABANDONED -> "Save Abandoned"
                                MatchOutcomeMode.POSTPONED -> "Mark Postponed"
                                MatchOutcomeMode.NO_RESULT -> "Save No Result"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Score (DPC Overrule)?") },
            text = {
                Text(
                    "This will clear the outcome, score, scorers, cards, and MOTM for ${match.homeTeamName} vs ${match.awayTeamName} (Week ${match.week}) and revert it to a pending fixture.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearScore()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Clear & Revert", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun OutcomePillButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        label = "outcomeBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "outcomeContent"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
        label = "outcomeBorder"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 42.dp),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.dp else 0.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TeamScoreStepper(
    teamName: String,
    roleLabel: String,
    scoreText: String,
    onScoreTextChange: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val currentVal = scoreText.toIntOrNull() ?: 0

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = roleLabel,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 0.5.sp
        )
        Text(
            text = teamName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 30.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = { if (currentVal > 0) onScoreTextChange((currentVal - 1).toString()) },
                enabled = currentVal > 0,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("${testTagPrefix}_minus")
            ) {
                Icon(
                    imageVector = IosIcons.MinusCircle,
                    contentDescription = "Decrease $teamName score",
                    tint = if (currentVal > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.size(width = 48.dp, height = 44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = scoreText,
                        onValueChange = onScoreTextChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("${testTagPrefix}_input")
                    )
                }
            }

            IconButton(
                onClick = { onScoreTextChange((currentVal + 1).toString()) },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("${testTagPrefix}_plus")
            ) {
                Icon(
                    imageVector = IosIcons.PlusCircle,
                    contentDescription = "Increase $teamName score",
                    tint = TurfGreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
