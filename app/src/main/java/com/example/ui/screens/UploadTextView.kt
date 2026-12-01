package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.IosSectionHeader
import com.example.ui.components.IosSegmentedControl
import com.example.ui.icons.IosIcons
import com.example.ui.theme.MosslThemeColors

@Composable
fun UploadTextView(
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    currentWeek: Int,
    onApplyMatches: (List<TextImportParser.ParsedMatchUpdate>, (Int) -> Unit) -> Unit,
    onApplyScorers: (List<TextImportParser.ParsedScorerUpdate>, Boolean, (Int) -> Unit) -> Unit,
    onApplyReferees: (List<String>, (Int) -> Unit) -> Unit,
    showToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var importMode by remember { mutableStateOf("results") } // "results", "scorers", "officials"
    var rawText by remember { mutableStateOf("") }
    var targetWeek by remember(currentWeek) { mutableStateOf(currentWeek) }
    var autoDetectWeek by remember { mutableStateOf(true) }
    var replaceScorerTotals by remember { mutableStateOf(true) }
    var weekMenuExpanded by remember { mutableStateOf(false) }

    val openTextFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader().use { it.readText() }
                }
                if (!content.isNullOrBlank()) {
                    rawText = content
                    showToast("Text file loaded — review parsed preview below")
                } else {
                    showToast("Selected file is empty")
                }
            } catch (e: Exception) {
                showToast("Error reading file: ${e.localizedMessage}")
            }
        }
    }

    val matchPreview = remember(rawText, importMode, targetWeek, autoDetectWeek, teams, matches) {
        if (importMode == "results" && rawText.isNotBlank()) {
            TextImportParser.parseMatchResultsText(
                rawText = rawText,
                teams = teams,
                matches = matches,
                defaultWeek = targetWeek,
                autoDetectWeek = autoDetectWeek
            )
        } else null
    }

    val scorerPreview = remember(rawText, importMode, teams) {
        if (importMode == "scorers" && rawText.isNotBlank()) {
            TextImportParser.parseTopScorersText(rawText = rawText, teams = teams)
        } else null
    }

    val refereePreview = remember(rawText, importMode) {
        if (importMode == "officials" && rawText.isNotBlank()) {
            TextImportParser.parseRefereesText(rawText = rawText)
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IosSectionHeader(title = "Upload & Batch Update via Text")

        IosGroupedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste WhatsApp league messages, CSV rows, or upload a .txt / .csv file to batch-update match scores, goalscorers, or officials.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IosSegmentedControl(
                    options = listOf(
                        "results" to "Results",
                        "scorers" to "Top Scorers",
                        "officials" to "Referees"
                    ),
                    selectedOption = importMode,
                    onOptionSelected = { importMode = it }
                )

                // Mode-specific options
                if (importMode == "results") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                onClick = { weekMenuExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("upload_week_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Default: Week $targetWeek",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        imageVector = IosIcons.ChevronDown,
                                        contentDescription = "Select Default Week",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = weekMenuExpanded,
                                onDismissRequest = { weekMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                (1..38).forEach { wk ->
                                    DropdownMenuItem(
                                        text = { Text("Week $wk", fontSize = 13.sp) },
                                        onClick = {
                                            targetWeek = wk
                                            weekMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        FilterChip(
                            selected = autoDetectWeek,
                            onClick = { autoDetectWeek = !autoDetectWeek },
                            label = {
                                Text(
                                    text = if (autoDetectWeek) "Auto-detect Week" else "Locked Wk $targetWeek",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = if (autoDetectWeek) {
                                {
                                    Icon(
                                        imageVector = IosIcons.Checkmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            } else null
                        )
                    }
                } else if (importMode == "scorers") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = replaceScorerTotals,
                            onClick = { replaceScorerTotals = true },
                            label = { Text("Set Total Goals", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !replaceScorerTotals,
                            onClick = { replaceScorerTotals = false },
                            label = { Text("Add to Existing", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Upload File / Paste / Sample / Clear Toolbar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            openTextFileLauncher.launch(arrayOf("text/*", "text/plain", "text/csv", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(IosIcons.UploadDoc, contentDescription = "Upload Text File", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload File", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = {
                            val clip = clipboard.getText()?.text ?: ""
                            if (clip.isNotBlank()) {
                                rawText = clip
                                showToast("Pasted from clipboard")
                            } else {
                                showToast("Clipboard is empty")
                            }
                        },
                        modifier = Modifier
                            .weight(0.95f)
                            .height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(IosIcons.Clipboard, contentDescription = "Paste", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paste", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            rawText = when (importMode) {
                                "results" -> """
                                    WK $targetWeek Results
                                    Prison Warriors 2 - 1 Safeguard Stars
                                    Goals: Moyo 18', Chikwanda 74'
                                    Ref. ~ Mr Nyahunda
                                    Flesk FC 3 vs ZRP Masvingo 1
                                    Steers FC vs Cotrad (DPC)
                                """.trimIndent()
                                "scorers" -> """
                                    *⚽ 12 GOALS*
                                    • Tatenda Moyo — Flesk FC
                                    Brian Chikwanda - Tango FC - 10
                                    John Sithole (Prison Warriors) 8 goals
                                """.trimIndent()
                                else -> """
                                    Mr Nyahunda
                                    Mr Kante
                                    Mr Nangi
                                """.trimIndent()
                            }
                        },
                        modifier = Modifier.height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Text("Sample", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    if (rawText.isNotBlank()) {
                        IconButton(
                            onClick = { rawText = "" },
                            modifier = Modifier
                                .size(38.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(IosIcons.XMark, contentDescription = "Clear Text", modifier = Modifier.size(15.dp))
                        }
                    }
                }

                // Text Input Area
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = {
                        Text(
                            when (importMode) {
                                "results" -> "Match Results Text (supports WhatsApp & CSV)"
                                "scorers" -> "Top Goal Scorers Text"
                                else -> "Referees / Match Officials List"
                            },
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            when (importMode) {
                                "results" -> "e.g.\nWK 24 Results\nPrison Warriors 2 - 1 Safeguard Stars\nGoals: Moyo 18', Banda 62'\nFlesk FC 1 vs Cotrad 1\nTango FC vs Exor Stars (DPC)"
                                "scorers" -> "e.g.\nTatenda Moyo - Flesk FC - 12\nBrian Chikwanda, Tango FC, 10\nor paste WhatsApp Top Scorers"
                                else -> "e.g.\nMr Nyahunda\nMr Kante\nRef. ~ Mr Mutande"
                            },
                            fontSize = 11.5.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp, max = 260.dp)
                        .testTag("upload_text_input"),
                    maxLines = 14
                )
            }
        }

        // Live Parsed Preview & Apply Section
        if (rawText.isNotBlank()) {
            IosSectionHeader(title = "Parsed Preview")

            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (importMode) {
                        "results" -> {
                            val preview = matchPreview!!
                            if (preview.updates.isEmpty() && preview.warnings.isEmpty()) {
                                Text(
                                    "No match results detected yet. Check format or default week.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                preview.updates.forEach { u ->
                                    PreviewItemRow(
                                        title = "Wk ${u.week}: ${u.homeTeamName} vs ${u.awayTeamName}",
                                        badge = when {
                                            u.isClearScore -> "CLEAR (DPC)"
                                            u.isPostponed -> "POSTPONED"
                                            u.isNoResult -> "NO RESULT (0 PTS)"
                                            u.isWalkover -> "WALKOVER ${u.hGoals ?: 0}-${u.aGoals ?: 0}"
                                            u.isAbandoned -> buildString {
                                                append("ABD")
                                                if (u.hGoals != null && u.aGoals != null) append(" ${u.hGoals}-${u.aGoals}")
                                                if (u.abandonedMinute != null) append(" (${u.abandonedMinute}')")
                                            }
                                            else -> "${u.hGoals} - ${u.aGoals}"
                                        },
                                        subtitle = buildString {
                                            if (u.scorers.isNotEmpty()) append("Goals: ${u.scorers.size}  ")
                                            if (u.yellows.isNotEmpty()) append("YC: ${u.yellows.size}  ")
                                            if (u.reds.isNotEmpty()) append("RC: ${u.reds.size}  ")
                                            if (!u.refereeName.isNullOrBlank()) append("Ref: ${u.refereeName}  ")
                                            if (u.motm.isNotBlank()) append("MOTM: ${u.motm}")
                                        }.trim(),
                                        isDestructive = u.isClearScore || u.isAbandoned || u.isNoResult
                                    )
                                }
                                preview.warnings.forEach { w ->
                                    PreviewWarningRow(w)
                                }

                                if (preview.updates.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            onApplyMatches(preview.updates) { count ->
                                                showToast("Updated $count match record(s) ✓")
                                                rawText = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("apply_upload_results_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Icon(IosIcons.Checkmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Apply ${preview.updates.size} Match Update${if (preview.updates.size == 1) "" else "s"}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        "scorers" -> {
                            val preview = scorerPreview!!
                            if (preview.updates.isEmpty() && preview.warnings.isEmpty()) {
                                Text(
                                    "No goal scorers detected yet.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                preview.updates.forEach { u ->
                                    PreviewItemRow(
                                        title = u.playerName,
                                        badge = "${u.goals} Gls",
                                        subtitle = u.teamName,
                                        isDestructive = u.goals == 0
                                    )
                                }
                                preview.warnings.forEach { w ->
                                    PreviewWarningRow(w)
                                }

                                if (preview.updates.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            onApplyScorers(preview.updates, replaceScorerTotals) { count ->
                                                showToast("Updated $count top scorer record(s) ✓")
                                                rawText = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("apply_upload_scorers_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Icon(IosIcons.Checkmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Apply ${preview.updates.size} Scorer Update${if (preview.updates.size == 1) "" else "s"}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            val preview = refereePreview!!
                            if (preview.names.isEmpty() && preview.warnings.isEmpty()) {
                                Text(
                                    "No referee names detected yet.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                preview.names.forEach { rName ->
                                    PreviewItemRow(
                                        title = rName,
                                        badge = "Official",
                                        subtitle = "Add to Match Officials if new"
                                    )
                                }
                                preview.warnings.forEach { w ->
                                    PreviewWarningRow(w)
                                }

                                if (preview.names.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            onApplyReferees(preview.names) { added ->
                                                showToast("Added $added new referee(s) ✓")
                                                rawText = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("apply_upload_refs_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Icon(IosIcons.Checkmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Import ${preview.names.size} Referee${if (preview.names.size == 1) "" else "s"}",
                                            fontWeight = FontWeight.Bold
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
    }
}

@Composable
private fun PreviewItemRow(
    title: String,
    badge: String,
    subtitle: String = "",
    isDestructive: Boolean = false
) {
    val destructiveColor = MosslThemeColors.destructive()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            0.5.dp,
            if (isDestructive) destructiveColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isDestructive) destructiveColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Text(
                    text = badge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDestructive) destructiveColor else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviewWarningRow(warning: TextImportParser.ParseWarning) {
    val warnColor = MosslThemeColors.warningText()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = warnColor.copy(alpha = 0.12f),
        border = BorderStroke(0.5.dp, warnColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Line ${warning.lineNumber}: ${warning.reason}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = warnColor
            )
            Text(
                text = warning.lineText,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
