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
import com.example.data.isAwayWalkoverDefault
import com.example.data.isAwaitingPlay
import com.example.data.isHomeWalkoverDefault
import com.example.data.isStandardResult
import com.example.data.walkoverDefaultingTeamName
import com.example.DEFAULT_SEASON_NAME
import com.example.exportFixturesToCsv
import com.example.formatDate
import com.example.formatSingleFixtureShareMessage
import com.example.shareTextToApps
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.IosSectionHeader
import com.example.ui.components.IosSegmentedControl
import com.example.ui.icons.IosIcons
import com.example.ui.theme.MosslThemeColors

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
    var searchQuery by remember { mutableStateOf("") }
    var selectedClub by remember { mutableStateOf("ALL") }
    var clubDropdownExpanded by remember { mutableStateOf(false) }

    val clubNames = remember(matches) {
        val set = sortedSetOf<String>()
        matches.forEach {
            if (it.homeTeamName.isNotBlank()) set.add(it.homeTeamName)
            if (it.awayTeamName.isNotBlank()) set.add(it.awayTeamName)
        }
        listOf("ALL") + set.toList()
    }

    val isFullSeasonClubFilter = selectedClub != "ALL" || searchQuery.isNotBlank()

    val activeWeekMatches = remember(matches, currentWeek) {
        matches.filter { it.week == currentWeek }
    }
    val seasonFilteredMatches = remember(matches, selectedClub, searchQuery) {
        val q = searchQuery.trim().lowercase()
        matches.filter { m ->
            val clubMatches = selectedClub == "ALL" ||
                m.homeTeamName.equals(selectedClub, ignoreCase = true) ||
                m.awayTeamName.equals(selectedClub, ignoreCase = true)
            val queryMatches = q.isBlank() ||
                m.homeTeamName.lowercase().contains(q) ||
                m.awayTeamName.lowercase().contains(q) ||
                m.venue.lowercase().contains(q) ||
                "wk ${m.week}".contains(q) ||
                "week ${m.week}".contains(q)
            clubMatches && queryMatches
        }.sortedWith(compareBy({ it.week }, { it.dateStr }, { it.id }))
    }

    val scopedBaseMatches = if (isFullSeasonClubFilter) seasonFilteredMatches else activeWeekMatches
    val unplayedWeekMatches = remember(scopedBaseMatches) {
        scopedBaseMatches.filter { it.isAwaitingPlay }
    }
    val playedWeekMatches = remember(scopedBaseMatches) {
        scopedBaseMatches.filter { it.hasLoggedOutcome }
    }
    val recentSeasonResults = remember(matches) {
        matches
            .filter { it.hasLoggedOutcome }
            .sortedWith(compareByDescending<MatchEntity> { it.week }.thenBy { it.id })
    }

    val displayedMatches = when (subFilter) {
        "fixtures" -> unplayedWeekMatches
        "results" -> playedWeekMatches
        else -> scopedBaseMatches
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
                                                        color = MaterialTheme.colorScheme.primary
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

                // Club Search Bar + Quick Club Selector (Full-Season View Weeks 1-38)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search club, ground, or wk...",
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = IosIcons.Search,
                                contentDescription = "Search Matches",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = IosIcons.XMark,
                                        contentDescription = "Clear Search",
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("matches_search_input")
                    )

                    Box {
                        Surface(
                            onClick = { clubDropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedClub != "ALL") {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                0.75.dp,
                                if (selectedClub != "ALL") MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("matches_club_filter_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (selectedClub == "ALL") "All Clubs" else selectedClub,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedClub != "ALL") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 96.dp)
                                )
                                Icon(
                                    imageVector = IosIcons.ChevronDown,
                                    contentDescription = "Select Club",
                                    tint = if (selectedClub != "ALL") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = clubDropdownExpanded,
                            onDismissRequest = { clubDropdownExpanded = false },
                            modifier = Modifier.heightIn(max = 320.dp)
                        ) {
                            clubNames.forEach { club ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (club == "ALL") "All Clubs (By Week)" else club,
                                            fontWeight = if (club == selectedClub) FontWeight.Bold else FontWeight.Normal,
                                            color = if (club == selectedClub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        selectedClub = club
                                        clubDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Segmented Control: All | Fixtures | Results
                IosSegmentedControl(
                    options = listOf(
                        "all" to "All (${scopedBaseMatches.size})",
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
                val matchDate = scopedBaseMatches.firstOrNull()?.dateStr ?: ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFullSeasonClubFilter) {
                                val targetLabel = if (selectedClub != "ALL") selectedClub else "\"${searchQuery.trim()}\""
                                "Full Season • $targetLabel (Wk 1–38)"
                            } else {
                                "Week $currentWeek • ${formatDate(matchDate)}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${playedWeekMatches.size} of ${scopedBaseMatches.size} completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isFullSeasonClubFilter) {
                                Surface(
                                    onClick = {
                                        selectedClub = "ALL"
                                        searchQuery = ""
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "Reset to Wk $currentWeek",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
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
                                text = when {
                                    isFullSeasonClubFilter -> "No matching season fixtures found"
                                    subFilter == "fixtures" -> "All Week $currentWeek matches have been played"
                                    else -> "No results logged for Week $currentWeek yet"
                                },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = {
                                    if (isFullSeasonClubFilter && subFilter != "all") {
                                        subFilter = "all"
                                    } else if (isFullSeasonClubFilter) {
                                        selectedClub = "ALL"
                                        searchQuery = ""
                                    } else {
                                        subFilter = "all"
                                    }
                                }
                            ) {
                                Text(
                                    if (isFullSeasonClubFilter) "Show All Matches" else "Show All Week $currentWeek Matches"
                                )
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
                        val abandonedColor = MosslThemeColors.abandoned()
                        val postponedColor = MosslThemeColors.postponed()
                        val noResultColor = MosslThemeColors.noResult()
                        val walkoverColor = MosslThemeColors.walkover()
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
                                        m.isAbandoned -> abandonedColor.copy(alpha = 0.14f)
                                        m.isPostponed -> postponedColor.copy(alpha = 0.14f)
                                        m.isNoResult -> noResultColor.copy(alpha = 0.16f)
                                        m.isWalkover -> walkoverColor.copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    },
                                    border = BorderStroke(
                                        0.5.dp,
                                        when {
                                            m.isAbandoned -> abandonedColor.copy(alpha = 0.45f)
                                            m.isPostponed -> postponedColor.copy(alpha = 0.45f)
                                            m.isNoResult -> noResultColor.copy(alpha = 0.45f)
                                            m.isWalkover -> walkoverColor.copy(alpha = 0.45f)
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
                                            m.isWalkover -> "W/O ${m.hGoals ?: 0}-${m.aGoals ?: 0}"
                                            else -> "${m.hGoals} - ${m.aGoals}"
                                        },
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = when {
                                            m.isAbandoned -> abandonedColor
                                            m.isPostponed -> postponedColor
                                            m.isNoResult -> noResultColor
                                            m.isWalkover -> walkoverColor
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
    val abandonedColor = MosslThemeColors.abandoned()
    val postponedColor = MosslThemeColors.postponed()
    val noResultColor = MosslThemeColors.noResult()
    val walkoverColor = MosslThemeColors.walkover()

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
                        match.isAbandoned -> abandonedColor.copy(alpha = 0.14f)
                        match.isPostponed -> postponedColor.copy(alpha = 0.14f)
                        match.isNoResult -> noResultColor.copy(alpha = 0.16f)
                        match.isWalkover -> walkoverColor.copy(alpha = 0.14f)
                        match.isStandardResult -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    }
                ) {
                    Text(
                        text = when {
                            match.isAbandoned -> if (match.abandonedMinute != null) "ABANDONED • ${match.abandonedMinute}'" else "ABANDONED"
                            match.isPostponed -> "POSTPONED"
                            match.isNoResult -> "NO RESULT • 0 PTS"
                            match.isWalkover -> "WALKOVER • 3 PTS"
                            match.isStandardResult -> "FULL TIME"
                            else -> "FIXTURE • 3:00 PM"
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            match.isAbandoned -> abandonedColor
                            match.isPostponed -> postponedColor
                            match.isNoResult -> noResultColor
                            match.isWalkover -> walkoverColor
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
                Column(modifier = Modifier.weight(5f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = match.homeTeamName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (match.isHomeWalkoverDefault) {
                        Surface(
                            shape = CircleShape,
                            color = walkoverColor.copy(alpha = 0.14f),
                            border = BorderStroke(0.5.dp, walkoverColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "WALKOVER • Did not fulfil",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = walkoverColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (match.isWalkover) "Home • +3 pts" else "Home",
                            fontSize = 10.5.sp,
                            color = if (match.isWalkover) walkoverColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            fontWeight = if (match.isWalkover) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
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
                            match.isAbandoned -> abandonedColor.copy(alpha = 0.14f)
                            match.isPostponed -> postponedColor.copy(alpha = 0.14f)
                            match.isNoResult -> noResultColor.copy(alpha = 0.15f)
                            match.isWalkover -> walkoverColor.copy(alpha = 0.14f)
                            match.isStandardResult -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        },
                        border = BorderStroke(
                            0.75.dp,
                            when {
                                match.isAbandoned -> abandonedColor.copy(alpha = 0.45f)
                                match.isPostponed -> postponedColor.copy(alpha = 0.45f)
                                match.isNoResult -> noResultColor.copy(alpha = 0.45f)
                                match.isWalkover -> walkoverColor.copy(alpha = 0.45f)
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
                                    match.isWalkover -> "${match.hGoals ?: 0} - ${match.aGoals ?: 0}"
                                    match.isStandardResult -> "${match.hGoals} - ${match.aGoals}"
                                    else -> "VS"
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = if (isPlayed) 13.sp else 11.sp,
                                color = when {
                                    match.isAbandoned -> abandonedColor
                                    match.isPostponed -> postponedColor
                                    match.isNoResult -> noResultColor
                                    match.isWalkover -> walkoverColor
                                    match.isStandardResult -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (match.isAbandoned && match.hGoals != null && match.aGoals != null) {
                                Text(
                                    text = if (match.abandonedMinute != null) "ABD ${match.abandonedMinute}'" else "ABD",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = abandonedColor
                                )
                            } else if (match.isNoResult) {
                                Text(
                                    text = "0 Pts",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = noResultColor
                                )
                            } else if (match.isWalkover) {
                                Text(
                                    text = "W/O",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = walkoverColor
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(5f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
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
                    if (match.isAwayWalkoverDefault) {
                        Surface(
                            shape = CircleShape,
                            color = walkoverColor.copy(alpha = 0.14f),
                            border = BorderStroke(0.5.dp, walkoverColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "WALKOVER • Did not fulfil",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = walkoverColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (match.isWalkover) "Away • +3 pts" else "Away",
                            fontSize = 10.5.sp,
                            color = if (match.isWalkover) walkoverColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            fontWeight = if (match.isWalkover) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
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
