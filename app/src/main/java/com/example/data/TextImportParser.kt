package com.example.data

/**
 * Deterministic text & CSV parser for batch-updating MOSSL 2026 match results,
 * top goal scorers, and match officials from pasted WhatsApp blasts or uploaded .txt/.csv files.
 */
object TextImportParser {

    data class ParsedMatchUpdate(
        val matchId: Int,
        val week: Int,
        val homeTeamName: String,
        val awayTeamName: String,
        val hGoals: Int?,
        val aGoals: Int?,
        val isAbandoned: Boolean,
        val abandonedMinute: Int? = null,
        val isPostponed: Boolean = false,
        val isNoResult: Boolean = false,
        val isWalkover: Boolean = false,
        val isClearScore: Boolean = false,
        val scorers: List<Scorer> = emptyList(),
        val yellows: List<Card> = emptyList(),
        val reds: List<Card> = emptyList(),
        val motm: String = "",
        val refereeName: String? = null,
        val sourceLine: String
    )

    data class ParsedScorerUpdate(
        val playerName: String,
        val teamName: String,
        val goals: Int,
        val sourceLine: String
    )

    data class ParseWarning(
        val lineNumber: Int,
        val lineText: String,
        val reason: String
    )

    data class MatchImportPreview(
        val updates: List<ParsedMatchUpdate>,
        val warnings: List<ParseWarning>
    )

    data class ScorerImportPreview(
        val updates: List<ParsedScorerUpdate>,
        val warnings: List<ParseWarning>
    )

    data class RefereeImportPreview(
        val names: List<String>,
        val warnings: List<ParseWarning>
    )

    private val teamAliases = mapOf(
        "prison" to "Prison Warriors",
        "prison warriors" to "Prison Warriors",
        "warriors" to "Prison Warriors",
        "zrp" to "ZRP Masvingo",
        "zrp masvingo" to "ZRP Masvingo",
        "duchima" to "FC Duchima",
        "fc duchima" to "FC Duchima",
        "motorsales" to "Motor Sales FC",
        "motor sales" to "Motor Sales FC",
        "motor sales fc" to "Motor Sales FC",
        "gzu" to "GZU FC",
        "gzu fc" to "GZU FC",
        "zinwa" to "ZINWA Runde",
        "zinwa runde" to "ZINWA Runde",
        "runde" to "ZINWA Runde",
        "sparklions" to "Sparklions",
        "spark lions" to "Sparklions",
        "exor" to "Exor Stars",
        "exor stars" to "Exor Stars",
        "mutimurefu" to "Mutimurefu",
        "steers" to "Steers FC",
        "steers fc" to "Steers FC",
        "tango" to "Tango FC",
        "tango fc" to "Tango FC",
        "safeguard" to "Safeguard Stars",
        "safeguard stars" to "Safeguard Stars",
        "careful" to "Careful Driving Academy",
        "careful driving" to "Careful Driving Academy",
        "careful driving academy" to "Careful Driving Academy",
        "cda" to "Careful Driving Academy",
        "flesk" to "Flesk FC",
        "flesk fc" to "Flesk FC",
        "flesk united" to "Flesk FC",
        "flesk united fc" to "Flesk FC",
        "thorglot" to "Thorglot All Stars",
        "thorglot all stars" to "Thorglot All Stars",
        "mugodhi" to "Mugodhi FC",
        "mugodhi fc" to "Mugodhi FC",
        "light of god" to "Light Of God",
        "log" to "Light Of God",
        "whispers" to "FC Whispers",
        "fc whispers" to "FC Whispers",
        "chibuku" to "FC Whispers",
        "chibuku fc" to "FC Whispers",
        "morefire" to "Morefire FC",
        "morefire fc" to "Morefire FC",
        "more fire" to "Morefire FC",
        "cotrad" to "Cotrad"
    )

    private fun normalizeTeamKey(raw: String): String {
        return raw
            .replace("*", "")
            .replace("_", "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .lowercase()
    }

    fun resolveTeamName(raw: String, teams: List<TeamEntity>): String? {
        val cleaned = normalizeTeamKey(raw)
        if (cleaned.isBlank()) return null

        // 1. Direct match against DB teams
        teams.firstOrNull { it.name.trim().lowercase() == cleaned }?.let { return it.name }

        // 2. Alias map lookup -> confirm against DB teams if present
        teamAliases[cleaned]?.let { canonical ->
            return teams.firstOrNull { it.name.equals(canonical, ignoreCase = true) }?.name ?: canonical
        }

        // 3. Unique substring/prefix match against DB teams
        val stripped = cleaned.removePrefix("fc ").removeSuffix(" fc").trim()
        val candidates = teams.filter { t ->
            val tn = t.name.trim().lowercase()
            val tStripped = tn.removePrefix("fc ").removeSuffix(" fc").trim()
            tn == stripped ||
                tStripped == stripped ||
                (stripped.length >= 4 && (tn.contains(stripped) || stripped.contains(tStripped)))
        }
        return if (candidates.size == 1) candidates.first().name else null
    }

    fun parseMatchResultsText(
        rawText: String,
        teams: List<TeamEntity>,
        matches: List<MatchEntity>,
        defaultWeek: Int,
        autoDetectWeek: Boolean = true
    ): MatchImportPreview {
        val updates = mutableListOf<ParsedMatchUpdate>()
        val warnings = mutableListOf<ParseWarning>()

        var activeWeek = defaultWeek
        val lines = rawText.lines()

        val weekHeaderRegex = Regex("""(?i)\b(?:wk|week|matchweek|round)\s*[:#\-]?\s*(\d{1,2})\b""")
        // Format A: "Home 2 vs Away 1" or "Home 2 - 1 Away" or "Home 2:1 Away"
        val inlineScoreRegex = Regex("""^(.+?)\s+(\d{1,2})\s*(?:vs\.?|v|-|:)\s*(.+?)\s+(\d{1,2})$""", RegexOption.IGNORE_CASE)
        // Format B: "Home 2 - 1 Away" or "Home 2:1 Away"
        val middleScoreRegex = Regex("""^(.+?)\s+(\d{1,2})\s*[-:]\s*(\d{1,2})\s+(.+?)$""")
        // Format C: "Home vs Away 2 - 1" or "Home vs Away 2:1"
        val trailingScoreRegex = Regex("""^(.+?)\s+(?:vs\.?|v|-)\s+(.+?)\s+(\d{1,2})\s*[-:]\s*(\d{1,2})$""", RegexOption.IGNORE_CASE)
        // Format D: CSV style "Week,Home,HGoals,AGoals,Away" or "Home,2,1,Away"
        // Format E: Abandoned / Cleared / Postponed / No Result
        // Examples: "Home vs Away (Abandoned 67')", "Home 1 vs Away 0 (Abandoned 67')", "Home vs Away (Postponed)", "Home vs Away (No Result)"
        val statusMatchRegex = Regex("""^(.+?)\s+(?:vs\.?|v|-)\s+(.+?)\s*\((abandoned(?:\s+\d{1,3}'?)?|abd(?:\s+\d{1,3}'?)?|clear|cleared|dpc|overruled|pending|postponed|ppd|no\s*result|nr|forfeit)\)$""", RegexOption.IGNORE_CASE)
        val abandonedWithScoreRegex = Regex("""^(.+?)\s+(\d{1,2})\s*(?:vs\.?|v|-|:)\s*(.+?)\s+(\d{1,2})\s*\((abandoned(?:\s+\d{1,3}'?)?|abd(?:\s+\d{1,3}'?)?)\)$""", RegexOption.IGNORE_CASE)
        val walkoverRegex = Regex("""^(.+?)(?:\s*\((?:walkover|w/?o)\))?\s+(\d{1,2})\s*(?:\((?:walkover|w/?o)\))?\s*(?:vs\.?|v|-|:)\s*(.+?)(?:\s*\((?:walkover|w/?o)\))?\s+(\d{1,2})(?:\s*\((?:walkover|w/?o)\))?$""", RegexOption.IGNORE_CASE)

        fun stripDecorations(line: String): String {
            var s = line.trim()
            // Remove WhatsApp bold/italic markers and leading bullet/index e.g. "*1.Prison Warriors..."
            s = s.replace("*", "").replace("_", "")
            s = s.replace(Regex("""^[•\-\u2022]+\s*"""), "")
            s = s.replace(Regex("""^\d{1,2}\s*[.):]\s*"""), "")
            // Strip venue suffix like " ~🏟️ Mucheke B Arena 1" or "~ Mucheke" or "@ Ground"
            val tildeIdx = s.indexOf("~")
            if (tildeIdx != -1) {
                s = s.substring(0, tildeIdx)
            }
            val atIdx = s.indexOf(" @ ")
            if (atIdx != -1) {
                s = s.substring(0, atIdx)
            }
            // Strip trailing status markers like "(Pending)" ONLY if not abandoned/clear/dpc
            s = s.replace(Regex("""(?i)\s*\((?:not played yet|scheduled)\)\s*$"""), "")
            return s.trim()
        }

        fun findMatchInWeek(week: Int, teamA: String, teamB: String): Pair<MatchEntity, Boolean>? {
            val weekMatches = matches.filter { it.week == week }
            weekMatches.firstOrNull {
                it.homeTeamName.equals(teamA, ignoreCase = true) &&
                    it.awayTeamName.equals(teamB, ignoreCase = true)
            }?.let { return it to false }

            // Handle reversed order in pasted text
            weekMatches.firstOrNull {
                it.homeTeamName.equals(teamB, ignoreCase = true) &&
                    it.awayTeamName.equals(teamA, ignoreCase = true)
            }?.let { return it to true }

            return null
        }

        lines.forEachIndexed { idx, originalLine ->
            val lineNum = idx + 1
            val trimmed = originalLine.trim()
            if (trimmed.isBlank()) return@forEachIndexed

            // Skip known decorative header/footer lines
            val lower = trimmed.lowercase().replace("*", "")
            if (lower.startsWith("#mossl") ||
                lower.contains("masvingo organized social soccer") ||
                lower.startsWith("---") ||
                lower.startsWith("===")
            ) {
                return@forEachIndexed
            }

            // Detect week header
            if (autoDetectWeek) {
                val wkMatch = weekHeaderRegex.find(trimmed)
                if (wkMatch != null && (lower.contains("result") || lower.contains("fixture") || lower.startsWith("wk") || lower.startsWith("week") || lower.startsWith("round"))) {
                    val parsedWk = wkMatch.groupValues[1].toIntOrNull()
                    if (parsedWk != null && parsedWk in 1..38) {
                        activeWeek = parsedWk
                    }
                    // If this line was purely a week header (not also containing a match score), continue
                    if (!trimmed.contains(" vs ", ignoreCase = true) && !middleScoreRegex.matches(stripDecorations(trimmed))) {
                        return@forEachIndexed
                    }
                }
            }

            // Handle sub-lines attached to the immediately preceding matched fixture
            if (updates.isNotEmpty()) {
                val cleanSub = trimmed.replace("*", "").trim()
                val subLower = cleanSub.lowercase()
                val last = updates.last()

                // Referee sub-line: "Ref. ~ 🟨 Mr Nyahunda" or "Ref: Mr Nyahunda"
                if (subLower.startsWith("ref.") || subLower.startsWith("ref:") || subLower.startsWith("referee:") || subLower.startsWith("ref ~")) {
                    val refClean = cleanSub
                        .replace(Regex("""(?i)^ref(?:eree)?\.?\s*[~:\-]?\s*"""), "")
                        .replace("🟨", "")
                        .trim()
                    if (refClean.isNotBlank() &&
                        !refClean.equals("tbd", ignoreCase = true) &&
                        !refClean.equals("pending", ignoreCase = true) &&
                        !refClean.equals("pending assignment", ignoreCase = true)
                    ) {
                        updates[updates.lastIndex] = last.copy(refereeName = refClean)
                    }
                    return@forEachIndexed
                }

                // Scorers sub-line: "Goals: Chikwanda 23', Moyo 67'" or "Scorers: ..."
                if (subLower.startsWith("goals:") || subLower.startsWith("scorers:") || subLower.startsWith("goal:")) {
                    val body = cleanSub.substringAfter(":").trim()
                    val parsedScorers = parseInlineScorers(body, last.homeTeamName, last.awayTeamName, teams)
                    updates[updates.lastIndex] = last.copy(scorers = last.scorers + parsedScorers)
                    return@forEachIndexed
                }

                // Yellow cards sub-line
                if (subLower.startsWith("yellow:") || subLower.startsWith("yellows:") || subLower.startsWith("yc:")) {
                    val body = cleanSub.substringAfter(":").trim()
                    val parsedCards = parseInlineCards(body, last.homeTeamName, teams)
                    updates[updates.lastIndex] = last.copy(yellows = last.yellows + parsedCards)
                    return@forEachIndexed
                }

                // Red cards sub-line
                if (subLower.startsWith("red:") || subLower.startsWith("reds:") || subLower.startsWith("rc:")) {
                    val body = cleanSub.substringAfter(":").trim()
                    val parsedCards = parseInlineCards(body, last.homeTeamName, teams)
                    updates[updates.lastIndex] = last.copy(reds = last.reds + parsedCards)
                    return@forEachIndexed
                }

                // MOTM sub-line
                if (subLower.startsWith("motm:") || subLower.startsWith("man of the match:")) {
                    val body = cleanSub.substringAfter(":").trim()
                    updates[updates.lastIndex] = last.copy(motm = body)
                    return@forEachIndexed
                }
            }

            // Skip header row of CSV if present
            if (lower.startsWith("round,") || lower.startsWith("week,") || lower.startsWith("home,")) {
                return@forEachIndexed
            }

            // Check CSV match row: e.g., "Week 24,Prison Warriors,2,1,Safeguard Stars" or "24,Prison Warriors,2,1,Safeguard Stars"
            if (trimmed.contains(",")) {
                val cols = trimmed.split(",").map { it.trim().trim('"') }
                if (cols.size >= 4) {
                    val wkMaybe = cols[0].replace(Regex("(?i)week\\s*"), "").toIntOrNull()
                    if (wkMaybe != null && cols.size >= 5) {
                        val tA = resolveTeamName(cols[1], teams)
                        val gA = cols[2].toIntOrNull()
                        val gB = cols[3].toIntOrNull()
                        val tB = resolveTeamName(cols[4], teams)
                        if (tA != null && tB != null && gA != null && gB != null) {
                            val matchPair = findMatchInWeek(wkMaybe, tA, tB)
                            if (matchPair != null) {
                                val (m, swapped) = matchPair
                                updates.add(
                                    ParsedMatchUpdate(
                                        matchId = m.id,
                                        week = m.week,
                                        homeTeamName = m.homeTeamName,
                                        awayTeamName = m.awayTeamName,
                                        hGoals = if (swapped) gB else gA,
                                        aGoals = if (swapped) gA else gB,
                                        isAbandoned = false,
                                        sourceLine = trimmed
                                    )
                                )
                                return@forEachIndexed
                            }
                        }
                    }
                }
            }

            val cleaned = stripDecorations(trimmed)
            if (cleaned.isBlank()) return@forEachIndexed

            // 1a. Check Abandoned with Scoreline & Optional Minute: "Home 1 vs Away 0 (Abandoned 67')"
            val abdScoreMatch = abandonedWithScoreRegex.find(cleaned)
            if (abdScoreMatch != null) {
                val tA = resolveTeamName(abdScoreMatch.groupValues[1], teams)
                val gA = abdScoreMatch.groupValues[2].toIntOrNull()
                val tB = resolveTeamName(abdScoreMatch.groupValues[3], teams)
                val gB = abdScoreMatch.groupValues[4].toIntOrNull()
                val abdMin = Regex("""(\d{1,3})""").find(abdScoreMatch.groupValues[5])?.groupValues?.get(1)?.toIntOrNull()
                if (tA != null && tB != null && gA != null && gB != null) {
                    val matchPair = findMatchInWeek(activeWeek, tA, tB)
                    if (matchPair == null) {
                        warnings.add(ParseWarning(lineNum, trimmed, "No Week $activeWeek fixture found for $tA vs $tB"))
                        return@forEachIndexed
                    }
                    val (m, swapped) = matchPair
                    updates.add(
                        ParsedMatchUpdate(
                            matchId = m.id,
                            week = m.week,
                            homeTeamName = m.homeTeamName,
                            awayTeamName = m.awayTeamName,
                            hGoals = if (swapped) gB else gA,
                            aGoals = if (swapped) gA else gB,
                            isAbandoned = true,
                            abandonedMinute = abdMin,
                            sourceLine = trimmed
                        )
                    )
                    return@forEachIndexed
                }
            }

            // 1a-wo. Check Walkover line: e.g. "Home 3 vs Away (Walkover) 0" or "Home (Walkover) 0 vs Away 3"
            if (cleaned.contains("(walkover)", ignoreCase = true) || cleaned.contains("(w/o)", ignoreCase = true) || cleaned.contains("(wo)", ignoreCase = true)) {
                val woMatch = walkoverRegex.find(cleaned)
                if (woMatch != null) {
                    val tA = resolveTeamName(woMatch.groupValues[1], teams)
                    val gA = woMatch.groupValues[2].toIntOrNull()
                    val tB = resolveTeamName(woMatch.groupValues[3], teams)
                    val gB = woMatch.groupValues[4].toIntOrNull()
                    if (tA != null && tB != null && gA != null && gB != null) {
                        val matchPair = findMatchInWeek(activeWeek, tA, tB)
                        if (matchPair == null) {
                            warnings.add(ParseWarning(lineNum, trimmed, "No Week $activeWeek fixture found for $tA vs $tB"))
                            return@forEachIndexed
                        }
                        val (m, swapped) = matchPair
                        val rawH = if (swapped) gB else gA
                        val rawA = if (swapped) gA else gB
                        val (finalH, finalA) = if (rawH >= rawA) 3 to 0 else 0 to 3
                        updates.add(
                            ParsedMatchUpdate(
                                matchId = m.id,
                                week = m.week,
                                homeTeamName = m.homeTeamName,
                                awayTeamName = m.awayTeamName,
                                hGoals = finalH,
                                aGoals = finalA,
                                isAbandoned = false,
                                isWalkover = true,
                                sourceLine = trimmed
                            )
                        )
                        return@forEachIndexed
                    }
                }
            }

            // 1b. Check Status Match (Abandoned / Postponed / No Result / Clear / DPC)
            val statusMatch = statusMatchRegex.find(cleaned)
            if (statusMatch != null) {
                val tARaw = statusMatch.groupValues[1]
                val tBRaw = statusMatch.groupValues[2]
                val statusWord = statusMatch.groupValues[3].lowercase().trim()
                val tA = resolveTeamName(tARaw, teams)
                val tB = resolveTeamName(tBRaw, teams)
                if (tA == null || tB == null) {
                    warnings.add(ParseWarning(lineNum, trimmed, "Could not recognize both clubs in '$cleaned'"))
                    return@forEachIndexed
                }
                val matchPair = findMatchInWeek(activeWeek, tA, tB)
                if (matchPair == null) {
                    warnings.add(ParseWarning(lineNum, trimmed, "No Week $activeWeek fixture found for $tA vs $tB"))
                    return@forEachIndexed
                }
                val (m, _) = matchPair
                val isClear = statusWord in listOf("clear", "cleared", "dpc", "overruled", "pending")
                val isPostponed = statusWord in listOf("postponed", "ppd")
                val isNoResult = statusWord in listOf("no result", "noresult", "nr", "forfeit") || statusWord.startsWith("no")
                val isAbd = statusWord.startsWith("abandoned") || statusWord.startsWith("abd")
                val abdMin = if (isAbd) Regex("""(\d{1,3})""").find(statusWord)?.groupValues?.get(1)?.toIntOrNull() else null
                updates.add(
                    ParsedMatchUpdate(
                        matchId = m.id,
                        week = m.week,
                        homeTeamName = m.homeTeamName,
                        awayTeamName = m.awayTeamName,
                        hGoals = if (isAbd) 0 else null,
                        aGoals = if (isAbd) 0 else null,
                        isAbandoned = isAbd,
                        abandonedMinute = abdMin,
                        isPostponed = isPostponed,
                        isNoResult = isNoResult,
                        isClearScore = isClear,
                        sourceLine = trimmed
                    )
                )
                return@forEachIndexed
            }

            // 2. Check Inline Format: "Home 2 vs Away 1"
            var rawTeamA: String? = null
            var rawTeamB: String? = null
            var gA: Int? = null
            var gB: Int? = null

            val mA = inlineScoreRegex.find(cleaned)
            if (mA != null) {
                rawTeamA = mA.groupValues[1]
                gA = mA.groupValues[2].toIntOrNull()
                rawTeamB = mA.groupValues[3]
                gB = mA.groupValues[4].toIntOrNull()
            } else {
                // 3. Check Middle Score: "Home 2 - 1 Away"
                val mB = middleScoreRegex.find(cleaned)
                if (mB != null) {
                    rawTeamA = mB.groupValues[1]
                    gA = mB.groupValues[2].toIntOrNull()
                    gB = mB.groupValues[3].toIntOrNull()
                    rawTeamB = mB.groupValues[4]
                } else {
                    // 4. Check Trailing Score: "Home vs Away 2 - 1"
                    val mC = trailingScoreRegex.find(cleaned)
                    if (mC != null) {
                        rawTeamA = mC.groupValues[1]
                        rawTeamB = mC.groupValues[2]
                        gA = mC.groupValues[3].toIntOrNull()
                        gB = mC.groupValues[4].toIntOrNull()
                    }
                }
            }

            if (rawTeamA != null && rawTeamB != null && gA != null && gB != null) {
                val tA = resolveTeamName(rawTeamA, teams)
                val tB = resolveTeamName(rawTeamB, teams)
                if (tA == null || tB == null) {
                    warnings.add(
                        ParseWarning(
                            lineNum,
                            trimmed,
                            "Unrecognized club: '${if (tA == null) rawTeamA.trim() else rawTeamB.trim()}'"
                        )
                    )
                    return@forEachIndexed
                }
                val matchPair = findMatchInWeek(activeWeek, tA, tB)
                if (matchPair == null) {
                    warnings.add(ParseWarning(lineNum, trimmed, "No Week $activeWeek fixture for $tA vs $tB"))
                    return@forEachIndexed
                }
                val (m, swapped) = matchPair
                updates.add(
                    ParsedMatchUpdate(
                        matchId = m.id,
                        week = m.week,
                        homeTeamName = m.homeTeamName,
                        awayTeamName = m.awayTeamName,
                        hGoals = if (swapped) gB else gA,
                        aGoals = if (swapped) gA else gB,
                        isAbandoned = false,
                        sourceLine = trimmed
                    )
                )
            } else {
                // If the line looks like a pending fixture ("Team A vs Team B"), gently note or skip; otherwise warn
                if (cleaned.contains(" vs ", ignoreCase = true) || cleaned.any { it.isDigit() }) {
                    warnings.add(ParseWarning(lineNum, trimmed, "Could not parse score format (try: 'Home 2 - 1 Away' or 'Home 2 vs Away 1')"))
                }
            }
        }

        return MatchImportPreview(updates, warnings)
    }

    private fun parseInlineScorers(
        body: String,
        homeTeam: String,
        awayTeam: String,
        teams: List<TeamEntity>
    ): List<Scorer> {
        if (body.isBlank()) return emptyList()
        return body.split(",", ";").map { it.trim() }.filter { it.isNotBlank() }.map { token ->
            var work = token
            var minute = ""
            val minMatch = Regex("""(\d{1,3})\s*'$""").find(work)
            if (minMatch != null) {
                minute = minMatch.groupValues[1]
                work = work.removeRange(minMatch.range).trim()
            }
            var team = homeTeam
            val parenMatch = Regex("""\(([^)]+)\)""").find(work)
            if (parenMatch != null) {
                val rawTeam = parenMatch.groupValues[1].trim()
                team = resolveTeamName(rawTeam, teams)
                    ?: if (awayTeam.contains(rawTeam, ignoreCase = true)) awayTeam else rawTeam
                work = work.removeRange(parenMatch.range).trim()
            }
            Scorer(name = work, team = team, minute = minute)
        }
    }

    private fun parseInlineCards(
        body: String,
        defaultTeam: String,
        teams: List<TeamEntity>
    ): List<Card> {
        if (body.isBlank()) return emptyList()
        return body.split(",", ";").map { it.trim() }.filter { it.isNotBlank() }.map { token ->
            var work = token
            var team = defaultTeam
            val parenMatch = Regex("""\(([^)]+)\)""").find(work)
            if (parenMatch != null) {
                val rawTeam = parenMatch.groupValues[1].trim()
                team = resolveTeamName(rawTeam, teams) ?: rawTeam
                work = work.removeRange(parenMatch.range).trim()
            }
            Card(name = work, team = team)
        }
    }

    fun parseTopScorersText(
        rawText: String,
        teams: List<TeamEntity>
    ): ScorerImportPreview {
        val updates = mutableListOf<ParsedScorerUpdate>()
        val warnings = mutableListOf<ParseWarning>()

        var currentGroupGoals: Int? = null
        val groupHeaderRegex = Regex("""(?i)(\d{1,3})\s*goals?\b""")
        // Match: "Name - Team - 12", "Name — Team — 12", "Name | Team | 12", "Name, Team, 12"
        val delimitedRegex = Regex("""^(.+?)\s*[,|\-—–]+\s*(.+?)\s*[,|\-—–]+\s*(\d{1,3})(?:\s*(?:goals?|gls?))?$""", RegexOption.IGNORE_CASE)
        // Match: "Name (Team) 12" or "Name (Team) - 12 goals"
        val parenRegex = Regex("""^(.+?)\s*\(([^)]+)\)\s*[\-—–:|]?\s*(\d{1,3})(?:\s*(?:goals?|gls?))?$""", RegexOption.IGNORE_CASE)
        // Match: "Name - Team" under a "*⚽ 12 GOALS*" header
        val groupItemRegex = Regex("""^(.+?)\s*[—–\-|,]+\s*(.+?)$""")
        // Match: "Name Team 12" fallback when spaces separate words and trailing number is goals
        val spaceTrailingGoalsRegex = Regex("""^(.+?)\s+(\d{1,3})(?:\s*(?:goals?|gls?))?$""", RegexOption.IGNORE_CASE)

        rawText.lines().forEachIndexed { idx, originalLine ->
            val lineNum = idx + 1
            val trimmed = originalLine.trim()
            if (trimmed.isBlank()) return@forEachIndexed

            val clean = trimmed
                .replace("*", "")
                .replace("_", "")
                .replace(Regex("""^[•\-\u2022🥇🥈🥉⚽👑🎯👟]+\s*"""), "")
                .replace(Regex("""^\d{1,3}\s*[.)]\s*"""), "")
                .trim()

            val lower = clean.lowercase()
            if (lower.startsWith("#mossl") ||
                lower.contains("masvingo organized social soccer") ||
                lower.contains("top goal scorers") ||
                lower.startsWith("---") ||
                lower.startsWith("===") ||
                lower.startsWith("player,") ||
                lower.startsWith("name,")
            ) {
                return@forEachIndexed
            }

            // Detect WhatsApp group header like "*⚽ 12 GOALS*"
            if (!clean.contains("—") && !clean.contains(" - ") && !clean.contains(",") && !clean.contains("(")) {
                val gh = groupHeaderRegex.find(clean)
                if (gh != null && clean.replace(gh.value, "").trim().replace("⚽", "").isBlank()) {
                    currentGroupGoals = gh.groupValues[1].toIntOrNull()
                    return@forEachIndexed
                }
            }

            // 1. Delimited: Name - Team - 12 (or commas / pipes)
            val dMatch = delimitedRegex.find(clean)
            if (dMatch != null) {
                val name = dMatch.groupValues[1].trim()
                val rawTeam = dMatch.groupValues[2].trim()
                val goals = dMatch.groupValues[3].toIntOrNull()
                if (name.isNotBlank() && goals != null) {
                    val canonicalTeam = resolveTeamName(rawTeam, teams) ?: rawTeam
                    updates.add(ParsedScorerUpdate(name, canonicalTeam, goals, trimmed))
                    return@forEachIndexed
                }
            }

            // 2. Parenthesized: Name (Team) - 12
            val pMatch = parenRegex.find(clean)
            if (pMatch != null) {
                val name = pMatch.groupValues[1].trim()
                val rawTeam = pMatch.groupValues[2].trim()
                val goals = pMatch.groupValues[3].toIntOrNull()
                if (name.isNotBlank() && goals != null) {
                    val canonicalTeam = resolveTeamName(rawTeam, teams) ?: rawTeam
                    updates.add(ParsedScorerUpdate(name, canonicalTeam, goals, trimmed))
                    return@forEachIndexed
                }
            }

            // 3. Group item under "*⚽ 12 GOALS*": "• Tatenda Moyo — Flesk FC"
            if (currentGroupGoals != null) {
                val gItem = groupItemRegex.find(clean)
                if (gItem != null) {
                    val name = gItem.groupValues[1].trim()
                    val rawTeam = gItem.groupValues[2].trim()
                    val canonicalTeam = resolveTeamName(rawTeam, teams) ?: rawTeam
                    updates.add(ParsedScorerUpdate(name, canonicalTeam, currentGroupGoals!!, trimmed))
                    return@forEachIndexed
                }
            }

            // 4. Space-separated fallback: "Tatenda Moyo Flesk FC 12"
            val sMatch = spaceTrailingGoalsRegex.find(clean)
            if (sMatch != null) {
                val left = sMatch.groupValues[1].trim()
                val goals = sMatch.groupValues[2].toIntOrNull()
                if (goals != null) {
                    // Try splitting off longest matching team suffix from left
                    val words = left.split(Regex("\\s+"))
                    var matchedName: String? = null
                    var matchedTeam: String? = null
                    for (splitCount in minOf(3, words.size - 1) downTo 1) {
                        val teamCandidate = words.takeLast(splitCount).joinToString(" ")
                        val resolved = resolveTeamName(teamCandidate, teams)
                        if (resolved != null) {
                            matchedName = words.dropLast(splitCount).joinToString(" ")
                            matchedTeam = resolved
                            break
                        }
                    }
                    if (!matchedName.isNullOrBlank() && matchedTeam != null) {
                        updates.add(ParsedScorerUpdate(matchedName, matchedTeam, goals, trimmed))
                        return@forEachIndexed
                    }
                }
            }

            warnings.add(
                ParseWarning(
                    lineNum,
                    trimmed,
                    "Could not parse scorer (use: 'Player Name - Club - Goals')"
                )
            )
        }

        return ScorerImportPreview(updates, warnings)
    }

    fun parseRefereesText(rawText: String): RefereeImportPreview {
        val names = mutableListOf<String>()
        val warnings = mutableListOf<ParseWarning>()
        val seen = mutableSetOf<String>()

        rawText.lines().forEachIndexed { idx, original ->
            val trimmed = original.trim()
            if (trimmed.isBlank()) return@forEachIndexed

            var clean = trimmed
                .replace("*", "")
                .replace("_", "")
                .replace("🟨", "")
                .replace(Regex("""^[•\-\u2022]+\s*"""), "")
                .replace(Regex("""^\d{1,3}\s*[.)]\s*"""), "")
                .replace(Regex("""(?i)^ref(?:eree)?\.?\s*[~:\-]?\s*"""), "")
                .trim()

            if (clean.equals("tbd", ignoreCase = true) ||
                clean.equals("pending", ignoreCase = true) ||
                clean.equals("pending assignment", ignoreCase = true)
            ) {
                return@forEachIndexed
            }

            // If line had trailing notes after comma or pipe, take name part
            if (clean.contains(",")) {
                clean = clean.substringBefore(",").trim()
            }

            if (clean.length < 2) {
                warnings.add(ParseWarning(idx + 1, trimmed, "Name too short"))
            } else if (seen.add(clean.lowercase())) {
                names.add(clean)
            }
        }

        return RefereeImportPreview(names, warnings)
    }
}
