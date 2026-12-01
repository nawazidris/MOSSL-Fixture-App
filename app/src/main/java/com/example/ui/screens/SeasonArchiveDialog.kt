package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.SeasonArchiveSnapshot
import com.example.formatDate
import com.example.ui.icons.IosIcons
import com.example.ui.theme.MosslThemeColors

@Composable
fun SeasonArchiveDialog(
    archives: List<SeasonArchiveSnapshot>,
    onDeleteArchive: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var expandedArchiveId by remember { mutableStateOf(archives.firstOrNull()?.id) }
    var pendingDelete by remember { mutableStateOf<SeasonArchiveSnapshot?>(null) }

    val primaryAccent = MaterialTheme.colorScheme.primary
    val goldColor = MosslThemeColors.gold()
    val positiveColor = MosslThemeColors.positive()
    val destructiveColor = MosslThemeColors.destructive()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .padding(6.dp)
                .testTag("season_archive_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        goldColor.copy(alpha = 0.6f),
                        primaryAccent.copy(alpha = 0.25f)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📜 Season Archive & Champions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryAccent
                        )
                        Text(
                            text = "Read-only historical snapshots saved automatically before starting a new season",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(IosIcons.XMark, contentDescription = "Close Archive", modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                if (archives.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = IosIcons.TrophyOutline,
                                contentDescription = null,
                                tint = goldColor,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No Archived Seasons Yet",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "When you tap Start New Season after logging matches, your finished season standings, champion, and Golden Boot winner are automatically preserved here.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        archives.forEach { snap ->
                            val isExpanded = expandedArchiveId == snap.id
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    1.dp,
                                    if (isExpanded) goldColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedArchiveId = if (isExpanded) null else snap.id
                                        }
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = snap.seasonName,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Archived ${formatDate(snap.archivedAtDate)} • ${snap.playedMatchesCount} Matches • ${snap.totalGoalsScored} Goals",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { pendingDelete = snap },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = IosIcons.Trash,
                                                contentDescription = "Delete Archive",
                                                tint = destructiveColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Champion & Golden Boot Badges
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = goldColor.copy(alpha = 0.14f),
                                            border = BorderStroke(0.5.dp, goldColor.copy(alpha = 0.4f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text("🏆 CHAMPION", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = goldColor)
                                                Text(
                                                    text = snap.championName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${snap.championPoints} pts • 2nd: ${snap.runnerUpName} (${snap.runnerUpPoints})",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = positiveColor.copy(alpha = 0.12f),
                                            border = BorderStroke(0.5.dp, positiveColor.copy(alpha = 0.35f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text("⚽ GOLDEN BOOT", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = positiveColor)
                                                Text(
                                                    text = snap.goldenBootName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (snap.goldenBootGoals > 0) "${snap.goldenBootGoals} goals (${snap.goldenBootTeam})" else "No scorer records",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (isExpanded) "▲ Hide Final Standings" else "▼ View Final Standings (${snap.standings.size} Clubs)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryAccent
                                    )

                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
                                                .padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("#", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                                                Text("CLUB", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                Text("P", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                Text("W", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                Text("GD", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                                Text("PTS", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                            }
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                            snap.standings.forEachIndexed { idx, row ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("${idx + 1}", fontSize = 10.5.sp, fontWeight = if (idx == 0) FontWeight.ExtraBold else FontWeight.Medium, modifier = Modifier.width(22.dp))
                                                    Text(row.name, fontSize = 10.5.sp, fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text("${row.played}", fontSize = 10.5.sp, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                    Text("${row.won}", fontSize = 10.5.sp, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                    Text("${if (row.goalDifference > 0) "+" else ""}${row.goalDifference}", fontSize = 10.5.sp, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                                    Text("${row.points}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = primaryAccent, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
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
        }
    }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Archived Season?") },
            text = {
                Text("Remove \"${pendingDelete!!.seasonName}\" from Season Archive? This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteArchive(pendingDelete!!.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = destructiveColor)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
