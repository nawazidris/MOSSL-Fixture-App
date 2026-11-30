package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchConverters
import com.example.data.MatchEntity
import com.example.data.RefereeEntity
import com.example.data.hasLoggedOutcome
import com.example.data.isAwaitingPlay
import com.example.data.isStandardResult
import com.example.DEFAULT_SEASON_NAME
import com.example.exportFixturesToCsv
import com.example.formatDate
import com.example.formatSingleFixtureShareMessage
import com.example.shareTextToApps
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.IosSectionHeader
import com.example.ui.components.IosSegmentedControl
import com.example.ui.icons.IosIcons
import com.example.ui.theme.TurfGreenPrimary
import com.example.ui.theme.TurfGreenTertiary

/**
 * Combined iOS-styled Fixtures & Results screen so users can view scheduled fixtures,
 * live/completed results, assign officials, export CSVs, and log match scores in one place.
 */
@Composable
fun MatchesView(
    matches: List<MatchEntity>,
    referees: List<RefereeEntity>,
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME,
    initialFilter: String = "all", // "all", "fixtures", "results"
    onSelectWeek: (Int) -> Unit,
    onAssignRefClick: (MatchEntity) -> Unit,
    onResultClick: (MatchEntity) -> Unit,
    onMatchClick: (MatchEntity) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var subFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var weekDropdownExpanded by remember { mutableStateOf(false) }

    val activeWeekMatches = remember(matches, currentWeek) {
        matches.filter { it.week == currentWeek }
    }
    val unplayedWeekMatches = remember(activeWeekMatches) {
        activeWeekMatches.filter { it.isAwaitingPlay }
    }
    val playedWeekMatches = remember(activeWeekMatches) {
        activeWeekMatches.filter { it.hasLoggedOutcome }
    }
    val recentSeasonResults = remember(matches) {
        matches
            .filter { it.hasLoggedOutcome }
            .sortedWith(compareByDescending<MatchEntity> { it.week }.thenBy { it.id })
    }

    val displayedMatches = when (subFilter) {
        "fixtures" -> unplayedWeekMatches
        "results" -> playedWeekMatches
        else -> activeWeekMatches
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // iOS Week Navigation & Segmented Filter Header
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Week Picker Row
                IosGroupedCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                onClick = { weekDropdownExpanded = true },
                                shape = RoundedCornerShape(11.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    0.75.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.testTag("week_dropdown_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "MATCHWEEK",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.6.sp
                                        )
                                        Text(
                                            text = if (matches.isEmpty()) "Week 0 of 38" else "Week $currentWeek of 38",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Icon(
                                        imageVector = IosIcons.ChevronDown,
                                        contentDescription = "Select Week",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = weekDropdownExpanded,
                                onDismissRequest = { weekDropdownExpanded = false },
                                modifier = Modifier
                                    .heightIn(max = 340.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                (1..38).forEach { wkNum ->
                                    val isSelected = wkNum == currentWeek
                                    val wkMatches = matches.filter { it.week == wkNum }
                                    val playedCount = wkMatches.count { it.hasLoggedOutcome }
                                    val totalCount = wkMatches.size

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Week $wkNum",
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                when {
                                                    isSelected -> Text(
                                                        text = "Current",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    totalCount > 0 && playedCount == totalCount -> Text(
                                                        text = "Logged",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TurfGreenPrimary
                                                    )
                                                    playedCount > 0 -> Text(
                                                        text = "$playedCount/$totalCount",
                                                        fontSize = 10.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            onSelectWeek(wkNum)
                                            weekDropdownExpanded = false
                                        },
                                        leadingIcon = if (isSelected) {
                                            {
                                                Icon(
                                                    imageVector = IosIcons.Checkmark,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null
                                    )
                                }
                            }
                        }

                        // Previous / Next Week iOS Chevron Pills
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { if (currentWeek > 1) onSelectWeek(currentWeek - 1) },
                                enabled = currentWeek > 1 && matches.isNotEmpty(),
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), CircleShape)
                                    .testTag("prev_week_button")
                            ) {
                                Icon(
                                    imageVector = IosIcons.ChevronLeft,
                                    contentDescription = "Previous Week",
                                    tint = if (currentWeek > 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (currentWeek < 38) onSelectWeek(currentWeek + 1) },
                                enabled = currentWeek < 38 && matches.isNotEmpty(),
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), CircleShape)
                                    .testTag("next_week_button")
                            ) {
                                Icon(
                                    imageVector = IosIcons.ChevronRight,
                                    contentDescription = "Next Week",
                                    tint = if (currentWeek < 38) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Segmented Control: All | Fixtures | Results
                IosSegmentedControl(
                    options = listOf(
                        "all" to "All (${activeWeekMatches.size})",
                        "fixtures" to "Fixtures (${unplayedWeekMatches.size})",
                        "results" to "Results (${playedWeekMatches.size})"
                    ),
                    selectedOption = subFilter,
                    onOptionSelected = { subFilter = it }
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

        // Scrollable Match Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (matches.isEmpty()) {
                IosGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = IosIcons.CalendarOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No schedule loaded yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Add 20 clubs and compile fixtures under More → Teams.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Matchday Summary & CSV Export Strip
                val matchDate = activeWeekMatches.firstOrNull()?.dateStr ?: ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Week $currentWeek • ${formatDate(matchDate)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${playedWeekMatches.size} of ${activeWeekMatches.size} completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = {
                                exportFixturesToCsv(
                                    context,
                                    activeWeekMatches,
                                    referees,
                                    "MOSSL Week $currentWeek Fixtures",
                                    "MOSSL_Week_${currentWeek}_Fixtures.csv"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.testTag("export_week_csv")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = IosIcons.DocText,
                                    contentDescription = "Export Week CSV",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Wk $currentWeek CSV",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                exportFixturesToCsv(
                                    context,
                                    matches,
                                    referees,
                                    "MOSSL Full Season Fixtures",
                                    "MOSSL_Full_Season_Fixtures.csv"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("export_season_csv")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = IosIcons.ShareIos,
                                    contentDescription = "Export Season CSV",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Season",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Active Week Match Cards
                if (displayedMatches.isEmpty()) {
                    IosGroupedCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (subFilter == "fixtures") IosIcons.Checkmark else IosIcons.CalendarOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = if (subFilter == "fixtures") {
                                    "All Week $currentWeek matches have been played"
                                } else {
                                    "No results logged for Week $currentWeek yet"
                                },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(onClick = { subFilter = "all" }) {
                                Text("Show All Week $currentWeek Matches")
                            }
                        }
                    }
                } else {
                    displayedMatches.forEach { m ->
                        val assignedOfficial = referees.find { it.id == m.refereeId }?.name
                        UnifiedMatchCard(
                            match = m,
                            assignedOfficial = assignedOfficial,
                            onMatchClick = { onMatchClick(m) },
                            onAssignRefClick = { onAssignRefClick(m) },
                            onResultClick = { onResultClick(m) },
                            onShareClick = {
                                val msg = formatSingleFixtureShareMessage(
                                    m = m,
                                    refName = assignedOfficial,
                                    seasonName = seasonName
                                )
                                clipboard.setText(AnnotatedString(msg))
                                shareTextToApps(context, msg, "Share Fixture / Result")
                            }
                        )
                    }
                }

                // When viewing Results (or All when helpful), show recent league results feed below
                if (subFilter == "results" && recentSeasonResults.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    IosSectionHeader(
                        title = "Recent Season Results",
                        trailing = "${recentSeasonResults.size} Played"
                    )
                    recentSeasonResults.take(15).forEach { m ->
                        IosGroupedCard(
                            onClick = { onMatchClick(m) },
                            modifier = Modifier.testTag("recent_result_${m.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Week ${m.week} • ${formatDate(m.dateStr)}",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${m.homeTeamName} vs ${m.awayTeamName}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = m.venue,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        m.isAbandoned -> Color.Red.copy(alpha = 0.14f)
                                        m.isPostponed -> Color(0xFFE65100).copy(alpha = 0.14f)
                                        m.isNoResult -> TurfGreenTertiary.copy(alpha = 0.16f)
                                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    },
                                    border = BorderStroke(
                                        0.5.dp,
                                        when {
                                            m.isAbandoned -> Color.Red.copy(alpha = 0.4f)
                                            m.isPostponed -> Color(0xFFE65100).copy(alpha = 0.45f)
                                            m.isNoResult -> TurfGreenTertiary.copy(alpha = 0.45f)
                                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                        }
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            m.isAbandoned -> buildString {
                                                append("ABD")
                                                if (m.hGoals != null && m.aGoals != null) append(" ${m.hGoals}-${m.aGoals}")
                                                if (m.abandonedMinute != null) append(" (${m.abandonedMinute}')")
                                            }
                                            m.isPostponed -> "PPD"
                                            m.isNoResult -> "N/R"
                                            else -> "${m.hGoals} - ${m.aGoals}"
                                        },
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = when {
                                            m.isAbandoned -> Color.Red
                                            m.isPostponed -> Color(0xFFE65100)
                                            m.isNoResult -> TurfGreenTertiary
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun UnifiedMatchCard(
    match: MatchEntity,
    assignedOfficial: String?,
    onMatchClick: () -> Unit,
    onAssignRefClick: () -> Unit,
    onResultClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val isPlayed = match.hasLoggedOutcome
    val scorers = remember(match.scorersRaw) { MatchConverters.stringToScorers(match.scorersRaw) }

    IosGroupedCard(
        onClick = onMatchClick,
        modifier = Modifier.testTag("match_card_${match.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Meta Strip: Status + Match ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        match.isAbandoned -> Color.Red.copy(alpha = 0.14f)
                        match.isPostponed -> Color(0xFFE65100).copy(alpha = 0.14f)
                        match.isNoResult -> TurfGreenTertiary.copy(alpha = 0.16f)
                        match.isStandardResult -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    }
                ) {
                    Text(
                        text = when {
                            match.isAbandoned -> if (match.abandonedMinute != null) "ABANDONED • ${match.abandonedMinute}'" else "ABANDONED"
                            match.isPostponed -> "POSTPONED"
                            match.isNoResult -> "NO RESULT • 0 PTS"
                            match.isStandardResult -> "FULL TIME"
                            else -> "FIXTURE • 3:00 PM"
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            match.isAbandoned -> Color.Red
                            match.isPostponed -> Color(0xFFE65100)
                            match.isNoResult -> TurfGreenTertiary
                            match.isStandardResult -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = "#" + String.format("%03d", match.id),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
            }

            // Teams & Score / VS Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(5f)) {
                    Text(
                        text = match.homeTeamName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Home",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(2.4f)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            match.isAbandoned -> Color.Red.copy(alpha = 0.14f)
                            match.isPostponed -> Color(0xFFE65100).copy(alpha = 0.14f)
                            match.isNoResult -> TurfGreenTertiary.copy(alpha = 0.15f)
                            match.isStandardResult -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        },
                        border = BorderStroke(
                            0.75.dp,
                            when {
                                match.isAbandoned -> Color.Red.copy(alpha = 0.4f)
                                match.isPostponed -> Color(0xFFE65100).copy(alpha = 0.45f)
                                match.isNoResult -> TurfGreenTertiary.copy(alpha = 0.45f)
                                match.isStandardResult -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            }
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    match.isAbandoned -> if (match.hGoals != null && match.aGoals != null) "${match.hGoals} - ${match.aGoals}" else "ABD"
                                    match.isPostponed -> "PPD"
                                    match.isNoResult -> "N/R"
                                    match.isStandardResult -> "${match.hGoals} - ${match.aGoals}"
                                    else -> "VS"
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = if (isPlayed) 13.sp else 11.sp,
                                color = when {
                                    match.isAbandoned -> Color.Red
                                    match.isPostponed -> Color(0xFFE65100)
                                    match.isNoResult -> TurfGreenTertiary
                                    match.isStandardResult -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (match.isAbandoned && match.hGoals != null && match.aGoals != null) {
                                Text(
                                    text = if (match.abandonedMinute != null) "ABD ${match.abandonedMinute}'" else "ABD",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Red
                                )
                            } else if (match.isNoResult) {
                                Text(
                                    text = "0 Pts",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TurfGreenTertiary
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(5f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = match.awayTeamName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Away",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }
            }

            // Inline Scorers / MOTM preview when available
            if (isPlayed && (scorers.isNotEmpty() || match.motm.isNotBlank())) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (scorers.isNotEmpty()) {
                        val summary = scorers.joinToString(", ") { s ->
                            val min = if (s.minute.isNotBlank()) " ${s.minute}'" else ""
                            "${s.name}$min"
                        }
                        Text(
                            text = "Goals: $summary",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (match.motm.isNotBlank()) {
                        Text(
                            text = "MOTM: ${match.motm}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
            )

            // Venue & Referee Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = IosIcons.MapPin,
                        contentDescription = "Venue",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = match.venue,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = IosIcons.PersonBadge,
                        contentDescription = "Referee",
                        tint = if (assignedOfficial != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = assignedOfficial ?: "No Ref",
                        fontSize = 11.sp,
                        fontWeight = if (assignedOfficial != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (assignedOfficial != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // iOS Compact Action Row: Official | Log/Edit Score | Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onAssignRefClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = IosIcons.PersonBadge,
                        contentDescription = "Assign Official",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Official", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }

                Button(
                    onClick = onResultClick,
                    modifier = Modifier
                        .weight(1.15f)
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlayed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                        contentColor = if (isPlayed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = if (isPlayed) IosIcons.Pencil else IosIcons.SoccerBall,
                        contentDescription = if (isPlayed) "Edit Score" else "Log Score",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPlayed) "Edit Score" else "Log Score",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                FilledTonalButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = IosIcons.ShareIos,
                        contentDescription = "Share Match",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}
