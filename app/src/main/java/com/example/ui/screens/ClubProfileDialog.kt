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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ClubProfileData
import com.example.ClubSplitRecord
import com.example.ScorerStat
import com.example.StandingRow
import com.example.computeClubProfileData
import com.example.data.MatchEntity
import com.example.data.TeamEntity
import com.example.formatDate
import com.example.getTablePositionZoneStyle
import com.example.ui.icons.IosIcons
import com.example.ui.theme.MosslThemeColors

@Composable
fun ClubProfileDialog(
    standing: StandingRow,
    rank: Int,
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    allScorers: List<ScorerStat>,
    onDismiss: () -> Unit,
    onMatchClick: (MatchEntity) -> Unit
) {
    val profile = remember(standing, rank, teams, matches, allScorers) {
        computeClubProfileData(standing, rank, teams, matches, allScorers)
    }
    val isDark = MosslThemeColors.isDark()
    val zoneStyle = getTablePositionZoneStyle(rank, isEvenRow = true, isDarkTheme = isDark)
    val primaryAccent = MaterialTheme.colorScheme.primary
    val positiveColor = MosslThemeColors.positive()
    val destructiveColor = MosslThemeColors.destructive()
    val warningColor = MosslThemeColors.postponed()
    val goldColor = MosslThemeColors.gold()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .padding(6.dp)
                .testTag("club_profile_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        primaryAccent.copy(alpha = 0.55f),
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
                // Header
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
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = (if (zoneStyle.accentColor != Color.Transparent) zoneStyle.accentColor else primaryAccent).copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "POS #$rank • ${zoneStyle.zoneLabel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (zoneStyle.accentColor != Color.Transparent) zoneStyle.accentColor else primaryAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${standing.points} PTS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = profile.teamName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = IosIcons.MapPin,
                                contentDescription = "Home Ground",
                                tint = positiveColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = profile.homeGround,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = IosIcons.XMark,
                            contentDescription = "Close Club Profile",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Last 5 Results (W / D / L Form)
                    ProfileSectionCard(title = "📈 Last 5 Results (Form)") {
                        if (profile.lastFiveForm.isEmpty()) {
                            Text(
                                text = "No completed results recorded yet.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                profile.lastFiveForm.forEach { item ->
                                    val badgeColor = when (item.resultChar) {
                                        'W' -> positiveColor
                                        'D' -> warningColor
                                        else -> destructiveColor
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(badgeColor.copy(alpha = 0.18f))
                                            .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                                            .clickable { onMatchClick(item.match) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.resultChar.toString(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = badgeColor
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            profile.lastFiveForm.reversed().forEach { item ->
                                val badgeColor = when (item.resultChar) {
                                    'W' -> positiveColor
                                    'D' -> warningColor
                                    else -> destructiveColor
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onMatchClick(item.match) }
                                        .padding(vertical = 4.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "WK ${item.match.week} (${if (item.isHome) "H" else "A"}) vs ${item.opponentName}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${item.teamGoals}-${item.opponentGoals} (${item.resultChar})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                }
                            }
                        }
                    }

                    // 2. Home vs Away Split
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SplitRecordCard(
                            title = "🏠 Home",
                            record = profile.homeRecord,
                            accent = positiveColor,
                            modifier = Modifier.weight(1f)
                        )
                        SplitRecordCard(
                            title = "✈️ Away",
                            record = profile.awayRecord,
                            accent = primaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 3. Club Top Scorers & Discipline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileSectionCard(
                            title = "⚽ Top Scorers",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (profile.clubScorers.isEmpty()) {
                                Text(
                                    text = "No scorers logged",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                profile.clubScorers.take(5).forEach { s ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = s.name,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${s.goals}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = goldColor
                                        )
                                    }
                                }
                            }
                        }

                        ProfileSectionCard(
                            title = "🟨🟥 Discipline",
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = warningColor.copy(alpha = 0.16f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("${profile.yellowCardsCount}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = warningColor)
                                        Text("Yellow", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = destructiveColor.copy(alpha = 0.16f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("${profile.redCardsCount}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = destructiveColor)
                                        Text("Red", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            if (profile.topCardedPlayers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                profile.topCardedPlayers.take(3).forEach { (player, badge) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = player,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = badge,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Remaining / Pending Fixtures
                    ProfileSectionCard(title = "📅 Remaining & Pending Fixtures (${profile.remainingFixtures.size})") {
                        if (profile.remainingFixtures.isEmpty()) {
                            Text(
                                text = "All season fixtures completed!",
                                fontSize = 12.sp,
                                color = positiveColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            profile.remainingFixtures.forEach { m ->
                                val isHome = m.homeTeamName.equals(profile.teamName, ignoreCase = true)
                                val opp = if (isHome) m.awayTeamName else m.homeTeamName
                                val tag = when {
                                    m.isPostponed -> "POSTPONED"
                                    m.isAbandoned -> "ABANDONED"
                                    else -> formatDate(m.dateStr)
                                }
                                val tagColor = when {
                                    m.isPostponed -> warningColor
                                    m.isAbandoned -> MosslThemeColors.abandoned()
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Surface(
                                    onClick = { onMatchClick(m) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "WK ${m.week} • ${if (isHome) "HOME" else "AWAY"} vs $opp",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "🏟️ ${m.venue}",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = tag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tagColor,
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SplitRecordCard(
    title: String,
    record: ClubSplitRecord,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
                Text("${record.points} pts", fontSize = 12.sp, fontWeight = FontWeight.Black, color = accent)
            }
            Text(
                text = "P ${record.played} • W ${record.won} • D ${record.drawn} • L ${record.lost}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            val gdSign = if (record.goalDifference > 0) "+" else ""
            Text(
                text = "Goals ${record.goalsFor}:${record.goalsAgainst} (GD $gdSign${record.goalDifference})",
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
