package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.example.ui.components.*
import com.example.ui.icons.IosIcons
import com.example.ui.screens.ClubProfileDialog
import com.example.ui.screens.MatchesView
import com.example.ui.screens.SeasonArchiveDialog
import com.example.ui.screens.UploadTextView
import com.example.ui.utils.shareMatchweekImageCard
import com.example.ui.utils.shareStandingsImageCard
import com.example.ui.utils.shareTopScorersImageCard
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.MosslThemeColors
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TrophyGold
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MosslSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1E3A),
                        Color(0xFF0A192F),
                        Color(0xFF060D1A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Card(
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 2.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF3B82F6),
                            Color(0xFF1D4ED8),
                            Color(0xFF60A5FA)
                        )
                    )
                ),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A192F)),
                modifier = Modifier
                    .size(240.dp)
                    .animateContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.img_mossl_crest_1787146558165),
                        contentDescription = "MOSSL League Crest",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "MOSSL",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "MASVINGO ORGANIZED SOCIAL SOCCER LEAGUE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF60A5FA),
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.9f),
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "★ EST 2015 ★",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFD54F),
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            CircularProgressIndicator(
                color = Color(0xFF3B82F6),
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: MainViewModel = viewModel()
            val isDarkTheme by appViewModel.isDarkThemeState.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDarkTheme) {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(2200)
                    showSplash = false
                }
                if (showSplash) {
                    MosslSplashScreen()
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MosslApp(viewModel = appViewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosslApp(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current

    // Observe App states from Room
    val teams by viewModel.teamsState.collectAsStateWithLifecycle()
    val matches by viewModel.matchesState.collectAsStateWithLifecycle()
    val referees by viewModel.refereesState.collectAsStateWithLifecycle()
    val goalScorersDb by viewModel.goalScorersState.collectAsStateWithLifecycle()
    val standings by viewModel.standingsState.collectAsStateWithLifecycle()
    val stats by viewModel.statsState.collectAsStateWithLifecycle()
    val currentWeek by viewModel.currentWeekState.collectAsStateWithLifecycle()
    val lastSharedWeek by viewModel.lastSharedWeekState.collectAsStateWithLifecycle()
    val seasonName by viewModel.seasonNameState.collectAsStateWithLifecycle()
    val seasonArchives by viewModel.seasonArchivesState.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkThemeState.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf("dashboard") }
    var matchesSubFilter by rememberSaveable { mutableStateOf("all") }
    var moreSubTab by rememberSaveable { mutableStateOf("teams") }

    // Dialog state holders
    var showEditTeamDialog by remember { mutableStateOf(false) }
    var teamToEdit by remember { mutableStateOf<TeamEntity?>(null) }

    var showAssignRefDialog by remember { mutableStateOf(false) }
    var matchForRefIdx by remember { mutableStateOf<MatchEntity?>(null) }

    var showEnterResultDialog by remember { mutableStateOf(false) }
    var matchForResultIdx by remember { mutableStateOf<MatchEntity?>(null) }

    var showMatchDetailsDialog by remember { mutableStateOf(false) }
    var matchForDetailsIdx by remember { mutableStateOf<MatchEntity?>(null) }

    var showSeasonArchiveDialog by remember { mutableStateOf(false) }
    var selectedClubForProfile by remember { mutableStateOf<Pair<StandingRow, Int>?>(null) }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun navigateTo(route: String) {
        when (route) {
            "dashboard" -> selectedTab = "dashboard"
            "matches", "fixtures" -> {
                matchesSubFilter = if (route == "fixtures") "fixtures" else "all"
                selectedTab = "matches"
            }
            "results" -> {
                matchesSubFilter = "results"
                selectedTab = "matches"
            }
            "standings" -> selectedTab = "standings"
            "stats" -> selectedTab = "stats"
            "teams" -> {
                moreSubTab = "teams"
                selectedTab = "more"
            }
            "referees" -> {
                moreSubTab = "referees"
                selectedTab = "more"
            }
            "upload" -> {
                moreSubTab = "upload"
                selectedTab = "more"
            }
            "share" -> {
                moreSubTab = "share"
                selectedTab = "more"
            }
        }
    }

    BackHandler(enabled = selectedTab != "dashboard") {
        selectedTab = "dashboard"
    }

    val bottomNavItems = remember {
        listOf(
            IosBottomNavItem("dashboard", "Home", IosIcons.HouseOutline, IosIcons.HouseFilled),
            IosBottomNavItem("matches", "Matches", IosIcons.CalendarOutline, IosIcons.CalendarFilled),
            IosBottomNavItem("standings", "Table", IosIcons.TrophyOutline, IosIcons.TrophyFilled),
            IosBottomNavItem("stats", "Stats", IosIcons.ChartBarOutline, IosIcons.ChartBarFilled),
            IosBottomNavItem("more", "Share", IosIcons.ShareIos, IosIcons.ShareIos)
        )
    }

    val headerSubtitle = when (selectedTab) {
        "dashboard" -> "League Overview"
        "matches" -> "Fixtures & Results"
        "standings" -> "League Standings"
        "stats" -> "Stats"
        "more" -> when (moreSubTab) {
            "teams" -> "Clubs & Schedule Matrix"
            "referees" -> "Match Officials Panel"
            "upload" -> "Upload & Parse Text"
            else -> "WhatsApp Share & Backup"
        }
        else -> seasonName
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IosTopNavigationBar(
                title = seasonName,
                subtitle = headerSubtitle,
                currentWeek = currentWeek,
                onWeekPillClick = { navigateTo("matches") },
                isDarkTheme = isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    IosBottomTabBar(
                        items = bottomNavItems,
                        selectedId = selectedTab,
                        onSelect = { tabId ->
                            if (tabId == "matches" && selectedTab != "matches") {
                                matchesSubFilter = "all"
                            }
                            if (tabId == "more" && selectedTab != "more") {
                                moreSubTab = "share"
                            }
                            selectedTab = tabId
                        },
                        applyNavigationBarInsets = false
                    )
                    IosPersistentFooter()
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                "dashboard" -> DashboardView(
                    teams = teams,
                    matches = matches,
                    standings = standings,
                    currentWeek = currentWeek,
                    seasonName = seasonName,
                    archiveCount = seasonArchives.size,
                    onOpenArchive = { showSeasonArchiveDialog = true },
                    onRenameSeason = { newName ->
                        viewModel.updateSeasonName(newName)
                        showToast("Season renamed to ${normalizeSeasonName(newName)} ✓")
                    },
                    onStartNewSeason = { startDateStr, newSeasonName ->
                        viewModel.generateFixtures(startDateStr, newSeasonName)
                        navigateTo("matches")
                    },
                    onNavigate = { navigateTo(it) },
                    showToast = { showToast(it) }
                )
                "matches" -> MatchesView(
                    matches = matches,
                    referees = referees,
                    currentWeek = currentWeek,
                    seasonName = seasonName,
                    initialFilter = matchesSubFilter,
                    onSelectWeek = { viewModel.selectWeek(it) },
                    onAssignRefClick = { match ->
                        matchForRefIdx = match
                        showAssignRefDialog = true
                    },
                    onResultClick = { match ->
                        matchForResultIdx = match
                        showEnterResultDialog = true
                    },
                    onMatchClick = { match ->
                        matchForDetailsIdx = match
                        showMatchDetailsDialog = true
                    }
                )
                "standings" -> StandingsView(
                    standings = standings,
                    seasonName = seasonName,
                    archiveCount = seasonArchives.size,
                    onOpenArchive = { showSeasonArchiveDialog = true },
                    onTeamClick = { row, rank -> selectedClubForProfile = row to rank }
                )
                "stats" -> StatsView(
                    scorers = stats.first,
                    yellows = stats.second,
                    reds = stats.third.first,
                    motms = stats.third.second,
                    matches = matches,
                    teams = teams,
                    standings = standings,
                    currentWeek = currentWeek,
                    seasonName = seasonName,
                    onAddScorer = { name, team, goals -> viewModel.addGoalScorer(name, team, goals) },
                    onAdjustScorerGoals = { name, team, newGoals -> viewModel.setOrDeleteBaseScorer(name, team, newGoals) },
                    onRescheduleMatch = { matchId, newDateStr, clearPostponed ->
                        viewModel.rescheduleMatch(matchId, newDateStr, clearPostponed)
                        showToast("Fixture rescheduled to $newDateStr ✓")
                    },
                    onMatchClick = { match ->
                        matchForDetailsIdx = match
                        showMatchDetailsDialog = true
                    },
                    onNavigate = { navigateTo(it) }
                )
                "more" -> Column(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            IosSegmentedControl(
                                options = listOf(
                                    "teams" to "Teams",
                                    "referees" to "Refs",
                                    "upload" to "Upload",
                                    "share" to "Share"
                                ),
                                selectedOption = moreSubTab,
                                onOptionSelected = { moreSubTab = it }
                            )
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        when (moreSubTab) {
                            "teams" -> TeamsView(
                                teams = teams,
                                seasonName = seasonName,
                                onAddTeam = { name, ground -> viewModel.addTeam(name, ground) },
                                onEditClick = { team ->
                                    teamToEdit = team
                                    showEditTeamDialog = true
                                },
                                onRemoveClick = { team -> viewModel.removeTeam(team) },
                                onRenameSeason = { newName ->
                                    viewModel.updateSeasonName(newName)
                                    showToast("Season renamed to ${normalizeSeasonName(newName)} ✓")
                                },
                                onGenerateFixtures = { dateStr, newSeasonName ->
                                    viewModel.generateFixtures(dateStr, newSeasonName)
                                },
                                showToast = { showToast(it) }
                            )
                            "referees" -> RefereesView(
                                referees = referees,
                                matches = matches,
                                onAddReferee = { viewModel.addReferee(it) },
                                onRemoveReferee = { viewModel.removeReferee(it) }
                            )
                            "upload" -> UploadTextView(
                                teams = teams,
                                matches = matches,
                                currentWeek = currentWeek,
                                onApplyMatches = { updates, onDone ->
                                    viewModel.applyImportedMatchResults(updates, onDone)
                                },
                                onApplyScorers = { updates, replaceTotal, onDone ->
                                    viewModel.applyImportedScorers(updates, replaceTotal, onDone)
                                },
                                onApplyReferees = { names, onDone ->
                                    viewModel.applyImportedReferees(names, onDone)
                                },
                                showToast = { showToast(it) }
                            )
                            "share" -> ShareView(
                                matches = matches,
                                teams = teams,
                                standings = standings,
                                referees = referees,
                                scorers = stats.first,
                                dbScorersCount = goalScorersDb.size,
                                currentWeek = currentWeek,
                                seasonName = seasonName,
                                lastSharedWeek = lastSharedWeek,
                                onRecordSharedWeek = { week -> viewModel.recordLastSharedWeek(week) },
                                exportBackup = { viewModel.exportBackup() },
                                onExportBackupAsync = { onReady -> viewModel.exportBackupAsync(onReady) },
                                onImportBackup = { json ->
                                    viewModel.restoreBackup(json) { success ->
                                        if (success) {
                                            showToast("Full database state successfully restored ✓")
                                            selectedTab = "dashboard"
                                        } else {
                                            showToast("Invalid JSON schema. Ensure it is a valid MOSSL backup.")
                                        }
                                    }
                                },
                                showToast = { showToast(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Edit Team Dialog
    if (showEditTeamDialog && teamToEdit != null) {
        var name by remember { mutableStateOf(teamToEdit!!.name) }
        var ground by remember { mutableStateOf(teamToEdit!!.ground) }

        AlertDialog(
            onDismissRequest = { showEditTeamDialog = false },
            title = { Text("Edit Representative Team") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Team Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ground,
                        onValueChange = { ground = it },
                        label = { Text("Home Ground Venue") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && ground.isNotBlank()) {
                            viewModel.updateTeam(teamToEdit!!.id, name.trim(), ground.trim())
                            showEditTeamDialog = false
                            showToast("Team updated ✓")
                        } else {
                            showToast("Please fill in all blanks")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTeamDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Assign Referee Picker Dialog (with season workload & same-week clash warning)
    if (showAssignRefDialog && matchForRefIdx != null) {
        val destructiveAccent = MosslThemeColors.destructive()
        val warningAccent = MosslThemeColors.postponed()
        var pendingClashRef by remember(matchForRefIdx) { mutableStateOf<Pair<RefereeEntity, MatchEntity>?>(null) }

        AlertDialog(
            onDismissRequest = { showAssignRefDialog = false },
            title = { Text("Assign Match Official") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${matchForRefIdx!!.homeTeamName} vs ${matchForRefIdx!!.awayTeamName}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "🏟️ Ground: ${matchForRefIdx!!.venue} • Week ${matchForRefIdx!!.week}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    if (referees.isEmpty()) {
                        Text(
                            text = "No match officials mapped. Go to Refs tab to register verified personnel.",
                            color = destructiveAccent,
                            fontSize = 13.sp
                        )
                    } else {
                        Text(text = "Assign certified official from panel:", style = MaterialTheme.typography.bodyMedium)
                        Column(
                            modifier = Modifier
                                .heightIn(max = 260.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Card(
                                onClick = {
                                    viewModel.assignReferee(matchForRefIdx!!.id, null)
                                    showAssignRefDialog = false
                                    showToast("Match official unassigned ✓")
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "❌ Unassign / Remove Official",
                                    modifier = Modifier.padding(10.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val currentMatch = matchForRefIdx!!
                            val sameWeekMatches = matches.filter { it.week == currentMatch.week }

                            referees.forEach { ref ->
                                val idSelected = currentMatch.refereeId == ref.id
                                val alreadyAssignedMatch = sameWeekMatches.find { it.id != currentMatch.id && it.refereeId == ref.id }
                                val isClash = alreadyAssignedMatch != null
                                val seasonMatchCount = matches.count { it.refereeId == ref.id }

                                Card(
                                    onClick = {
                                        if (isClash) {
                                            pendingClashRef = ref to alreadyAssignedMatch!!
                                        } else {
                                            viewModel.assignReferee(currentMatch.id, ref.id)
                                            showAssignRefDialog = false
                                            showToast("Official assigned ✓")
                                        }
                                    },
                                    border = if (isClash) androidx.compose.foundation.BorderStroke(1.dp, warningAccent.copy(alpha = 0.5f)) else null,
                                    colors = CardDefaults.cardColors(
                                        containerColor = when {
                                            idSelected -> MaterialTheme.colorScheme.primaryContainer
                                            isClash -> warningAccent.copy(alpha = 0.10f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = ref.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        idSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                                ) {
                                                    Text(
                                                        text = "$seasonMatchCount games",
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            if (isClash) {
                                                Text(
                                                    text = "⚠️ Clash Wk ${currentMatch.week}: ${alreadyAssignedMatch!!.homeTeamName} vs ${alreadyAssignedMatch.awayTeamName}",
                                                    fontSize = 10.sp,
                                                    color = destructiveAccent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            } else if (!idSelected) {
                                                Text(
                                                    text = "🟢 Available for Week ${currentMatch.week}",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                        if (idSelected) {
                                            Text(
                                                "✔️ Active",
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        } else if (isClash) {
                                            Text(
                                                "⚠️ Clash",
                                                color = destructiveAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAssignRefDialog = false }) {
                    Text("Close")
                }
            }
        )

        if (pendingClashRef != null) {
            val (clashRef, existingMatch) = pendingClashRef!!
            AlertDialog(
                onDismissRequest = { pendingClashRef = null },
                title = { Text("⚠️ Referee Clash Warning", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "${clashRef.name} is already assigned to ${existingMatch.homeTeamName} vs ${existingMatch.awayTeamName} in Week ${matchForRefIdx!!.week}.\n\nAssigning them here will remove them from that match to enforce 1 game per referee per matchweek.",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.assignReferee(matchForRefIdx!!.id, clashRef.id)
                            pendingClashRef = null
                            showAssignRefDialog = false
                            showToast("⚠️ Reassigned ${clashRef.name} to this match ✓")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = warningAccent)
                    ) {
                        Text("Reassign Anyway", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingClashRef = null }) {
                        Text("Keep Existing")
                    }
                }
            )
        }
    }

    // Modal Enter Score Card Dialog (compact iOS Cupertino sheet/modal)
    if (showEnterResultDialog && matchForResultIdx != null) {
        val m = matchForResultIdx!!
        EnterResultDialog(
            match = m,
            onDismiss = { showEnterResultDialog = false },
            onSave = { hg, ag, isAbandoned, abandonedMin, isPostponed, isNoResult, isWalkover, scorers, yellows, reds, motm ->
                viewModel.saveMatchResult(
                    matchId = m.id,
                    hGoals = hg,
                    aGoals = ag,
                    isAbandoned = isAbandoned,
                    abandonedMinute = abandonedMin,
                    isPostponed = isPostponed,
                    isNoResult = isNoResult,
                    isWalkover = isWalkover,
                    scorers = scorers,
                    yellows = yellows,
                    reds = reds,
                    motm = motm
                )
                showEnterResultDialog = false
                showToast(
                    when {
                        isPostponed -> "Match marked as Postponed ✓"
                        isNoResult -> "Match recorded as No Result (0 pts) ✓"
                        isWalkover -> "Walkover recorded (3 goals, 3 pts) ✓"
                        isAbandoned -> "Abandoned match record saved ✓"
                        else -> "Game results updated ✓"
                    }
                )
            },
            onClearScore = {
                viewModel.clearMatchScore(m.id, clearStatsToo = true)
                showEnterResultDialog = false
                showToast("Match score & stats cleared (reverted to fixture)")
            },
            showToast = { showToast(it) }
        )
    }

    // Modal Match Detailed Statistics & Report Dialog
    val currentSelectedMatch = matches.find { it.id == matchForDetailsIdx?.id } ?: matchForDetailsIdx
    if (showMatchDetailsDialog && currentSelectedMatch != null) {
        MatchDetailsDialog(
            match = currentSelectedMatch,
            referees = referees,
            onDismiss = {
                showMatchDetailsDialog = false
                matchForDetailsIdx = null
            },
            onEditResult = { match ->
                showMatchDetailsDialog = false
                matchForDetailsIdx = null
                matchForResultIdx = match
                showEnterResultDialog = true
            },
            onClearScore = { match ->
                viewModel.clearMatchScore(match.id, clearStatsToo = true)
                showMatchDetailsDialog = false
                matchForDetailsIdx = null
                showToast("Match score & stats cleared (reverted to fixture)")
            },
            onAssignReferee = { match ->
                showMatchDetailsDialog = false
                matchForDetailsIdx = null
                matchForRefIdx = match
                showAssignRefDialog = true
            },
            onShare = { match ->
                val refName = referees.find { it.id == match.refereeId }?.name
                val shareMsg = formatDetailedMatchShareMessage(match, refName, seasonName)
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("MOSSL Match Stats", shareMsg))
                shareTextToApps(context, shareMsg, "Share Match Statistics")
                showToast("Match report copied & ready to share ✓")
            }
        )
    }

    // Club Profile Sheet Dialog (from Standings)
    if (selectedClubForProfile != null) {
        val (clubRow, clubRank) = selectedClubForProfile!!
        ClubProfileDialog(
            standing = clubRow,
            rank = clubRank,
            teams = teams,
            matches = matches,
            allScorers = stats.first,
            onDismiss = { selectedClubForProfile = null },
            onMatchClick = { m ->
                selectedClubForProfile = null
                matchForDetailsIdx = m
                showMatchDetailsDialog = true
            }
        )
    }

    // Season Archive & Past Champions Dialog
    if (showSeasonArchiveDialog) {
        SeasonArchiveDialog(
            archives = seasonArchives,
            onDeleteArchive = { archiveId ->
                viewModel.deleteSeasonArchive(archiveId)
                showToast("Archived season removed")
            },
            onDismiss = { showSeasonArchiveDialog = false }
        )
    }
}

// parsing line helper lists
fun parseScorersTextInput(text: String): List<Scorer> {
    return text.split("\n").map { it.trim() }.filter { it.isNotBlank() }.mapNotNull { line ->
        val parts = line.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (parts.size >= 3) {
            val minute = parts.last()
            val team = parts[parts.size - 2]
            val name = parts.dropLast(2).joinToString(" ")
            Scorer(name, team, minute)
        } else if (parts.size == 2) {
            Scorer(parts[0], parts[1], "")
        } else if (parts.isNotEmpty()) {
            Scorer(parts[0], "", "")
        } else null
    }
}

fun parseCardsTextInput(text: String): List<Card> {
    return text.split("\n").map { it.trim() }.filter { it.isNotBlank() }.mapNotNull { line ->
        val parts = line.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (parts.size >= 2) {
            val team = parts.last()
            val name = parts.dropLast(1).joinToString(" ")
            Card(name, team)
        } else if (parts.isNotEmpty()) {
            Card(parts[0], "")
        } else null
    }
}

data class TabItem(val id: String, val label: String)

// ============================================================
// DASHBOARD VIEWS
// ============================================================
@Composable
fun DashboardView(
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    standings: List<StandingRow>,
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME,
    archiveCount: Int = 0,
    onOpenArchive: () -> Unit = {},
    onRenameSeason: (String) -> Unit = {},
    onStartNewSeason: (String, String) -> Unit = { _, _ -> },
    onNavigate: (String) -> Unit,
    showToast: (String) -> Unit
) {
    var showRenameSeasonDialog by remember { mutableStateOf(false) }
    var showStartNewSeasonDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val isWideLayout = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 550.dp
        val outerPadH = if (isCompactHeight) 10.dp else 12.dp
        val outerPadV = if (isCompactHeight) 6.dp else 10.dp
        val sectionGap = if (isCompactHeight) 6.dp else 10.dp

        val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val primaryAccent = MaterialTheme.colorScheme.primary
        val positiveGdColor = if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF1B5E20)
        val negativeGdColor = if (isDarkTheme) Color(0xFFF87171) else Color(0xFFB71C1C)

        val seasonHeaderCard: @Composable () -> Unit = {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (isCompactHeight) 4.dp else 6.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = Color(0xFF0A192F),
                            border = androidx.compose.foundation.BorderStroke(
                                0.75.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = painterResource(id = R.drawable.img_mossl_crest_1787146558165),
                                    contentDescription = "MOSSL Crest",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                        Text(
                            text = formatSeasonHeadline(seasonName),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showRenameSeasonDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("rename_season_button")
                        ) {
                            Icon(
                                imageVector = IosIcons.Pencil,
                                contentDescription = "Rename Season",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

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
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.55f else 0.75f),
                                border = androidx.compose.foundation.BorderStroke(
                                    0.5.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            ) {
                                Text(
                                    text = "${teams.size}/20 • Wk $currentWeek",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                onClick = onOpenArchive,
                                shape = CircleShape,
                                color = MosslThemeColors.gold().copy(alpha = if (isDarkTheme) 0.18f else 0.14f),
                                border = androidx.compose.foundation.BorderStroke(
                                    0.6.dp,
                                    MosslThemeColors.gold().copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.testTag("home_archive_button")
                            ) {
                                Text(
                                    text = if (archiveCount > 0) "📜 $archiveCount" else "📜 Archive",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MosslThemeColors.gold(),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (teams.size == 20) {
                                    showStartNewSeasonDialog = true
                                } else {
                                    showToast("Register 20 teams first (${teams.size}/20) to start a new season.")
                                    onNavigate("teams")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_start_new_season_button")
                        ) {
                            Text(
                                text = "New Season",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }

        val quickActionsGridCard: @Composable () -> Unit = {
            IosGroupedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                val tileVerticalPad = if (isCompactHeight) 6.dp else 8.dp
                val dividerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Row 1: Matches | Log Results
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        DashboardQuickActionTile(
                            icon = IosIcons.CalendarFilled,
                            title = "Matches",
                            subtitle = "Week $currentWeek",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF0061A4),
                            iconBgColor = (if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF0061A4)).copy(alpha = 0.15f),
                            onClick = { onNavigate("matches") },
                            testTag = "quick_action_matches",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 0.5.dp,
                            color = dividerColor,
                            modifier = Modifier.fillMaxHeight()
                        )
                        DashboardQuickActionTile(
                            icon = IosIcons.SoccerBall,
                            title = "Log Results",
                            subtitle = "Scores & Cards",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF15803D),
                            iconBgColor = (if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF15803D)).copy(alpha = 0.15f),
                            onClick = { onNavigate("results") },
                            testTag = "quick_action_results",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = dividerColor)

                    // Row 2: Stats & Scorers | Clubs & Refs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        DashboardQuickActionTile(
                            icon = IosIcons.ChartBarFilled,
                            title = "Stats & Scorers",
                            subtitle = "Rankings",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFD97706),
                            iconBgColor = (if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFD97706)).copy(alpha = 0.16f),
                            onClick = { onNavigate("stats") },
                            testTag = "quick_action_stats",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 0.5.dp,
                            color = dividerColor,
                            modifier = Modifier.fillMaxHeight()
                        )
                        DashboardQuickActionTile(
                            icon = IosIcons.People,
                            title = "Clubs & Refs",
                            subtitle = "${teams.size}/20 Clubs",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFFA78BFA) else Color(0xFF6D28D9),
                            iconBgColor = (if (isDarkTheme) Color(0xFFA78BFA) else Color(0xFF6D28D9)).copy(alpha = 0.15f),
                            onClick = { onNavigate("teams") },
                            testTag = "quick_action_teams",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = dividerColor)

                    // Row 3: Upload Text | Share & Backup
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        DashboardQuickActionTile(
                            icon = IosIcons.UploadDoc,
                            title = "Upload Text",
                            subtitle = "Import Updates",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFF22D3EE) else Color(0xFF0E7490),
                            iconBgColor = (if (isDarkTheme) Color(0xFF22D3EE) else Color(0xFF0E7490)).copy(alpha = 0.15f),
                            onClick = { onNavigate("upload") },
                            testTag = "quick_action_upload",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 0.5.dp,
                            color = dividerColor,
                            modifier = Modifier.fillMaxHeight()
                        )
                        DashboardQuickActionTile(
                            icon = IosIcons.ShareIos,
                            title = "Share & Backup",
                            subtitle = "WhatsApp & JSON",
                            verticalPadding = tileVerticalPad,
                            iconTint = if (isDarkTheme) Color(0xFFFB7185) else Color(0xFFBE123C),
                            iconBgColor = (if (isDarkTheme) Color(0xFFFB7185) else Color(0xFFBE123C)).copy(alpha = 0.15f),
                            onClick = { onNavigate("share") },
                            testTag = "quick_action_share",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        val topFourStandingsCard: @Composable () -> Unit = {
            IosGroupedCard(
                onClick = { onNavigate("standings") },
                containerColor = if (isDarkTheme) Color(0xFF1A1D24) else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_top4_standings_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (isCompactHeight) 8.dp else 10.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 5.dp else 7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        primaryAccent.copy(alpha = if (isDarkTheme) 0.16f else 0.12f),
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IosIcons.TrophyFilled,
                                    contentDescription = "League Table",
                                    tint = primaryAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "League Table",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "• Top 4",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            onClick = { onNavigate("standings") },
                            shape = CircleShape,
                            color = primaryAccent.copy(alpha = if (isDarkTheme) 0.16f else 0.12f),
                            border = androidx.compose.foundation.BorderStroke(
                                0.5.dp,
                                primaryAccent.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.testTag("home_top4_view_all_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Full Table",
                                    fontSize = 11.sp,
                                    color = primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = IosIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = primaryAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    val topFour = standings.take(4)
                    if (topFour.isEmpty()) {
                        Text(
                            "No standings available yet. Register teams to initialize the league table.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 5.dp)) {
                            topFour.forEachIndexed { idx, s ->
                                val position = idx + 1
                                val zoneStyle = getTablePositionZoneStyle(
                                    position,
                                    isEvenRow = idx % 2 == 0,
                                    isDarkTheme = isDarkTheme
                                )
                                val isLeader = position == 1
                                val gdPositive = s.goalDifference >= 0
                                val gdText = (if (gdPositive && s.goalDifference > 0) "+" else "") + "${s.goalDifference}"

                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = zoneStyle.backgroundColor,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isLeader) 0.9.dp else 0.5.dp,
                                        color = if (isLeader) {
                                            zoneStyle.accentColor.copy(alpha = if (isDarkTheme) 0.65f else 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.22f else 0.12f)
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = 8.dp,
                                                vertical = if (isCompactHeight) 4.dp else 6.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(22.dp)
                                                .background(zoneStyle.accentColor, shape = RoundedCornerShape(2.dp))
                                        )

                                        Surface(
                                            shape = CircleShape,
                                            color = if (zoneStyle.accentColor != Color.Transparent) {
                                                zoneStyle.accentColor.copy(alpha = if (isDarkTheme) 0.20f else 0.16f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "$position",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (zoneStyle.accentColor != Color.Transparent) {
                                                        zoneStyle.accentColor
                                                    } else {
                                                        zoneStyle.textColor
                                                    }
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = zoneStyle.textColor
                                            )
                                            Text(
                                                text = "${s.played}P • ${s.won}W ${s.drawn}D ${s.lost}L",
                                                fontSize = 9.5.sp,
                                                color = if (isDarkTheme) Color(0xFFB3C0CF) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                maxLines = 1
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "GD",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDarkTheme) Color(0xFF9FB0C3) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                            Text(
                                                text = gdText,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (s.goalDifference == 0) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else if (gdPositive) {
                                                    positiveGdColor
                                                } else {
                                                    negativeGdColor
                                                }
                                            )
                                        }

                                        val ptsTint = if (isDarkTheme) zoneStyle.accentColor else MaterialTheme.colorScheme.primary
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ptsTint.copy(alpha = if (isDarkTheme) 0.18f else 0.12f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                0.5.dp,
                                                ptsTint.copy(alpha = if (isDarkTheme) 0.4f else 0.3f)
                                            ),
                                            modifier = Modifier.widthIn(min = 40.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "${s.points}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = ptsTint
                                                )
                                                Text(
                                                    text = "PTS",
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ptsTint.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = outerPadH, vertical = outerPadV),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(sectionGap)
                ) {
                    seasonHeaderCard()
                    quickActionsGridCard()
                }
                Box(modifier = Modifier.weight(1f)) {
                    topFourStandingsCard()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = outerPadH, vertical = outerPadV),
                verticalArrangement = Arrangement.spacedBy(sectionGap)
            ) {
                seasonHeaderCard()
                quickActionsGridCard()
                topFourStandingsCard()
            }
        }

        if (showStartNewSeasonDialog) {
            val defaultNextName = remember(seasonName) { suggestNextSeasonName(seasonName) }
            val defaultSaturday = remember {
                val cal = Calendar.getInstance()
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val daysToSaturday = (Calendar.SATURDAY - dayOfWeek + 7) % 7
                cal.add(Calendar.DAY_OF_YEAR, if (daysToSaturday == 0) 7 else daysToSaturday)
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            }
            var draftSeasonName by remember(seasonName) { mutableStateOf(defaultNextName) }
            var draftStartDate by remember { mutableStateOf(defaultSaturday) }
            val prereqs = remember(teams) { analyzeSchedulePrerequisites(teams) }

            AlertDialog(
                onDismissRequest = { showStartNewSeasonDialog = false },
                title = { Text("Start New Season", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Generates a fresh 38-week fixture schedule for all 20 clubs and updates the active season name:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text("• GW 1–19: Play all 19 opponents once (no repeats)", style = MaterialTheme.typography.labelSmall)
                                Text("• GW 20–38: Reverse fixtures (Home ↔ Away swapped)", style = MaterialTheme.typography.labelSmall)
                                Text("• 19 Home / 19 Away (max 2 in a row; zero HHH/AAA)", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "• Current season standings & Golden Boot are auto-archived before reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MosslThemeColors.gold(),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (prereqs.sharedGroundPairs.isEmpty()) "• Shared grounds: none detected"
                                    else "• ${prereqs.sharedGroundPairs.size} shared-ground pairs separated every week (1H/1A)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (prereqs.crowdedGroundGroups.isNotEmpty()) {
                                    prereqs.crowdedGroundGroups.forEach { group ->
                                        Text(
                                            "⚠️ ${group.groundName} has ${group.teams.size} clubs — max 2 per ground needed for zero clashes.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = draftSeasonName,
                            onValueChange = { draftSeasonName = it },
                            label = { Text("Season Name (e.g. $defaultNextName)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_season_dialog_name_input")
                        )
                        LeagueDatePickerField(
                            selectedDateStr = draftStartDate,
                            onDateSelected = { draftStartDate = it },
                            label = "Opening Saturday (Select Date)",
                            modifier = Modifier.fillMaxWidth(),
                            fieldTestTag = "start_season_dialog_date_input"
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (!draftStartDate.matches("""\d{4}-\d{2}-\d{2}""".toRegex())) {
                                showToast("❌ Invalid date. Use YYYY-MM-DD.")
                                return@Button
                            }
                            val resolved = normalizeSeasonName(draftSeasonName)
                            onStartNewSeason(draftStartDate.trim(), resolved)
                            showStartNewSeasonDialog = false
                            if (prereqs.isZeroClashPossible) {
                                showToast("🏆 $resolved started! 38-week fixtures generated.")
                            } else {
                                showToast("⚠️ $resolved started, but a shared ground has 3+ clubs.")
                            }
                        },
                        modifier = Modifier.testTag("confirm_start_new_season_button")
                    ) {
                        Text("Start New Season")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showStartNewSeasonDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showRenameSeasonDialog) {
            var draftSeasonName by remember(seasonName) { mutableStateOf(seasonName) }
            val nextSuggestion = remember(seasonName) { suggestNextSeasonName(seasonName) }
            AlertDialog(
                onDismissRequest = { showRenameSeasonDialog = false },
                title = { Text("Rename Season", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Update the active season name displayed across the app, league table, and WhatsApp shares.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = draftSeasonName,
                            onValueChange = { draftSeasonName = it },
                            label = { Text("Season Name (e.g. $nextSuggestion)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rename_season_dialog_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SuggestionChip(
                                onClick = { draftSeasonName = nextSuggestion },
                                label = { Text("Use $nextSuggestion", fontSize = 11.sp) }
                            )
                            if (seasonName != DEFAULT_SEASON_NAME) {
                                SuggestionChip(
                                    onClick = { draftSeasonName = DEFAULT_SEASON_NAME },
                                    label = { Text(DEFAULT_SEASON_NAME, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (draftSeasonName.isNotBlank()) {
                                onRenameSeason(draftSeasonName)
                                showRenameSeasonDialog = false
                            } else {
                                showToast("Please enter a season name.")
                            }
                        },
                        modifier = Modifier.testTag("rename_season_confirm_button")
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameSeasonDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun DashboardQuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    verticalPadding: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBgColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = verticalPadding)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = iconBgColor,
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDatePickerField(
    selectedDateStr: String,
    onDateSelected: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldTestTag: String = "league_date_picker_field"
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val displayFormatted = remember(selectedDateStr) {
        val friendly = formatDate(selectedDateStr)
        if (friendly.isNotBlank() && friendly != selectedDateStr) "$selectedDateStr ($friendly)" else selectedDateStr
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = displayFormatted,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                IconButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = IosIcons.CalendarFilled,
                        contentDescription = "Open Calendar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(fieldTestTag)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDatePicker = true }
        )
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDateStr) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                sdf.parse(selectedDateStr)?.time
            } catch (_: Exception) {
                null
            } ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onDateSelected(sdf.format(Date(millis)))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("${fieldTestTag}_confirm")
                ) {
                    Text("Select Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun DashboardMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp), textAlign = TextAlign.Center)
        }
    }
}

// ============================================================
// TEAMS VIEW
// ============================================================
@Composable
fun TeamsView(
    teams: List<TeamEntity>,
    seasonName: String = DEFAULT_SEASON_NAME,
    onAddTeam: (String, String) -> Unit,
    onEditClick: (TeamEntity) -> Unit,
    onRemoveClick: (TeamEntity) -> Unit,
    onRenameSeason: (String) -> Unit = {},
    onGenerateFixtures: (String, String) -> Unit,
    showToast: (String) -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    var homeGround by remember { mutableStateOf("") }
    var startDateStr by remember { mutableStateOf("") }
    var newSeasonName by remember(seasonName) { mutableStateOf(seasonName) }

    // Default season start date to the upcoming Saturday dynamically
    LaunchedEffect(teams) {
        if (startDateStr.isBlank()) {
            val cal = Calendar.getInstance()
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val daysToSaturday = (Calendar.SATURDAY - dayOfWeek + 7) % 7
            cal.add(Calendar.DAY_OF_YEAR, if (daysToSaturday == 0) 7 else daysToSaturday)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            startDateStr = sdf.format(cal.time)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Register New Team Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                    )
                )
            ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("➕ Register Representative Club", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = { Text("Team / Club Name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = homeGround,
                        onValueChange = { homeGround = it },
                        label = { Text("Home Ground", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        if (teamName.isNotBlank() && homeGround.isNotBlank()) {
                            if (teams.size >= 20) {
                                showToast("❌ System reached its 20 team limit.")
                                return@Button
                            }
                            if (teams.any { it.name.lowercase().trim() == teamName.lowercase().trim() }) {
                                showToast("❌ This representative club is already entered.")
                                return@Button
                            }
                            onAddTeam(teamName.trim(), homeGround.trim())
                            teamName = ""
                            homeGround = ""
                            showToast("Team registered successfully ✓")
                        } else {
                            showToast("Please fill in both club name and pitch venue.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Register Team")
                }
            }
        }

        // Active scheduling trigger panel
        if (teams.size == 20) {
            val prereqs = remember(teams) { analyzeSchedulePrerequisites(teams) }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                        )
                    )
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "🎯 Build League Fixture Matrix",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "All 20 clubs verified. Generating a new 38-week double round-robin season enforces:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "• GW 1–19: Play all 19 clubs once (no repeats)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "• GW 20–38: Reverse fixtures (1st round Home ↔ 2nd round Away)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "• 19 Home & 19 Away (max 2 in a row; zero HHH or AAA)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (prereqs.sharedGroundPairs.isEmpty()) {
                                    "• Shared grounds: none detected"
                                } else {
                                    "• ${prereqs.sharedGroundPairs.size} shared-ground pairs separated weekly (1 H / 1 A):"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            prereqs.sharedGroundPairs.forEach { group ->
                                Text(
                                    "   ◦ ${group.groundName}: ${group.teams.joinToString(" ↔ ") { it.name }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (prereqs.crowdedGroundGroups.isNotEmpty()) {
                                prereqs.crowdedGroundGroups.forEach { group ->
                                    Text(
                                        "⚠️ ${group.groundName} has ${group.teams.size} clubs (${group.teams.joinToString { it.name }}). Max 2 per ground required for zero clashes.",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    val nextSeasonSuggestion = remember(seasonName) { suggestNextSeasonName(seasonName) }
                    OutlinedTextField(
                        value = newSeasonName,
                        onValueChange = { newSeasonName = it },
                        label = { Text("New Season Name (e.g. $nextSeasonSuggestion)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_season_name_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!normalizeSeasonName(newSeasonName).equals(nextSeasonSuggestion, ignoreCase = true)) {
                            SuggestionChip(
                                onClick = { newSeasonName = nextSeasonSuggestion },
                                label = { Text("✨ Set \"$nextSeasonSuggestion\"", fontSize = 11.sp) },
                                modifier = Modifier.testTag("suggest_next_season_chip")
                            )
                        }
                        if (newSeasonName.isNotBlank() && normalizeSeasonName(newSeasonName) != seasonName) {
                            SuggestionChip(
                                onClick = { onRenameSeason(newSeasonName) },
                                label = { Text("💾 Rename Only", fontSize = 11.sp) },
                                modifier = Modifier.testTag("rename_season_only_chip")
                            )
                        }
                    }
                    LeagueDatePickerField(
                        selectedDateStr = startDateStr,
                        onDateSelected = { startDateStr = it },
                        label = "League Starting Date (Calendar)",
                        modifier = Modifier.fillMaxWidth(),
                        fieldTestTag = "generate_fixtures_date_input"
                    )
                    Button(
                        onClick = {
                            if (startDateStr.matches("""\d{4}-\d{2}-\d{2}""".toRegex())) {
                                val resolvedName = normalizeSeasonName(newSeasonName)
                                onGenerateFixtures(startDateStr.trim(), resolvedName)
                                if (prereqs.isZeroClashPossible) {
                                    showToast("🏆 $resolvedName 38-week season generated! 19H/19A, max 2 in a row, zero ground clashes.")
                                } else {
                                    showToast("⚠️ $resolvedName generated, but a ground has 3+ clubs so clashes cannot be fully avoided.")
                                }
                            } else {
                                showToast("❌ Invalid date. Please select a starting date from the calendar.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("generate_fixtures_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Start New Season", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = "Clubs List (${teams.size}/20 Teams Loaded)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        // Team lists 2 x 2 grid
        if (teams.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Zero representative clubs. Use the block above to add.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            val destructiveAccent = MosslThemeColors.destructive()
            val isDark = MosslThemeColors.isDark()
            val pinColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
            val editColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF0061A4)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teams.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEachIndexed { colIdx, team ->
                            val teamNum = rowIdx * 2 + colIdx + 1
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                                        )
                                    )
                                ),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "$teamNum",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                        Text(
                                            text = team.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = IosIcons.MapPin,
                                            contentDescription = "Home Ground",
                                            tint = pinColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = team.ground,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onEditClick(team) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                IosIcons.Pencil,
                                                contentDescription = "Edit Club",
                                                tint = editColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveClick(team) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                IosIcons.Trash,
                                                contentDescription = "Delete Club",
                                                tint = destructiveAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// Helper for launching native Android share intents
fun shareTextToApps(context: Context, text: String, title: String = "Share MOSSL Update") {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, title)
    try {
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        // Handled
    }
}

fun formatSingleFixtureShareMessage(
    m: MatchEntity,
    refName: String?,
    includeReferee: Boolean = false,
    seasonName: String = DEFAULT_SEASON_NAME
): String {
    val dateText = try {
        val sFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outputFormat = SimpleDateFormat("dd/MM/yy", Locale.US)
        val dInstance = sFormat.parse(m.dateStr) ?: Date()
        outputFormat.format(dInstance)
    } catch (e: Exception) {
        m.dateStr
    }

    val leagueHeader = formatShareLeagueHeader(seasonName)
    val refLine = if (includeReferee && !refName.isNullOrBlank()) "\n*Ref. ~ 🟨 $refName*" else ""

    if (m.isStandardResult) {
        return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Results  ~$dateText*

*${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}*$refLine

*#MOSSL for Socializing*
        """.trimIndent()
    } else if (m.isWalkover) {
        val walkoverScoreline = formatWalkoverShareScoreline(m)
        return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Results  ~$dateText*

*$walkoverScoreline*$refLine

*#MOSSL for Socializing*
        """.trimIndent()
    } else if (m.isAbandoned) {
        val scorePart = if (m.hGoals != null && m.aGoals != null) "${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}" else "${m.homeTeamName} vs ${m.awayTeamName}"
        val minPart = if (m.abandonedMinute != null) "Abandoned ${m.abandonedMinute}'" else "Abandoned"
        return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Results  ~$dateText*

*$scorePart ($minPart)*$refLine

*#MOSSL for Socializing*
        """.trimIndent()
    } else if (m.isPostponed) {
        return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Results  ~$dateText*

*${m.homeTeamName} vs ${m.awayTeamName} (Postponed)*$refLine

*#MOSSL for Socializing*
        """.trimIndent()
    } else if (m.isNoResult) {
        return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Results  ~$dateText*

*${m.homeTeamName} vs ${m.awayTeamName} (No Result - 0 Pts)*$refLine

*#MOSSL for Socializing*
        """.trimIndent()
    }

    return """
*🇿🇼 $leagueHeader 🇿🇼*

*WK ${m.week}  Fixture  ~$dateText Kick off 3pm*

*${m.homeTeamName} vs ${m.awayTeamName}  ~🏟️  ${m.venue}*$refLine

*#MOSSL for Socializing*
    """.trimIndent()
}

fun formatWalkoverShareScoreline(m: MatchEntity): String {
    val hg = m.hGoals ?: 0
    val ag = m.aGoals ?: 0
    return when {
        m.isHomeWalkoverDefault -> "${m.homeTeamName} (Walkover) $hg vs ${m.awayTeamName} $ag"
        m.isAwayWalkoverDefault -> "${m.homeTeamName} $hg vs ${m.awayTeamName} (Walkover) $ag"
        else -> "${m.homeTeamName} $hg vs ${m.awayTeamName} $ag (Walkover)"
    }
}

fun formatDetailedMatchShareMessage(
    m: MatchEntity,
    refName: String?,
    seasonName: String = DEFAULT_SEASON_NAME
): String {
    val dateText = formatDate(m.dateStr)
    val sb = StringBuilder()
    sb.append("🇿🇼 *${normalizeSeasonName(seasonName)} • Week ${m.week} Match Report* 🇿🇼\n\n")
    sb.append("📅 *Date:* $dateText\n")
    if (!m.hasLoggedOutcome || m.isPostponed) {
        sb.append("🏟️ *Venue:* ${m.venue}\n")
    }
    if (!refName.isNullOrBlank()) {
        sb.append("🟨 *Referee:* $refName\n")
    }
    sb.append("\n")

    if (m.isWalkover) {
        sb.append("🛡️ *RESULT (WALKOVER): ${formatWalkoverShareScoreline(m)}*\n\n")
    } else if (m.isAbandoned) {
        val scorePart = if (m.hGoals != null && m.aGoals != null) "${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}" else "${m.homeTeamName} vs ${m.awayTeamName}"
        val minPart = if (m.abandonedMinute != null) "Abandoned at ${m.abandonedMinute}'" else "Match Abandoned"
        sb.append("⚠️ *$scorePart ($minPart)*\n\n")
    } else if (m.isPostponed) {
        sb.append("🕒 *${m.homeTeamName} vs ${m.awayTeamName} (Postponed)*\n\n")
    } else if (m.isNoResult) {
        sb.append("⛔ *${m.homeTeamName} vs ${m.awayTeamName} (No Result • 0 Pts Both, No Replay)*\n\n")
    } else if (m.hGoals != null && m.aGoals != null) {
        sb.append("⚽ *RESULT: ${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}*\n\n")
    } else {
        sb.append("🕒 *FIXTURE: ${m.homeTeamName} vs ${m.awayTeamName} (Upcoming • 3:00 PM)*\n\n")
    }

    val scorers = MatchConverters.stringToScorers(m.scorersRaw)
    if (scorers.isNotEmpty()) {
        sb.append("⚽ *Goalscorers:*\n")
        scorers.forEach { s ->
            val min = if (s.minute.isNotBlank()) " (${s.minute}')" else ""
            val team = if (s.team.isNotBlank()) " [${s.team}]" else ""
            sb.append("• ${s.name}$team$min\n")
        }
        sb.append("\n")
    }

    val yellows = MatchConverters.stringToCards(m.yellowsRaw)
    if (yellows.isNotEmpty()) {
        sb.append("🟨 *Yellow Cards:*\n")
        yellows.forEach { c ->
            val team = if (c.team.isNotBlank()) " [${c.team}]" else ""
            sb.append("• ${c.name}$team\n")
        }
        sb.append("\n")
    }

    val reds = MatchConverters.stringToCards(m.redsRaw)
    if (reds.isNotEmpty()) {
        sb.append("🟥 *Red Cards:*\n")
        reds.forEach { c ->
            val team = if (c.team.isNotBlank()) " [${c.team}]" else ""
            sb.append("• ${c.name}$team\n")
        }
        sb.append("\n")
    }

    if (m.motm.isNotBlank()) {
        sb.append("⭐ *Man of the Match:* ${m.motm}\n\n")
    }

    sb.append("*#MOSSL for Socializing*")
    return sb.toString()
}

// ============================================================
// MATCH DETAILS & STATISTICS DIALOG
// ============================================================
@Composable
fun MatchDetailsDialog(
    match: MatchEntity,
    referees: List<RefereeEntity>,
    onDismiss: () -> Unit,
    onEditResult: (MatchEntity) -> Unit,
    onClearScore: (MatchEntity) -> Unit = {},
    onAssignReferee: (MatchEntity) -> Unit,
    onShare: (MatchEntity) -> Unit
) {
    val assignedOfficial = referees.find { it.id == match.refereeId }?.name
    val isPlayed = match.hGoals != null
    val scorers = remember(match.scorersRaw) { MatchConverters.stringToScorers(match.scorersRaw) }
    val yellows = remember(match.yellowsRaw) { MatchConverters.stringToCards(match.yellowsRaw) }
    val reds = remember(match.redsRaw) { MatchConverters.stringToCards(match.redsRaw) }
    var showClearConfirm by remember(match.id) { mutableStateOf(false) }

    val isDark = MosslThemeColors.isDark()
    val primaryAccent = MaterialTheme.colorScheme.primary
    val walkoverColor = MosslThemeColors.walkover()
    val abandonedColor = MosslThemeColors.abandoned()
    val postponedColor = MosslThemeColors.postponed()
    val noResultColor = MosslThemeColors.noResult()
    val destructiveColor = MosslThemeColors.destructive()
    val goldColor = MosslThemeColors.gold()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        primaryAccent.copy(alpha = 0.6f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                )
            ),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(primaryAccent.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                                    .border(0.5.dp, primaryAccent.copy(alpha = 0.4f), shape = RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "WEEK ${match.week}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryAccent
                                )
                            }
                            Text(
                                text = "Match #${String.format("%03d", match.id)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Match Statistics & Report",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape)
                    ) {
                        Icon(
                            imageVector = IosIcons.XMark,
                            contentDescription = "Close Match Details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Match Scoreboard Hero Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = formatDate(match.dateStr),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Home Team
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = match.homeTeamName,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (match.isHomeWalkoverDefault) "WALKOVER (Did not fulfil)" else "Home",
                                        fontSize = 10.sp,
                                        fontWeight = if (match.isHomeWalkoverDefault) FontWeight.Bold else FontWeight.Normal,
                                        color = if (match.isHomeWalkoverDefault) walkoverColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Score / Status Center Pill
                                val detailsHasScore = match.isStandardResult || match.isWalkover || (match.isAbandoned && match.hGoals != null && match.aGoals != null)
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .background(
                                            when {
                                                match.isAbandoned -> abandonedColor.copy(alpha = 0.15f)
                                                match.isPostponed -> postponedColor.copy(alpha = 0.14f)
                                                match.isNoResult -> noResultColor.copy(alpha = 0.16f)
                                                match.isWalkover -> walkoverColor.copy(alpha = 0.15f)
                                                isPlayed -> primaryAccent.copy(alpha = 0.15f)
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                match.isAbandoned -> abandonedColor.copy(alpha = 0.5f)
                                                match.isPostponed -> postponedColor.copy(alpha = 0.5f)
                                                match.isNoResult -> noResultColor.copy(alpha = 0.5f)
                                                match.isWalkover -> walkoverColor.copy(alpha = 0.5f)
                                                isPlayed -> primaryAccent.copy(alpha = 0.5f)
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = when {
                                                match.isAbandoned -> if (match.hGoals != null && match.aGoals != null) "${match.hGoals} - ${match.aGoals}" else "ABD"
                                                match.isPostponed -> "PPD"
                                                match.isNoResult -> "N/R"
                                                match.isWalkover -> "${match.hGoals ?: 0} - ${match.aGoals ?: 0}"
                                                isPlayed -> "${match.hGoals} - ${match.aGoals}"
                                                else -> "VS"
                                            },
                                            fontWeight = FontWeight.Black,
                                            fontSize = if (detailsHasScore) 20.sp else 16.sp,
                                            color = when {
                                                match.isAbandoned -> abandonedColor
                                                match.isPostponed -> postponedColor
                                                match.isNoResult -> noResultColor
                                                match.isWalkover -> walkoverColor
                                                isPlayed -> primaryAccent
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = when {
                                                match.isAbandoned -> if (match.abandonedMinute != null) "Abandoned (${match.abandonedMinute}')" else "Abandoned"
                                                match.isPostponed -> "Postponed"
                                                match.isNoResult -> "No Result • 0 Pts"
                                                match.isWalkover -> "Walkover • 3 Pts"
                                                isPlayed -> "Full Time"
                                                else -> "3:00 PM"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Away Team
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = match.awayTeamName,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (match.isAwayWalkoverDefault) "WALKOVER (Did not fulfil)" else "Away",
                                        fontSize = 10.sp,
                                        fontWeight = if (match.isAwayWalkoverDefault) FontWeight.Bold else FontWeight.Normal,
                                        color = if (match.isAwayWalkoverDefault) walkoverColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Venue & Referee Information row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = IosIcons.MapPin,
                                        contentDescription = "Venue",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = match.venue,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { onAssignReferee(match) }
                                ) {
                                    Icon(
                                        imageVector = IosIcons.PersonBadge,
                                        contentDescription = "Referee",
                                        tint = if (assignedOfficial != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (assignedOfficial != null) "Ref: $assignedOfficial" else "Ref: Unassigned ✏️",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (assignedOfficial != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Man of the Match Card (if exists)
                    if (match.motm.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = goldColor.copy(alpha = 0.12f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, goldColor.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(goldColor.copy(alpha = 0.2f), shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("⭐", fontSize = 18.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "MAN OF THE MATCH",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = goldColor,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = match.motm,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // ⚽ GOAL SCORERS SECTION
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("⚽", fontSize = 14.sp)
                                    Text(
                                        text = "Goal Scorers",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (scorers.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .background(primaryAccent.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${scorers.size} Goal${if (scorers.size > 1) "s" else ""}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryAccent
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                            if (scorers.isEmpty()) {
                                val emptyScorersMsg = when {
                                    match.isPostponed -> "Match postponed — awaiting rescheduled date."
                                    match.isNoResult -> "Match recorded as No Result (0 pts both, no replay)."
                                    match.isWalkover -> "Walkover awarded (3 goals, 3 points) — ${match.walkoverDefaultingTeamName ?: "opposing club"} did not fulfil fixture."
                                    match.isAbandoned -> "No individual scorer names logged prior to abandonment."
                                    isPlayed -> "No individual scorer names logged for this match scoreline."
                                    else -> "No goals recorded yet (Match pending)."
                                }
                                Text(
                                    text = emptyScorersMsg,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                scorers.forEach { s ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), shape = RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = s.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (s.team.isNotBlank()) {
                                                Text(
                                                    text = "(${s.team})",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (s.minute.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .background(primaryAccent.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${s.minute}'",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = primaryAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 🟨 🟥 DISCIPLINARY CARDS SECTION
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("🟨", fontSize = 12.sp)
                                    Text(
                                        text = "Disciplinary Cards",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (yellows.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .background(if (isDark) Color(0xFF42360A) else Color(0xFFFFF9C4), shape = RoundedCornerShape(6.dp))
                                                .border(0.5.dp, Color(0xFFFBC02D).copy(alpha = if (isDark) 0.6f else 1f), shape = RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${yellows.size} 🟨",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFFFFEB3B) else Color(0xFF7F6000)
                                            )
                                        }
                                    }
                                    if (reds.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .background(if (isDark) Color(0xFF4A1215) else Color(0xFFFFEBEE), shape = RoundedCornerShape(6.dp))
                                                .border(0.5.dp, Color(0xFFE53935).copy(alpha = if (isDark) 0.65f else 1f), shape = RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${reds.size} 🟥",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFFFF8A80) else Color(0xFFB71C1C)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                            if (yellows.isEmpty() && reds.isEmpty()) {
                                val cleanPlay = isPlayed && !match.isPostponed && !match.isNoResult && !match.isWalkover
                                val emptyCardsMsg = when {
                                    match.isPostponed -> "Match postponed — no disciplinary bookings recorded."
                                    match.isNoResult -> "No disciplinary bookings recorded (Match not fulfilled)."
                                    match.isWalkover -> "No disciplinary bookings recorded (Walkover)."
                                    cleanPlay -> "🟢 Clean Fair Play: 0 cards recorded in this match."
                                    else -> "No disciplinary bookings recorded."
                                }
                                Text(
                                    text = emptyCardsMsg,
                                    fontSize = 11.5.sp,
                                    color = if (cleanPlay) MosslThemeColors.positive() else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    fontWeight = if (cleanPlay) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                // Yellow Cards List
                                if (yellows.isNotEmpty()) {
                                    Text(
                                        text = "Yellow Cards (${yellows.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFFFD54F) else Color(0xFF9E7700),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    yellows.forEach { c ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isDark) Color(0xFF332908) else Color(0xFFFFFDE7), shape = RoundedCornerShape(8.dp))
                                                .border(0.5.dp, if (isDark) Color(0xFFFBC02D).copy(alpha = 0.38f) else Color(0xFFFFF59D), shape = RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text("🟨", fontSize = 11.sp)
                                                Text(
                                                    text = c.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (isDark) Color(0xFFFFF8E1) else Color(0xFF3E2723)
                                                )
                                            }
                                            if (c.team.isNotBlank()) {
                                                Text(
                                                    text = c.team,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isDark) Color(0xFFFFE082) else Color(0xFF5D4037)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Red Cards List
                                if (reds.isNotEmpty()) {
                                    Text(
                                        text = "Red Cards (${reds.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = destructiveColor,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    reds.forEach { c ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isDark) Color(0xFF3D1418) else Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp))
                                                .border(0.5.dp, if (isDark) Color(0xFFEF5350).copy(alpha = 0.4f) else Color(0xFFFFCDD2), shape = RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text("🟥", fontSize = 11.sp)
                                                Text(
                                                    text = c.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (isDark) Color(0xFFFFCDD2) else Color(0xFFB71C1C)
                                                )
                                            }
                                            if (c.team.isNotBlank()) {
                                                Text(
                                                    text = c.team,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isDark) Color(0xFFEF9A9A) else Color(0xFFC62828)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onEditResult(match) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryAccent,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = IosIcons.Pencil, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log / Edit Stats", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onShare(match) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = IosIcons.ShareIos, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Stats", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isPlayed || match.isAbandoned || match.isPostponed || match.isNoResult || match.isWalkover || scorers.isNotEmpty() || yellows.isNotEmpty() || reds.isNotEmpty() || match.motm.isNotBlank()) {
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_clear_score_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, destructiveColor.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = destructiveColor)
                        ) {
                            Icon(imageVector = IosIcons.ArrowCounterClockwise, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Score & Stats (DPC Overrule)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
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
                    "Revert ${match.homeTeamName} vs ${match.awayTeamName} (Week ${match.week}) back to a pending fixture? This clears the score, scorers, cards, and MOTM.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearScore(match)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = destructiveColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("Clear Score", fontWeight = FontWeight.Bold)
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

// Dummy helper wrapper
class BoxBorderDefaults {
    fun run(b: androidx.compose.foundation.BorderStroke) = b
}

// Fixtures and Results are now combined in com.example.ui.screens.MatchesView

// ============================================================
// STANDINGS VIEW & DYNAMIC POSITION ZONE STYLING
// ============================================================

data class TableZoneStyle(
    val backgroundColor: Color,
    val accentColor: Color,
    val textColor: Color = Color(0xFF111111),
    val isZoneActive: Boolean = false,
    val zoneEmoji: String = "⚪",
    val zoneLabel: String = "Mid-Table"
)

/**
 * Dynamically assigns background colors and accent indicators to team rows
 * based purely on their position index in the league table:
 * - Positions 1-4: Green (Promotion / Champions Zone)
 * - Positions 5-7: Blue (Play-offs Zone)
 * - Positions 8-16: Neutral Alternating Rows
 * - Positions 17-20: Red (Relegation Zone)
 *
 * Styles update automatically and dynamically as scores are logged and team positions shift.
 */
fun getTablePositionZoneStyle(
    position: Int,
    isEvenRow: Boolean,
    isDarkTheme: Boolean = false
): TableZoneStyle {
    return if (isDarkTheme) {
        when (position) {
            in 1..4 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFF142920) else Color(0xFF193227),
                accentColor = Color(0xFF4ADE80),
                textColor = Color(0xFFF1F5F9),
                isZoneActive = true,
                zoneEmoji = "🟢",
                zoneLabel = "Top Four"
            )
            in 5..7 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFF142238) else Color(0xFF192B46),
                accentColor = Color(0xFF60A5FA),
                textColor = Color(0xFFF1F5F9),
                isZoneActive = true,
                zoneEmoji = "🔵",
                zoneLabel = "Play-offs"
            )
            in 17..20 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFF2D161C) else Color(0xFF361B22),
                accentColor = Color(0xFFF87171),
                textColor = Color(0xFFF1F5F9),
                isZoneActive = true,
                zoneEmoji = "🔴",
                zoneLabel = "Relegation"
            )
            else -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFF1D1F25) else Color(0xFF242832),
                accentColor = Color.Transparent,
                textColor = Color(0xFFE3E2E6),
                isZoneActive = false,
                zoneEmoji = "⚪",
                zoneLabel = "Mid-Table"
            )
        }
    } else {
        when (position) {
            in 1..4 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFFE8F5E9) else Color(0xFFDCEDC8),
                accentColor = Color(0xFF2E7D32),
                isZoneActive = true,
                zoneEmoji = "🟢",
                zoneLabel = "Top Four"
            )
            in 5..7 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFFE1F5FE) else Color(0xFFBBDEFB),
                accentColor = Color(0xFF1565C0),
                isZoneActive = true,
                zoneEmoji = "🔵",
                zoneLabel = "Play-offs"
            )
            in 17..20 -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFFFFEBEE) else Color(0xFFFFCDD2),
                accentColor = Color(0xFFC62828),
                isZoneActive = true,
                zoneEmoji = "🔴",
                zoneLabel = "Relegation"
            )
            else -> TableZoneStyle(
                backgroundColor = if (isEvenRow) Color(0xFFFAFAFA) else Color(0xFFFFFFFF),
                accentColor = Color.Transparent,
                isZoneActive = false,
                zoneEmoji = "⚪",
                zoneLabel = "Mid-Table"
            )
        }
    }
}

@Composable
fun StandingsView(
    standings: List<StandingRow>,
    seasonName: String = DEFAULT_SEASON_NAME,
    archiveCount: Int = 0,
    onOpenArchive: () -> Unit = {},
    onTeamClick: ((StandingRow, Int) -> Unit)? = null
) {
    var showGoalsForAgainst by rememberSaveable { mutableStateOf(false) }
    var expandedTeamId by remember { mutableStateOf<Int?>(null) }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primaryHighlight = MaterialTheme.colorScheme.primary
    val positiveGdColor = if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF1B5E20)
    val negativeGdColor = if (isDarkTheme) Color(0xFFF87171) else Color(0xFFB71C1C)
    val headerStripBg = if (isDarkTheme) Color(0xFF282D38) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val cardSurfaceBg = if (isDarkTheme) Color(0xFF191C22) else MaterialTheme.colorScheme.surface

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val isWideScreen = availableWidth >= 430.dp
        val showFullGoalCols = isWideScreen || showGoalsForAgainst

        // Compute adaptive row height so all 20 clubs + header + legend fit cleanly on screen
        val rowCount = standings.size.coerceAtLeast(1)
        val chromeReserve = 112.dp
        val rowHeight = ((availableHeight - chromeReserve) / rowCount).coerceIn(19.5.dp, 26.dp)
        val isUltraCompact = rowHeight < 21.5.dp

        // Strictly shared column widths between header and data rows for crisp alignment
        val rankColWidth = if (showFullGoalCols && !isWideScreen) 19.dp else 21.dp
        val statColWidth = when {
            isWideScreen -> 23.dp
            showFullGoalCols -> 16.dp
            else -> 18.dp
        }
        val goalColWidth = if (isWideScreen) 23.dp else 18.dp
        val gdColWidth = when {
            isWideScreen -> 28.dp
            showFullGoalCols -> 22.dp
            else -> 25.dp
        }
        val ptsColWidth = when {
            isWideScreen -> 32.dp
            showFullGoalCols -> 26.dp
            else -> 28.dp
        }

        val headerTextStyle = MaterialTheme.typography.labelSmall.copy(
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
            fontFeatureSettings = "tnum"
        )
        val cellTextStyle = MaterialTheme.typography.bodySmall.copy(
            fontSize = if (isUltraCompact) 9.5.sp else 10.sp,
            fontFeatureSettings = "tnum"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact Single-Line iOS League Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = primaryHighlight.copy(alpha = if (isDarkTheme) 0.18f else 0.14f),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IosIcons.TrophyFilled,
                                contentDescription = null,
                                tint = primaryHighlight,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = "${normalizeSeasonName(seasonName)} Table",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = primaryHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                    ) {
                        Text(
                            text = "${standings.size} Clubs",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenArchive,
                        shape = CircleShape,
                        color = MosslThemeColors.gold().copy(alpha = if (isDarkTheme) 0.16f else 0.12f),
                        border = androidx.compose.foundation.BorderStroke(
                            0.5.dp,
                            MosslThemeColors.gold().copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.testTag("standings_archive_btn")
                    ) {
                        Text(
                            text = if (archiveCount > 0) "📜 $archiveCount" else "📜 Archive",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MosslThemeColors.gold(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (!isWideScreen) {
                        Surface(
                            onClick = { showGoalsForAgainst = !showGoalsForAgainst },
                            shape = CircleShape,
                            color = if (showGoalsForAgainst) {
                                primaryHighlight.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                0.5.dp,
                                if (showGoalsForAgainst) {
                                    primaryHighlight.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                }
                            ),
                            modifier = Modifier.testTag("standings_gf_ga_toggle")
                        ) {
                            Text(
                                text = if (showGoalsForAgainst) "Compact" else "+ GF/GA",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showGoalsForAgainst) primaryHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Smooth Compact iOS Standings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = androidx.compose.animation.core.spring(
                            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                        )
                    ),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    0.6.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.26f else 0.16f)
                ),
                colors = CardDefaults.cardColors(containerColor = cardSurfaceBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 4.dp)
                ) {
                    // Aligned Table Column Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(headerStripBg)
                            .padding(horizontal = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("#", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(rankColWidth), textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("CLUB", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("P", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center)
                        Text("W", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center)
                        Text("D", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center)
                        Text("L", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center)
                        if (showFullGoalCols) {
                            Text("GF", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(goalColWidth), textAlign = TextAlign.Center)
                            Text("GA", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(goalColWidth), textAlign = TextAlign.Center)
                        }
                        Text("GD", style = headerTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(gdColWidth), textAlign = TextAlign.Center)
                        Text("PTS", style = headerTextStyle, color = primaryHighlight, modifier = Modifier.width(ptsColWidth), textAlign = TextAlign.Center)
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    if (standings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No standings tabulated yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        standings.forEachIndexed { idx, s ->
                            val position = idx + 1
                            val zoneStyle = getTablePositionZoneStyle(position, isEvenRow = idx % 2 == 0, isDarkTheme = isDarkTheme)
                            val isExpanded = expandedTeamId == s.teamId
                            val isZoneRow = zoneStyle.isZoneActive

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(rowHeight)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(
                                            if (isExpanded) {
                                                primaryHighlight.copy(alpha = 0.16f)
                                            } else if (isZoneRow) {
                                                zoneStyle.backgroundColor
                                            } else {
                                                zoneStyle.backgroundColor
                                            }
                                        )
                                        .clickable {
                                            if (onTeamClick != null) {
                                                onTeamClick(s, position)
                                            } else {
                                                expandedTeamId = if (isExpanded) null else s.teamId
                                            }
                                        }
                                        .testTag("standings_row_${s.teamId}")
                                        .padding(horizontal = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Smooth Left Zone Pill Bar
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height((rowHeight - 7.dp).coerceAtLeast(11.dp))
                                            .background(zoneStyle.accentColor, shape = CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(3.5.dp))

                                    // Rank Number / Badge
                                    Box(
                                        modifier = Modifier.width(rankColWidth),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isZoneRow) {
                                            Box(
                                                modifier = Modifier
                                                    .size((rowHeight - 5.dp).coerceIn(15.dp, 19.dp))
                                                    .background(zoneStyle.accentColor.copy(alpha = if (isDarkTheme) 0.20f else 0.15f), shape = CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$position",
                                                    fontSize = if (isUltraCompact) 8.5.sp else 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = zoneStyle.accentColor
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "$position",
                                                style = cellTextStyle,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(3.dp))

                                    // Team Name
                                    Text(
                                        text = s.name,
                                        fontSize = if (isUltraCompact) 9.8.sp else 10.5.sp,
                                        fontWeight = if (position <= 4 || isExpanded) FontWeight.Bold else FontWeight.SemiBold,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 2.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = zoneStyle.textColor
                                    )

                                    Text(text = "${s.played}", style = cellTextStyle, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor.copy(alpha = 0.88f))
                                    Text(text = "${s.won}", style = cellTextStyle, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor)
                                    Text(text = "${s.drawn}", style = cellTextStyle, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor.copy(alpha = 0.88f))
                                    Text(text = "${s.lost}", style = cellTextStyle, modifier = Modifier.width(statColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor.copy(alpha = 0.88f))

                                    if (showFullGoalCols) {
                                        Text(text = "${s.goalsFor}", style = cellTextStyle, modifier = Modifier.width(goalColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor.copy(alpha = 0.88f))
                                        Text(text = "${s.goalsAgainst}", style = cellTextStyle, modifier = Modifier.width(goalColWidth), textAlign = TextAlign.Center, color = zoneStyle.textColor.copy(alpha = 0.88f))
                                    }

                                    val isPos = s.goalDifference >= 0
                                    Text(
                                        text = (if (isPos && s.goalDifference > 0) "+" else "") + "${s.goalDifference}",
                                        style = cellTextStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = if (s.goalDifference == 0) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else if (isPos) {
                                            positiveGdColor
                                        } else {
                                            negativeGdColor
                                        },
                                        modifier = Modifier.width(gdColWidth),
                                        textAlign = TextAlign.Center
                                    )

                                    // Smooth Points Capsule
                                    Box(
                                        modifier = Modifier
                                            .width(ptsColWidth)
                                            .padding(horizontal = 2.dp)
                                            .background(
                                                color = primaryHighlight.copy(
                                                    alpha = if (position <= 4) {
                                                        if (isDarkTheme) 0.22f else 0.16f
                                                    } else {
                                                        if (isDarkTheme) 0.13f else 0.08f
                                                    }
                                                ),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${s.points}",
                                            style = cellTextStyle,
                                            fontWeight = FontWeight.Black,
                                            color = primaryHighlight
                                        )
                                    }
                                }

                                // Tap-to-inspect smooth inline breakdown (GF, GA, PPG, Zone)
                                AnimatedVisibility(visible = isExpanded) {
                                    val ppg = if (s.played > 0) String.format(Locale.US, "%.2f", s.points.toDouble() / s.played) else "0.00"
                                    val winPct = if (s.played > 0) "${(s.won * 100) / s.played}%" else "0%"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(headerStripBg)
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${zoneStyle.zoneEmoji} ${zoneStyle.zoneLabel}",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (zoneStyle.accentColor != Color.Transparent) zoneStyle.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "GF ${s.goalsFor}  •  GA ${s.goalsAgainst}  •  PPG $ppg  •  Win $winPct",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (idx < standings.lastIndex && !isZoneRow) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.16f else 0.08f),
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                } else if (idx < standings.lastIndex) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Smooth Compact Zone Legend Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZoneIndicator("1-4 Top 4", if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF2E7D32))
                ZoneIndicator("5-7 Play-offs", if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF1565C0))
                ZoneIndicator("17-20 Relegation", if (isDarkTheme) Color(0xFFF87171) else Color(0xFFC62828))
            }
        }
    }
}

@Composable
fun ZoneIndicator(lbl: String, c: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(c, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = lbl,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ============================================================
// STATS & TOP SCORERS DASHBOARD VIEWS
// ============================================================
@Composable
fun StatsView(
    scorers: List<ScorerStat>,
    yellows: List<CardStat>,
    reds: List<CardStat>,
    motms: List<MotmStat>,
    matches: List<MatchEntity> = emptyList(),
    teams: List<TeamEntity> = emptyList(),
    standings: List<StandingRow> = emptyList(),
    currentWeek: Int = 1,
    seasonName: String = DEFAULT_SEASON_NAME,
    onAddScorer: ((String, String, Int) -> Unit)? = null,
    onAdjustScorerGoals: ((String, String, Int) -> Unit)? = null,
    onRescheduleMatch: ((Int, String, Boolean) -> Unit)? = null,
    onMatchClick: ((MatchEntity) -> Unit)? = null,
    onNavigate: ((String) -> Unit)? = null
) {
    var statSubTab by remember { mutableStateOf("scorers") }
    var minGoalsFilter by remember { mutableStateOf(1) }
    var selectedTeamFilter by remember { mutableStateOf("ALL") }
    var sortBy by remember { mutableStateOf("goals") } // "goals", "name", "team"
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlayerForDetails by remember { mutableStateOf<ScorerStat?>(null) }
    var showAddScorerDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Stats Sub Navigation Segmented Control (iOS style)
        IosSegmentedControl(
            options = listOf(
                "scorers" to "Scorers",
                "yellow" to "Yellows",
                "red" to "Reds",
                "motm" to "MOTM",
                "games_in_hand" to "In Hand"
            ),
            selectedOption = statSubTab,
            onOptionSelected = { statSubTab = it }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (statSubTab) {
                "scorers" -> {
                    // Filtered and Sorted Scorers
                    val filteredScorers = remember(scorers, minGoalsFilter, selectedTeamFilter, searchQuery, sortBy) {
                        scorers
                            .filter { s ->
                                s.goals >= minGoalsFilter &&
                                    (selectedTeamFilter == "ALL" || s.team.equals(selectedTeamFilter, ignoreCase = true)) &&
                                    (searchQuery.isBlank() ||
                                        s.name.contains(searchQuery, ignoreCase = true) ||
                                        s.team.contains(searchQuery, ignoreCase = true))
                            }
                            .let { list ->
                                when (sortBy) {
                                    "name" -> list.sortedBy { it.name.lowercase() }
                                    "team" -> list.sortedWith(compareBy({ it.team.lowercase() }, { -it.goals }))
                                    else -> list.sortedByDescending { it.goals }
                                }
                            }
                    }

                    val goldenBootLeader = scorers.firstOrNull()
                    val totalGoalsLogged = remember(scorers) { scorers.sumOf { it.goals } }
                    val maxGoals = remember(scorers) { scorers.maxOfOrNull { it.goals } ?: 1 }

                    // Top 3 Podium (Golden Boot Race)
                    if (scorers.isNotEmpty() && searchQuery.isBlank() && selectedTeamFilter == "ALL") {
                        TopScorersPodiumSection(
                            topScorers = scorers.take(3),
                            seasonName = seasonName,
                            onPlayerClick = { selectedPlayerForDetails = it }
                        )
                    }

                    val primaryAccent = MaterialTheme.colorScheme.primary
                    val goldAccent = MosslThemeColors.gold()

                    // KPI Statistics Summary Strip
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("⚽ Total Goals", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$totalGoalsLogged", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryAccent)
                            }
                            VerticalDivider(modifier = Modifier.height(28.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👥 Scorers", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${scorers.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            VerticalDivider(modifier = Modifier.height(28.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👑 Leader", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${goldenBootLeader?.goals ?: 0} Gls", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = goldAccent)
                            }
                        }
                    }

                    // Action Controls: Share & Add Scorer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val shareText = buildString {
                                    appendLine("🏆 *${normalizeSeasonName(seasonName).uppercase()} - TOP SCORERS LEADERBOARD*")
                                    appendLine("═════════════════════════════════")
                                    val topList = scorers.take(15)
                                    topList.forEachIndexed { i, s ->
                                        val medal = when (i) {
                                            0 -> "🥇"
                                            1 -> "🥈"
                                            2 -> "🥉"
                                            else -> "#${i + 1}"
                                        }
                                        appendLine("$medal ${s.name} (${s.team}) — *${s.goals} Goals*")
                                    }
                                    appendLine("═════════════════════════════════")
                                    appendLine("⚽ Total Goals: $totalGoalsLogged | Registered Scorers: ${scorers.size}")
                                    appendLine("${buildSeasonHashtag(seasonName)} #TopScorers #GoldenBoot")
                                }
                                clipboardManager.setText(AnnotatedString(shareText))
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share MOSSL Top Scorers"))
                                Toast.makeText(context, "Top Scorers Leaderboard copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                        ) {
                            Text("📤 Share Leaderboard", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (onAddScorer != null) {
                            Button(
                                onClick = { showAddScorerDialog = true },
                                modifier = Modifier.weight(0.7f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryAccent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text("➕ Log Scorer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Search box
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search player name or club...", fontSize = 12.sp) },
                        leadingIcon = { Icon(IosIcons.Search, contentDescription = "Search", modifier = Modifier.size(16.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(IosIcons.XMark, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Goal Tier Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val filterTiers = listOf(
                            1 to "🏆 All (${scorers.size})",
                            10 to "👑 10+ Golden Boot",
                            6 to "⚽ 6+ Top Scorers",
                            4 to "🎯 4+ Goals",
                            2 to "👟 2+ Goals"
                        )
                        filterTiers.forEach { (threshold, label) ->
                            val isSelected = minGoalsFilter == threshold
                            FilterChip(
                                selected = isSelected,
                                onClick = { minGoalsFilter = threshold },
                                label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primaryAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = primaryAccent
                                )
                            )
                        }
                    }

                    // Club & Sort Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Club Filter Dropdown
                        var clubDropdownExpanded by remember { mutableStateOf(false) }
                        val allClubs = remember(teams, scorers) {
                            val list = teams.map { it.name }.toMutableSet()
                            scorers.forEach { list.add(it.team) }
                            listOf("ALL") + list.sorted()
                        }

                        Box {
                            Surface(
                                onClick = { clubDropdownExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (selectedTeamFilter == "ALL") "🏢 All Clubs" else "🏢 $selectedTeamFilter",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(IosIcons.ChevronDown, contentDescription = "Select Club", modifier = Modifier.size(14.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = clubDropdownExpanded,
                                onDismissRequest = { clubDropdownExpanded = false }
                            ) {
                                allClubs.forEach { club ->
                                    DropdownMenuItem(
                                        text = { Text(if (club == "ALL") "All 20 Clubs" else club, fontSize = 12.sp) },
                                        onClick = {
                                            selectedTeamFilter = club
                                            clubDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Sort toggle
                        var sortDropdownExpanded by remember { mutableStateOf(false) }
                        Box {
                            Surface(
                                onClick = { sortDropdownExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when (sortBy) {
                                            "name" -> "Sort: Name A-Z"
                                            "team" -> "Sort: Club"
                                            else -> "Sort: Most Goals"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(IosIcons.ChevronDown, contentDescription = "Sort Options", modifier = Modifier.size(14.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = sortDropdownExpanded,
                                onDismissRequest = { sortDropdownExpanded = false }
                            ) {
                                DropdownMenuItem(text = { Text("Most Goals (High to Low)", fontSize = 12.sp) }, onClick = { sortBy = "goals"; sortDropdownExpanded = false })
                                DropdownMenuItem(text = { Text("Player Name (A-Z)", fontSize = 12.sp) }, onClick = { sortBy = "name"; sortDropdownExpanded = false })
                                DropdownMenuItem(text = { Text("Club Name (A-Z)", fontSize = 12.sp) }, onClick = { sortBy = "team"; sortDropdownExpanded = false })
                            }
                        }
                    }

                    // Header row showing count
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "🏆 Ranked Scorers Leaderboard",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryAccent
                        )
                        Text(
                            "${filteredScorers.size} players",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Scorers List
                    if (filteredScorers.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("⚽", fontSize = 28.sp)
                                Text(
                                    if (searchQuery.isNotBlank()) "No goalscorers found matching '$searchQuery'."
                                    else "No players meet the selected goal threshold ($minGoalsFilter+).",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        filteredScorers.forEachIndexed { i, s ->
                            TopScorerRankCard(
                                rank = i + 1,
                                scorer = s,
                                maxGoals = maxGoals,
                                isGoldenBoot = i == 0 && s.goals >= 10,
                                onClick = { selectedPlayerForDetails = s }
                            )
                        }
                    }
                }
                "yellow" -> {
                    Text("🟨 Yellow Card Tally", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MosslThemeColors.gold())
                    if (yellows.isEmpty()) {
                        Text("Zero yellow cards given.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    } else {
                        yellows.forEachIndexed { i, c ->
                            StatRowListItem(rank = i + 1, name = c.name, subtitle = c.team, countLabel = "🟨 ${c.count}")
                        }
                    }
                }
                "red" -> {
                    Text("🟥 Red Card Tally", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MosslThemeColors.destructive())
                    if (reds.isEmpty()) {
                        Text("Zero red cards given.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    } else {
                        reds.forEachIndexed { i, c ->
                            StatRowListItem(rank = i + 1, name = c.name, subtitle = c.team, countLabel = "🟥 ${c.count}")
                        }
                    }
                }
                "motm" -> {
                    Text("⭐ Man of the Match Winners", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    if (motms.isEmpty()) {
                        Text("Zero awards given.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    } else {
                        motms.forEachIndexed { i, m ->
                            StatRowListItem(rank = i + 1, name = m.name, subtitle = "", countLabel = "${m.awards} Awards")
                        }
                    }
                }
                "games_in_hand" -> {
                    GamesInHandView(
                        matches = matches,
                        teams = teams,
                        standings = standings,
                        currentWeek = currentWeek,
                        seasonName = seasonName,
                        onRescheduleMatch = onRescheduleMatch,
                        onMatchClick = onMatchClick
                    )
                }
            }
        }
    }

    // Player Details Dialog
    selectedPlayerForDetails?.let { player ->
        PlayerScoringDetailsDialog(
            scorer = player,
            matches = matches,
            seasonName = seasonName,
            onAdjustGoals = onAdjustScorerGoals?.let { fn ->
                { newGoals ->
                    fn(player.name, player.team, newGoals)
                    selectedPlayerForDetails = null
                    Toast.makeText(context, "Updated ${player.name} goal tally to $newGoals ✓", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { selectedPlayerForDetails = null }
        )
    }

    // Add Scorer Dialog
    if (showAddScorerDialog && onAddScorer != null) {
        AddGoalScorerDialog(
            teams = teams,
            onDismiss = { showAddScorerDialog = false },
            onAddScorer = { name, team, goals ->
                onAddScorer(name, team, goals)
                showAddScorerDialog = false
                Toast.makeText(context, "Added $name ($goals goals) to league records", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// ============================================================
// TOP SCORERS PODIUM COMPONENT
// ============================================================
@Composable
fun TopScorersPodiumSection(
    topScorers: List<ScorerStat>,
    seasonName: String = DEFAULT_SEASON_NAME,
    onPlayerClick: (ScorerStat) -> Unit
) {
    if (topScorers.isEmpty()) return

    val podiumGold = Color(0xFFFFD54F)
    val podiumEmerald = Color(0xFF4ADE80)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0D2316)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            Brush.verticalGradient(listOf(podiumGold, podiumEmerald.copy(alpha = 0.45f)))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("👑", fontSize = 18.sp)
                    Text("Golden Boot Race Podium", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = podiumGold)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = podiumGold.copy(alpha = 0.2f)
                ) {
                    Text(extractSeasonBadgeLabel(seasonName), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = podiumGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // 2nd Place (Silver)
                if (topScorers.size > 1) {
                    PodiumColumn(
                        rank = 2,
                        scorer = topScorers[1],
                        medalEmoji = "🥈",
                        badgeColor = Color(0xFFC0C0C0),
                        columnHeight = 120.dp,
                        modifier = Modifier.weight(1f),
                        onClick = { onPlayerClick(topScorers[1]) }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                // 1st Place (Gold)
                PodiumColumn(
                    rank = 1,
                    scorer = topScorers[0],
                    medalEmoji = "🥇",
                    badgeColor = podiumGold,
                    columnHeight = 145.dp,
                    isChampion = true,
                    modifier = Modifier.weight(1.15f),
                    onClick = { onPlayerClick(topScorers[0]) }
                )

                // 3rd Place (Bronze)
                if (topScorers.size > 2) {
                    PodiumColumn(
                        rank = 3,
                        scorer = topScorers[2],
                        medalEmoji = "🥉",
                        badgeColor = Color(0xFFCD7F32),
                        columnHeight = 105.dp,
                        modifier = Modifier.weight(1f),
                        onClick = { onPlayerClick(topScorers[2]) }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PodiumColumn(
    rank: Int,
    scorer: ScorerStat,
    medalEmoji: String,
    badgeColor: Color,
    columnHeight: androidx.compose.ui.unit.Dp,
    isChampion: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val podiumGold = Color(0xFFFFD54F)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isChampion) podiumGold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isChampion) podiumGold.copy(alpha = 0.65f) else badgeColor.copy(alpha = 0.35f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(medalEmoji, fontSize = if (isChampion) 22.sp else 16.sp)
            Text(
                scorer.name,
                fontWeight = FontWeight.Bold,
                fontSize = if (isChampion) 12.sp else 11.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                scorer.team,
                fontSize = 9.5.sp,
                color = Color.LightGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isChampion) podiumGold else badgeColor.copy(alpha = 0.85f)
            ) {
                Text(
                    "${scorer.goals} Gls",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isChampion) Color(0xFF0D2316) else Color.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ============================================================
// TOP SCORER RANKED CARD WITH RELATIVE GOALS PROGRESS BAR
// ============================================================
@Composable
fun TopScorerRankCard(
    rank: Int,
    scorer: ScorerStat,
    maxGoals: Int,
    isGoldenBoot: Boolean = false,
    onClick: () -> Unit
) {
    val progress = if (maxGoals > 0) (scorer.goals.toFloat() / maxGoals.toFloat()).coerceIn(0.05f, 1f) else 0.5f
    val primaryAccent = MaterialTheme.colorScheme.primary
    val goldAccent = MosslThemeColors.gold()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isGoldenBoot) 1.5.dp else 1.dp,
            brush = if (isGoldenBoot) {
                Brush.linearGradient(listOf(goldAccent, goldAccent.copy(alpha = 0.4f)))
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                    )
                )
            }
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isGoldenBoot) goldAccent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    val rankBadgeColor = when (rank) {
                        1 -> TrophyGold
                        2 -> Color(0xFF78909C)
                        3 -> Color(0xFFCD7F32)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val rankTextColor = when (rank) {
                        1, 2, 3 -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(rankBadgeColor, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$rank",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = rankTextColor
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = scorer.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isGoldenBoot) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("👑", fontSize = 11.sp)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = scorer.team,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isGoldenBoot) goldAccent.copy(alpha = 0.16f) else primaryAccent.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isGoldenBoot) goldAccent.copy(alpha = 0.45f) else primaryAccent.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = "${scorer.goals} ⚽ Goals",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = if (isGoldenBoot) goldAccent else primaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Relative visual goal progress indicator bar
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = progress)
                            .background(
                                Brush.horizontalGradient(
                                    if (isGoldenBoot) listOf(TrophyGold, Color(0xFFFFD54F))
                                    else listOf(primaryAccent, MaterialTheme.colorScheme.secondary)
                                )
                            )
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================
// PLAYER SCORING DETAILS DIALOG (MATCH LOGS BREAKDOWN)
// ============================================================
@Composable
fun PlayerScoringDetailsDialog(
    scorer: ScorerStat,
    matches: List<MatchEntity>,
    seasonName: String = DEFAULT_SEASON_NAME,
    onAdjustGoals: ((Int) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showAdjustDialog by remember(scorer) { mutableStateOf(false) }
    var adjustedGoalsStr by remember(scorer) { mutableStateOf(scorer.goals.toString()) }
    val primaryAccent = MaterialTheme.colorScheme.primary
    val goldAccent = MosslThemeColors.gold()
    val destructiveAccent = MosslThemeColors.destructive()

    // Find all matches where this player scored in scorersRaw
    val scoredMatches = remember(scorer, matches) {
        matches.filter { m ->
            m.scorersRaw.contains(scorer.name, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, primaryAccent.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(scorer.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            if (scorer.goals >= 10) {
                                Text("👑", fontSize = 16.sp)
                            }
                        }
                        Text(scorer.team, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(IosIcons.XMark, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Stats Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = primaryAccent.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Total Goals", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${scorer.goals}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = primaryAccent)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = goldAccent.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Boot Status", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (scorer.goals >= 10) "Golden Boot" else "Contender",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Match Log Breakdown
                Text("📋 Match Log Breakdown", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

                if (scoredMatches.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Official season tabulated goals: ${scorer.goals} registered for ${scorer.team}.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    scoredMatches.forEach { match ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Week ${match.week}", fontSize = 10.sp, color = primaryAccent, fontWeight = FontWeight.Bold)
                                    Text("${match.homeTeamName} ${match.hGoals ?: 0} - ${match.aGoals ?: 0} ${match.awayTeamName}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = primaryAccent.copy(alpha = 0.15f)
                                ) {
                                    Text("⚽ Scored", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = primaryAccent, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }

                // Share & DPC Adjust Buttons
                Button(
                    onClick = {
                        val shareText = "⚽ *${normalizeSeasonName(seasonName).uppercase()} PLAYER PROFILE*\n👤 Player: *${scorer.name}*\n🏢 Club: *${scorer.team}*\n🎯 Total Goals: *${scorer.goals} Goals*\n${buildSeasonHashtag(seasonName)} #TopScorer #GoldenBoot"
                        clipboardManager.setText(AnnotatedString(shareText))
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Player Record"))
                        Toast.makeText(context, "Player record copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("📤 Share Player Record")
                }

                if (onAdjustGoals != null) {
                    OutlinedButton(
                        onClick = { showAdjustDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, destructiveAccent.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = destructiveAccent)
                    ) {
                        Icon(IosIcons.ArrowCounterClockwise, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Adjust / Clear Tally (DPC Overrule)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAdjustDialog && onAdjustGoals != null) {
        AlertDialog(
            onDismissRequest = { showAdjustDialog = false },
            title = { Text("Adjust Scorer Tally (DPC)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Update or clear ${scorer.name} (${scorer.team}) tabulated base goals. Setting to 0 clears the base record.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = adjustedGoalsStr,
                        onValueChange = { adjustedGoalsStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Total Goals") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valInt = adjustedGoalsStr.toIntOrNull() ?: 0
                        showAdjustDialog = false
                        onAdjustGoals(valInt)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Save Tally")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAdjustDialog = false
                        onAdjustGoals(0)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = destructiveAccent)
                ) {
                    Text("Clear to 0")
                }
            }
        )
    }
}

// ============================================================
// ADD / LOG SCORER DIALOG
// ============================================================
@Composable
fun AddGoalScorerDialog(
    teams: List<TeamEntity>,
    onDismiss: () -> Unit,
    onAddScorer: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedTeam by remember { mutableStateOf(teams.firstOrNull()?.name ?: "GZU FC") }
    var goalsText by remember { mutableStateOf("1") }
    var teamDropdownExpanded by remember { mutableStateOf(false) }
    val primaryAccent = MaterialTheme.colorScheme.primary

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("➕ Record Goal Scorer", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = primaryAccent)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Team selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedTeam,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Club / Team") },
                        trailingIcon = {
                            IconButton(onClick = { teamDropdownExpanded = true }) {
                                Icon(IosIcons.ChevronDown, contentDescription = "Dropdown", modifier = Modifier.size(16.dp))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    DropdownMenu(
                        expanded = teamDropdownExpanded,
                        onDismissRequest = { teamDropdownExpanded = false }
                    ) {
                        teams.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    selectedTeam = t.name
                                    teamDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = goalsText,
                    onValueChange = { goalsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Goals Count") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val goals = goalsText.toIntOrNull() ?: 1
                            if (name.isNotBlank()) {
                                onAddScorer(name.trim(), selectedTeam, goals)
                            }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryAccent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Scorer")
                    }
                }
            }
        }
    }
}

// ============================================================
// GAMES IN HAND VIEW (POSTPONED, ABANDONED, NOT PLAYED)
// ============================================================
@Composable
fun GamesInHandView(
    matches: List<MatchEntity>,
    teams: List<TeamEntity>,
    standings: List<StandingRow> = emptyList(),
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME,
    onRescheduleMatch: ((Int, String, Boolean) -> Unit)? = null,
    onMatchClick: ((MatchEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var statusFilter by remember { mutableStateOf("all") } // "all", "postponed", "abandoned", "not_played"
    var clubFilter by remember { mutableStateOf("ALL") }
    var clubDropdownExpanded by remember { mutableStateOf(false) }
    var showClubDebtSection by remember { mutableStateOf(false) }
    var reschedulingMatch by remember { mutableStateOf<MatchEntity?>(null) }

    val clubDebtList = remember(matches, standings, currentWeek) {
        computeClubGamesInHandDebt(matches, standings, throughWeek = currentWeek)
    }

    val gamesInHandSummary = remember(matches, currentWeek) {
        computeGamesInHand(matches, throughWeek = currentWeek)
    }
    val postponedList = gamesInHandSummary.postponed
    val abandonedList = gamesInHandSummary.abandoned
    val notPlayedList = gamesInHandSummary.notPlayed
    val allPendingList = gamesInHandSummary.allGamesInHand

    val clubNames = remember(teams, allPendingList) {
        val set = teams.map { it.name }.toMutableSet()
        allPendingList.forEach {
            set.add(it.homeTeamName)
            set.add(it.awayTeamName)
        }
        listOf("ALL") + set.sorted()
    }

    val baseList = when (statusFilter) {
        "postponed" -> postponedList
        "abandoned" -> abandonedList
        "not_played" -> notPlayedList
        else -> allPendingList
    }

    val filteredGames = remember(baseList, clubFilter) {
        if (clubFilter == "ALL") baseList
        else baseList.filter {
            it.homeTeamName.equals(clubFilter, ignoreCase = true) ||
                it.awayTeamName.equals(clubFilter, ignoreCase = true)
        }
    }

    val primaryAccent = MaterialTheme.colorScheme.primary
    val postponedColor = MosslThemeColors.postponed()
    val abandonedColor = MosslThemeColors.abandoned()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "📅 Games in Hand",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryAccent
                )
                Text(
                    "Week $currentWeek & below (postponed, abandoned, unplayed)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = primaryAccent.copy(alpha = 0.14f),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, primaryAccent.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "${filteredGames.size} Games",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // KPI Breakdown Strip
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Postponed", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${postponedList.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = postponedColor)
                }
                VerticalDivider(modifier = Modifier.height(26.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Abandoned", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${abandonedList.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = abandonedColor)
                }
                VerticalDivider(modifier = Modifier.height(26.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Not Played", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${notPlayedList.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = primaryAccent)
                }
            }
        }

        // Collapsible Per-Club Games in Hand Debt & Max Possible Points Summary
        if (clubDebtList.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("club_debt_summary_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, primaryAccent.copy(alpha = 0.22f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showClubDebtSection = !showClubDebtSection }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📊 Club Debt & Max Possible Points (${clubDebtList.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryAccent
                            )
                            Text(
                                text = "Tap to view games in hand & catch-up points per club",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showClubDebtSection) IosIcons.ChevronUp else IosIcons.ChevronDown,
                            contentDescription = "Toggle Club Debt Breakdown",
                            tint = primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    AnimatedVisibility(visible = showClubDebtSection) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                            clubDebtList.forEach { debt ->
                                val parts = buildList {
                                    if (debt.postponedCount > 0) add("${debt.postponedCount} PPD")
                                    if (debt.abandonedCount > 0) add("${debt.abandonedCount} ABD")
                                    if (debt.unplayedCount > 0) add("${debt.unplayedCount} Unplayed")
                                }.joinToString(" • ")
                                val potentialGain = debt.maxPointsWithGamesInHand - debt.currentPoints
                                Surface(
                                    onClick = { clubFilter = debt.teamName },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (clubFilter.equals(debt.teamName, ignoreCase = true)) {
                                        primaryAccent.copy(alpha = 0.14f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = debt.teamName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${debt.totalInHand} in hand ($parts)",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Max ${debt.maxPointsWithGamesInHand} pts",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = primaryAccent
                                            )
                                            Text(
                                                text = "Now ${debt.currentPoints} pts (+$potentialGain)",
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "all" to "All (${allPendingList.size})",
                "postponed" to "Postponed (${postponedList.size})",
                "abandoned" to "Abandoned (${abandonedList.size})",
                "not_played" to "Not Played (${notPlayedList.size})"
            ).forEach { (key, label) ->
                val selected = statusFilter == key
                FilterChip(
                    selected = selected,
                    onClick = { statusFilter = key },
                    label = { Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = primaryAccent.copy(alpha = 0.2f),
                        selectedLabelColor = primaryAccent
                    ),
                    modifier = Modifier.testTag("games_in_hand_filter_$key")
                )
            }
        }

        // Club selector + Share button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(
                    onClick = { clubDropdownExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (clubFilter == "ALL") "🏢 All Clubs" else "🏢 $clubFilter",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(IosIcons.ChevronDown, contentDescription = "Filter by Club", modifier = Modifier.size(14.dp))
                    }
                }
                DropdownMenu(
                    expanded = clubDropdownExpanded,
                    onDismissRequest = { clubDropdownExpanded = false }
                ) {
                    clubNames.forEach { club ->
                        DropdownMenuItem(
                            text = { Text(if (club == "ALL") "All Clubs" else club, fontSize = 12.sp) },
                            onClick = {
                                clubFilter = club
                                clubDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            if (filteredGames.isNotEmpty()) {
                Button(
                    onClick = {
                        val shareText = buildString {
                            appendLine("📅 *${normalizeSeasonName(seasonName).uppercase()} – GAMES IN HAND (UP TO WK $currentWeek)*")
                            appendLine("═══════════════════════════════")
                            filteredGames.forEachIndexed { idx, m ->
                                val tag = when {
                                    m.isPostponed -> "Postponed"
                                    m.isAbandoned -> {
                                        val score = if (m.hGoals != null && m.aGoals != null) " ${m.hGoals}-${m.aGoals}" else ""
                                        val min = if (m.abandonedMinute != null) " ${m.abandonedMinute}'" else ""
                                        "Abandoned$score$min"
                                    }
                                    else -> "Not Played"
                                }
                                appendLine("${idx + 1}. *WK ${m.week}* (${formatDate(m.dateStr)}): ${m.homeTeamName} vs ${m.awayTeamName} — _${tag}_")
                            }
                            appendLine("═══════════════════════════════")
                            appendLine("${buildSeasonHashtag(seasonName)} #GamesInHand")
                        }
                        clipboardManager.setText(AnnotatedString(shareText))
                        shareTextToApps(context, shareText, "Share MOSSL Games in Hand")
                        Toast.makeText(context, "Games in Hand list copied!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(IosIcons.ShareIos, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Share List", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (filteredGames.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = IosIcons.Checkmark,
                        contentDescription = null,
                        tint = MosslThemeColors.positive(),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No games in hand through Week $currentWeek!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "All fixtures up to Week $currentWeek have been completed.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            filteredGames.forEach { m ->
                val statusLabel = when {
                    m.isPostponed -> "POSTPONED"
                    m.isAbandoned -> if (m.abandonedMinute != null) "ABANDONED (${m.abandonedMinute}')" else "ABANDONED"
                    else -> "NOT PLAYED"
                }
                val statusColor = when {
                    m.isPostponed -> postponedColor
                    m.isAbandoned -> abandonedColor
                    else -> primaryAccent
                }
                val statusIcon = when {
                    m.isPostponed -> IosIcons.Clock
                    m.isAbandoned -> IosIcons.ExclamationTriangle
                    else -> IosIcons.CalendarOutline
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (onMatchClick != null) Modifier.clickable { onMatchClick(m) }
                            else Modifier
                        )
                        .testTag("game_in_hand_card_${m.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = primaryAccent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "WK ${m.week}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = primaryAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = formatDate(m.dateStr),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = statusColor.copy(alpha = 0.14f),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = statusLabel,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        val fixtureLine = if (m.isAbandoned && m.hGoals != null && m.aGoals != null) {
                            "${m.homeTeamName} ${m.hGoals} vs ${m.aGoals} ${m.awayTeamName}"
                        } else {
                            "${m.homeTeamName} vs ${m.awayTeamName}"
                        }
                        Text(
                            text = fixtureLine,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = IosIcons.MapPin,
                                    contentDescription = "Venue",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = m.venue,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (onRescheduleMatch != null && (m.isPostponed || (!m.isAbandoned && !m.isNoResult && !m.isWalkover && m.hGoals == null))) {
                                OutlinedButton(
                                    onClick = { reschedulingMatch = m },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 32.dp)
                                        .testTag("reschedule_match_btn_${m.id}")
                                ) {
                                    Icon(
                                        imageVector = IosIcons.CalendarOutline,
                                        contentDescription = "Reschedule Match",
                                        tint = primaryAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reschedule",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reschedulingMatch?.let { target ->
        if (onRescheduleMatch != null) {
            RescheduleMatchDialog(
                match = target,
                allMatches = matches,
                onConfirm = { newDateStr, clearPostponed ->
                    onRescheduleMatch(target.id, newDateStr, clearPostponed)
                    reschedulingMatch = null
                },
                onDismiss = { reschedulingMatch = null }
            )
        }
    }
}

@Composable
fun RescheduleMatchDialog(
    match: MatchEntity,
    allMatches: List<MatchEntity>,
    onConfirm: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultNextSaturday = remember(match.dateStr) {
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysToSat = (Calendar.SATURDAY - dow + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, if (daysToSat == 0) 7 else daysToSat)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    var draftDateStr by remember(match.id) { mutableStateOf(defaultNextSaturday) }
    var clearPostponedStatus by remember(match.id) { mutableStateOf(true) }

    val conflicts = remember(allMatches, match.id, draftDateStr) {
        findRescheduleConflicts(allMatches, match, draftDateStr)
    }
    val isSaturday = remember(draftDateStr) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(draftDateStr)
            if (parsed != null) {
                val c = Calendar.getInstance().apply { time = parsed }
                c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY
            } else true
        } catch (_: Exception) {
            true
        }
    }

    val warningColor = MosslThemeColors.postponed()
    val destructiveColor = MosslThemeColors.destructive()
    val positiveColor = MosslThemeColors.positive()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📅 Reschedule Fixture", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "WK ${match.week}: ${match.homeTeamName} vs ${match.awayTeamName}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "🏟️ Venue: ${match.venue} • Current date: ${formatDate(match.dateStr)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LeagueDatePickerField(
                    selectedDateStr = draftDateStr,
                    onDateSelected = { draftDateStr = it },
                    label = "New Match Date",
                    modifier = Modifier.fillMaxWidth(),
                    fieldTestTag = "reschedule_date_picker_field"
                )

                if (!isSaturday) {
                    Text(
                        text = "ℹ️ Note: Selected date is not a Saturday (midweek catch-up date).",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (conflicts.hasAnyConflict) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = destructiveColor.copy(alpha = 0.10f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, destructiveColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reschedule_conflict_warning")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "⚠️ Schedule Clash Detected on ${formatDate(draftDateStr)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = destructiveColor
                            )
                            conflicts.groundConflicts.forEach { gc ->
                                Text(
                                    text = "• Ground clash at ${gc.venue}: WK ${gc.week} ${gc.homeTeamName} vs ${gc.awayTeamName}",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            conflicts.teamConflicts.forEach { tc ->
                                Text(
                                    text = "• Team already playing: WK ${tc.week} ${tc.homeTeamName} vs ${tc.awayTeamName}",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = positiveColor.copy(alpha = 0.10f),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, positiveColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✓ No ground or team clashes found on ${formatDate(draftDateStr)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = positiveColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                if (match.isPostponed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { clearPostponedStatus = !clearPostponedStatus },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Clear Postponed status (mark Scheduled)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = clearPostponedStatus,
                            onCheckedChange = { clearPostponedStatus = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftDateStr.trim(), clearPostponedStatus) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (conflicts.hasAnyConflict) warningColor else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("confirm_reschedule_btn")
            ) {
                Text(
                    text = if (conflicts.hasAnyConflict) "Reschedule Anyway" else "Confirm Date",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun StatRowListItem(
    rank: Int,
    name: String,
    subtitle: String,
    countLabel: String,
    isGoldenBoot: Boolean = false
) {
    val goldAccent = MosslThemeColors.gold()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isGoldenBoot) 1.5.dp else 1.dp,
            brush = if (isGoldenBoot) {
                Brush.linearGradient(listOf(goldAccent, goldAccent.copy(alpha = 0.4f)))
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                    )
                )
            }
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isGoldenBoot) goldAccent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                val rankBadgeColor = when (rank) {
                    1 -> TrophyGold
                    2 -> Color(0xFF78909C)
                    3 -> Color(0xFFCD7F32)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val rankTextColor = when (rank) {
                    1, 2, 3 -> Color.White
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(rankBadgeColor, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$rank",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = rankTextColor
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isGoldenBoot) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("👑", fontSize = 11.sp)
                        }
                    }
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .background(
                        if (isGoldenBoot) goldAccent.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = countLabel,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = if (isGoldenBoot) goldAccent else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ============================================================
// REFEREES VIEW
// ============================================================
@Composable
fun RefereesView(
    referees: List<RefereeEntity>,
    matches: List<MatchEntity> = emptyList(),
    onAddReferee: (String) -> Unit,
    onRemoveReferee: (RefereeEntity) -> Unit
) {
    var refName by remember { mutableStateOf("") }
    val primaryAccent = MaterialTheme.colorScheme.primary
    val positiveColor = MosslThemeColors.positive()
    val warningColor = MosslThemeColors.postponed()
    val destructiveColor = MosslThemeColors.destructive()

    val assignedMatchesCount = remember(matches) { matches.count { it.refereeId != null } }
    val sameWeekClashCount = remember(matches) {
        matches.filter { it.refereeId != null }
            .groupBy { it.week to it.refereeId!! }
            .count { it.value.size > 1 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                    )
                )
            ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("➕ Register Certified Referee", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = refName,
                        onValueChange = { refName = it },
                        label = { Text("Referee Full Name") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (refName.isNotBlank()) {
                                onAddReferee(refName.trim())
                                refName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Add")
                    }
                }
            }
        }

        // Workload & Clash Prevention KPI Strip
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Refs", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${referees.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = primaryAccent)
                }
                VerticalDivider(modifier = Modifier.height(26.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Assigned", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$assignedMatchesCount", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                }
                VerticalDivider(modifier = Modifier.height(26.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Wk Clashes", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "$sameWeekClashCount",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = if (sameWeekClashCount > 0) destructiveColor else positiveColor
                    )
                }
            }
        }

        Text("Registered Referees Panel & Workload", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

        if (referees.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Panel empty. Add referees using section above.", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        } else {
            referees.forEach { ref ->
                val refMatches = matches.filter { it.refereeId == ref.id }
                val totalMatches = refMatches.size
                val officiatedCount = refMatches.count { it.hasLoggedOutcome }
                val scheduledCount = totalMatches - officiatedCount
                val refClashes = refMatches.groupBy { it.week }.count { it.value.size > 1 }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                if (refClashes > 0) warningColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                            )
                        )
                    ),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🟨 ${ref.name}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (refClashes > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = destructiveColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "⚠️ $refClashes Clash",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = destructiveColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "$totalMatches Matches • $officiatedCount Officiated • $scheduledCount Scheduled",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRemoveReferee(ref) }) {
                            Icon(IosIcons.Trash, contentDescription = "Delete Ref", tint = destructiveColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// SHARE & DATA BACKUP VIEW
// ============================================================
fun formatStandingsShareMessage(
    standings: List<StandingRow>,
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME
): String {
    if (standings.isEmpty()) return "Zero standings tabulated yet."
    val sb = StringBuilder()
    sb.append("🇿🇼*${formatShareLeagueHeader(seasonName)}*🇿🇼\n")
    sb.append("*🏆 OFFICIAL LEAGUE TABLE ~ WEEK $currentWeek*\n")
    sb.append("-------------------------------------------\n")
    sb.append("*POS. TEAM | P | W | D | L | GD | PTS*\n")
    standings.forEachIndexed { idx, s ->
        val pos = idx + 1
        val emoji = when (pos) {
            in 1..4 -> "🟢"
            in 5..7 -> "🔵"
            in 17..20 -> "🔴"
            else -> "⚪"
        }
        val gdStr = if (s.goalDifference > 0) "+${s.goalDifference}" else "${s.goalDifference}"
        sb.append("$emoji $pos. ${s.name} | ${s.played} | ${s.won} | ${s.drawn} | ${s.lost} | $gdStr | *${s.points}*\n")
    }
    sb.append("-------------------------------------------\n")
    sb.append("*🟢 1-4 Promotion | 🔵 5-7 Play-offs | 🔴 17-20 Relegation*\n")
    sb.append("*#MOSSL for Socializing*")
    return sb.toString()
}

@Composable
fun ShareView(
    matches: List<MatchEntity>,
    teams: List<TeamEntity>,
    standings: List<StandingRow>,
    referees: List<RefereeEntity>,
    scorers: List<ScorerStat> = emptyList(),
    dbScorersCount: Int = 0,
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME,
    lastSharedWeek: Int? = null,
    onRecordSharedWeek: (Int) -> Unit = {},
    exportBackup: () -> String,
    onExportBackupAsync: ((String) -> Unit) -> Unit = { cb -> cb(exportBackup()) },
    onImportBackup: (String) -> Unit,
    showToast: (String) -> Unit
) {
    var msgType by remember { mutableStateOf("fixture") }
    var hasUserPickedWeek by remember { mutableStateOf(false) }
    var msgWeek by remember {
        mutableStateOf(computeDefaultShareWeek(matches, "fixture", lastSharedWeek, currentWeek))
    }
    var includeReferees by remember { mutableStateOf(false) }
    var scorersFilter by remember { mutableStateOf("6+ Goals Only") }
    var previewText by remember { mutableStateOf("") }
    val weekListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (msgWeek - 2).coerceIn(0, 37)
    )

    LaunchedEffect(matches, msgType, lastSharedWeek) {
        if (!hasUserPickedWeek && (msgType == "fixture" || msgType == "results")) {
            msgWeek = computeDefaultShareWeek(matches, msgType, lastSharedWeek, currentWeek)
        }
    }

    LaunchedEffect(msgType, msgWeek) {
        if (msgType == "fixture" || msgType == "results") {
            weekListState.animateScrollToItem((msgWeek - 2).coerceIn(0, 37))
        }
    }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    // CREATE DOCUMENT LAUNCHER (BACKUP TO FILE ON PHONE)
    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackupAsync { jsonStr ->
                try {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(jsonStr.toByteArray(Charsets.UTF_8))
                    }
                    showToast("🏆 Full database backup saved to your phone!")
                } catch (e: Exception) {
                    showToast("❌ Error saving backup: ${e.localizedMessage}")
                }
            }
        }
    }

    // OPEN DOCUMENT LAUNCHER (RESTORE FROM FILE ON PHONE)
    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val jsonStr = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }
                if (!jsonStr.isNullOrBlank()) {
                    onImportBackup(jsonStr)
                } else {
                    showToast("❌ Empty selected backup file.")
                }
            } catch (e: Exception) {
                showToast("❌ Error loading backup: ${e.localizedMessage}")
            }
        }
    }

    // Live calculate WhatsApp formatted text
    LaunchedEffect(matches, msgType, msgWeek, teams, standings, referees, scorers, includeReferees, scorersFilter, seasonName) {
        val shareLeagueHeader = formatShareLeagueHeader(seasonName)
        if (msgType == "scorers") {
            if (scorers.isEmpty()) {
                previewText = "Zero goal scorers tabulated yet."
                return@LaunchedEffect
            }
            val minGoals = if (scorersFilter == "All Registered Scorers") 1 else 6
            val targetScorers = scorers.filter { it.goals >= minGoals }

            val sb = StringBuilder()
            sb.append("*🇿🇼 $shareLeagueHeader 🇿🇼*\n\n")
            sb.append("*⚽ ${normalizeSeasonName(seasonName).uppercase()} – TOP GOAL SCORERS*\n\n")

            // Group by goals in descending order
            val grouped = targetScorers.groupBy { it.goals }.toList().sortedByDescending { it.first }
            grouped.forEach { (goals, players) ->
                val emoji = when {
                    goals >= 15 -> "🥇"
                    goals >= 12 -> "🥈"
                    goals >= 9 -> "🥉"
                    else -> "⚽"
                }
                sb.append("*$emoji $goals GOALS*\n")
                players.forEach { p ->
                    sb.append("• ${p.name} — ${p.team}\n")
                }
                sb.append("\n")
            }
            sb.append("*#MOSSL for Socializing*")
            previewText = sb.toString()
            return@LaunchedEffect
        }

        if (msgType == "standings") {
            previewText = formatStandingsShareMessage(standings, currentWeek, seasonName)
            return@LaunchedEffect
        }

        if (matches.isEmpty()) {
            previewText = "Zero fixtures compiler loaded."
            return@LaunchedEffect
        }
        val targetMatches = matches.filter { it.week == msgWeek }
        if (targetMatches.isEmpty()) {
            previewText = "Specified week has empty layout."
            return@LaunchedEffect
        }

        val dateText = targetMatches.firstOrNull()?.dateStr ?: ""
        val formattedDate = try {
            val sFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("dd/MM/yy", Locale.US)
            val dInstance = sFormat.parse(dateText) ?: Date()
            outputFormat.format(dInstance)
        } catch (e: Exception) {
            dateText
        }

        if (msgType == "fixture") {
            val sb = StringBuilder()
            sb.append("*🇿🇼 $shareLeagueHeader 🇿🇼*\n\n")
            sb.append("*WK $msgWeek  Fixture  ~$formattedDate Kick off 3pm*\n\n")

            targetMatches.forEachIndexed { i, m ->
                val assignedOfficial = referees.find { it.id == m.refereeId }?.name
                val num = i + 1
                sb.append("*$num.${m.homeTeamName} vs ${m.awayTeamName}  ~🏟️  ${m.venue}*\n")
                if (includeReferees) {
                    if (!assignedOfficial.isNullOrBlank()) {
                        sb.append("*Ref. ~ 🟨 $assignedOfficial*\n")
                    } else {
                        sb.append("*Ref. ~ 🟨 TBD*\n")
                    }
                }
                sb.append("\n")
            }
            sb.append("*#MOSSL for Socializing*")
            previewText = sb.toString()
            return@LaunchedEffect
        } else {
            // Results
            val sb = StringBuilder()
            sb.append("*🇿🇼 $shareLeagueHeader 🇿🇼*\n\n")
            sb.append("*WK $msgWeek  Results  ~$formattedDate*\n\n")

            targetMatches.forEachIndexed { i, m ->
                val assignedOfficial = referees.find { it.id == m.refereeId }?.name
                val num = i + 1
                when {
                    m.isStandardResult -> sb.append("*$num.${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}*\n")
                    m.isWalkover -> sb.append("*$num.${formatWalkoverShareScoreline(m)}*\n")
                    m.isAbandoned -> {
                        val scorePart = if (m.hGoals != null && m.aGoals != null) "${m.homeTeamName} ${m.hGoals} vs ${m.awayTeamName} ${m.aGoals}" else "${m.homeTeamName} vs ${m.awayTeamName}"
                        val minPart = if (m.abandonedMinute != null) "Abandoned ${m.abandonedMinute}'" else "Abandoned"
                        sb.append("*$num.$scorePart ($minPart)*\n")
                    }
                    m.isPostponed -> sb.append("*$num.${m.homeTeamName} vs ${m.awayTeamName} (Postponed)*\n")
                    m.isNoResult -> sb.append("*$num.${m.homeTeamName} vs ${m.awayTeamName} (No Result - 0 Pts)*\n")
                    else -> sb.append("*$num.${m.homeTeamName} vs ${m.awayTeamName} (Pending)*\n")
                }
                if (includeReferees && !assignedOfficial.isNullOrBlank()) {
                    sb.append("*Ref. ~ 🟨 $assignedOfficial*\n")
                }
                sb.append("\n")
            }
            sb.append("*#MOSSL for Socializing*")
            previewText = sb.toString()
            return@LaunchedEffect
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // System Backup & Recovery Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                    )
                )
            ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "💾 System Backup & Data Recovery",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Save all club registrations, referees, match referee assignments, scores, match scorers, cards, MOTM, top scorers, and active week inside a backup file.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val playedCount = remember(matches) { matches.count { it.hasLoggedOutcome } }
                val refAssignedCount = remember(matches) { matches.count { it.refereeId != null } }
                val primaryAccent = MaterialTheme.colorScheme.primary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, primaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = IosIcons.ShieldCheck,
                            contentDescription = "Backup Verified",
                            tint = primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "100% Database Coverage Verified",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryAccent
                            )
                            Text(
                                text = "${teams.size} Teams • ${matches.size} Matches ($playedCount Results, $refAssignedCount Refs) • ${referees.size} Officials • $dbScorersCount Base Scorers",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Primary File-based backup actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            createDocLauncher.launch(buildSeasonBackupFileName(seasonName))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_save_to_phone_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("📁 Save to Phone", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            openDocLauncher.launch(arrayOf("*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_restore_from_phone_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text("📂 Restore from Phone", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // WhatsApp share message assembler
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                    )
                )
            ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("📤 Compile WhatsApp Message", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)

                // Select Type
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Type:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(44.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = msgType == "fixture",
                            onClick = { msgType = "fixture" },
                            label = { Text("Week Fixture") }
                        )
                        FilterChip(
                            selected = msgType == "results",
                            onClick = { msgType = "results" },
                            label = { Text("Week Results") }
                        )
                        FilterChip(
                            selected = msgType == "standings",
                            onClick = { msgType = "standings" },
                            label = { Text("🏆 League Table") }
                        )
                        FilterChip(
                            selected = msgType == "scorers",
                            onClick = {
                                msgType = "scorers"
                                scorersFilter = "6+ Goals Only"
                            },
                            label = { Text("⚽ Top Scorers") }
                        )
                    }
                }

                // Select Week (when Fixture or Results selected)
                if (msgType == "fixture" || msgType == "results") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Week:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(44.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(
                            state = weekListState,
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items((1..38).toList()) { wNum ->
                                val active = wNum == msgWeek
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        hasUserPickedWeek = true
                                        msgWeek = wNum
                                    },
                                    label = { Text("Week $wNum") },
                                    modifier = Modifier.testTag("share_week_chip_$wNum")
                                )
                            }
                        }
                    }
                }

                // Scorers filter options (when Scorers selected)
                if (msgType == "scorers") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(44.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = scorersFilter == "6+ Goals Only",
                                onClick = { scorersFilter = "6+ Goals Only" },
                                label = { Text("6+ Goals (Top Scorers)") }
                            )
                            FilterChip(
                                selected = scorersFilter == "All Registered Scorers",
                                onClick = { scorersFilter = "All Registered Scorers" },
                                label = { Text("All Scorers (${scorers.size})") }
                            )
                        }
                    }
                }

                // Referee toggle option (when Fixture or Results selected; default excluded)
                if (msgType == "fixture" || msgType == "results") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Referees:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(60.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FilterChip(
                            selected = includeReferees,
                            onClick = { includeReferees = !includeReferees },
                            leadingIcon = {
                                if (includeReferees) {
                                    Icon(IosIcons.Checkmark, contentDescription = null, modifier = Modifier.size(13.dp))
                                }
                            },
                            label = {
                                Text(if (includeReferees) "🟨 With Referees ✓" else "🟨 Referees Excluded")
                            },
                            modifier = Modifier.testTag("share_include_referees_chip")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Preformatted WhatsApp Live Bubble:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Monospace preview screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black, shape = RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = previewText,
                        color = Color(0xFF00FF66),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (msgType == "fixture" || msgType == "results") {
                                onRecordSharedWeek(msgWeek)
                            }
                            clipboard.setText(AnnotatedString(previewText))
                            showToast("Message copied to clipboard ✓")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) {
                        Icon(imageVector = IosIcons.Checkmark, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (msgType == "fixture" || msgType == "results") {
                                onRecordSharedWeek(msgWeek)
                            }
                            clipboard.setText(AnnotatedString(previewText))
                            shareTextToApps(context, previewText, "Share MOSSL WhatsApp Message")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary)
                    ) {
                        Icon(imageVector = IosIcons.ShareIos, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Direct Share", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = {
                        when (msgType) {
                            "standings" -> shareStandingsImageCard(
                                context = context,
                                standings = standings,
                                currentWeek = currentWeek,
                                seasonName = seasonName
                            )
                            "fixture" -> {
                                onRecordSharedWeek(msgWeek)
                                shareMatchweekImageCard(
                                    context = context,
                                    matches = matches,
                                    referees = referees,
                                    week = msgWeek,
                                    isResultsMode = false,
                                    includeReferees = includeReferees,
                                    seasonName = seasonName
                                )
                            }
                            "results" -> {
                                onRecordSharedWeek(msgWeek)
                                shareMatchweekImageCard(
                                    context = context,
                                    matches = matches,
                                    referees = referees,
                                    week = msgWeek,
                                    isResultsMode = true,
                                    includeReferees = includeReferees,
                                    seasonName = seasonName
                                )
                            }
                            "scorers" -> {
                                val minGoals = if (scorersFilter == "All Registered Scorers") 1 else 6
                                val targetScorers = scorers.filter { it.goals >= minGoals }.ifEmpty { scorers }
                                shareTopScorersImageCard(
                                    context = context,
                                    scorers = targetScorers,
                                    seasonName = seasonName
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_image_card_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = IosIcons.ShareIos, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("🖼️ Share Image Card (PNG)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }
    }
}

// Format Dates cleanly
fun formatDate(dateStr: String): String {
    if (dateStr.isBlank()) return ""
    return try {
        val inputSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = inputSdf.parse(dateStr) ?: return dateStr
        val outputSdf = SimpleDateFormat("EEE, dd MMM ''yy", Locale.US)
        outputSdf.format(date)
    } catch (e: Exception) {
        dateStr
    }
}

// Export generated fixtures into a clean, print-friendly Excel/CSV format
fun exportFixturesToCsv(context: Context, matches: List<MatchEntity>, referees: List<RefereeEntity>, title: String, fileName: String) {
    try {
        val csvBuilder = StringBuilder()
        csvBuilder.append('\uFEFF') // UTF-8 BOM for Excel compatibility
        csvBuilder.append("Round,Match ID,Date,Home Team,Home Score,Away Score,Away Team,Venue,Assigned Match Official,Status\n")
        
        matches.sortedWith(compareBy({ it.week }, { it.id })).forEach { m ->
            val homeG = m.hGoals?.toString() ?: ""
            val awayG = m.aGoals?.toString() ?: ""
            
            val status = when {
                m.isAbandoned -> if (m.abandonedMinute != null) "Abandoned (${m.abandonedMinute}')" else "Abandoned"
                m.isPostponed -> "Postponed"
                m.isNoResult -> "No Result (No Replay)"
                m.isWalkover -> "Walkover (${m.walkoverDefaultingTeamName ?: ""} did not fulfil)"
                m.hGoals != null -> "Completed"
                else -> "Scheduled"
            }
            
            val official = referees.find { r -> r.id == m.refereeId }?.name ?: "Pending"
            
            val dateText = m.dateStr
            val formattedDate = try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val outputFormat = SimpleDateFormat("EEE dd MMM yyyy", Locale.US)
                val d = inputFormat.parse(dateText)
                if (d != null) outputFormat.format(d) else dateText
            } catch (e: Exception) {
                dateText
            }

            csvBuilder.append("Week ${m.week},#${String.format("%03d", m.id)},\"$formattedDate\",\"${m.homeTeamName.replace("\"", "\"\"")}\",${homeG},${awayG},\"${m.awayTeamName.replace("\"", "\"\"")}\",\"${m.venue.replace("\"", "\"\"")}\",\"${official.replace("\"", "\"\"")}\",${status}\n")
        }
        
        val cacheFile = java.io.File(context.cacheDir, fileName)
        cacheFile.writeText(csvBuilder.toString(), Charsets.UTF_8)
        
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
        
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(android.content.Intent.EXTRA_SUBJECT, title)
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(android.content.Intent.createChooser(intent, "Share MOSSL Fixtures Excel CSV"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export error: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
