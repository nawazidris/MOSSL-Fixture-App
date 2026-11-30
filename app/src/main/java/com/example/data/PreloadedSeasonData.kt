package com.example.data

data class PreloadedMatch(
    val week: Int,
    val homeTeamName: String,
    val awayTeamName: String,
    val hGoals: Int? = null,
    val aGoals: Int? = null,
    val venueOverride: String? = null,
    val defaultRefereeName: String? = null
)

object PreloadedSeasonData {
    val defaultTeams = listOf(
        TeamEntity(name = "Prison Warriors", ground = "Vic High Ground"),
        TeamEntity(name = "ZRP Masvingo", ground = "Zimuto Camp"),
        TeamEntity(name = "FC Duchima", ground = "Boarder Sisk"),
        TeamEntity(name = "Motor Sales FC", ground = "Mucheke High"),
        TeamEntity(name = "GZU FC", ground = "Mucheke B Arena 2"),
        TeamEntity(name = "ZINWA Runde", ground = "Mucheke B Arena 2"),
        TeamEntity(name = "Sparklions", ground = "Fern Valley Vic Ranch"),
        TeamEntity(name = "Exor Stars", ground = "Pangolin"),
        TeamEntity(name = "Mutimurefu", ground = "Ndarama High ground"),
        TeamEntity(name = "Steers FC", ground = "Pangolin"),
        TeamEntity(name = "Tango FC", ground = "Shakashe Rujeko"),
        TeamEntity(name = "Safeguard Stars", ground = "Mamutse Stadium"),
        TeamEntity(name = "Careful Driving Academy", ground = "Mucheke B Arena 1"),
        TeamEntity(name = "Flesk FC", ground = "Masvingo Teachers ground"),
        TeamEntity(name = "Thorglot All Stars", ground = "St Donbosco Ground"),
        TeamEntity(name = "Mugodhi FC", ground = "Boarder Sisk"),
        TeamEntity(name = "Light Of God", ground = "Mamutse Stadium"),
        TeamEntity(name = "FC Whispers", ground = "Mucheke B Arena 1"),
        TeamEntity(name = "Morefire FC", ground = "Pecos Arena"),
        TeamEntity(name = "Cotrad", ground = "Masvingo Polytec")
    )

    val defaultReferees = listOf(
        RefereeEntity(name = "Mr Nyahunda"),
        RefereeEntity(name = "Mr Kante"),
        RefereeEntity(name = "Mr Nangi"),
        RefereeEntity(name = "Mr Mutande"),
        RefereeEntity(name = "Mr Maroveke"),
        RefereeEntity(name = "Mr Bruice Piyo"),
        RefereeEntity(name = "Mr Mudariki"),
        RefereeEntity(name = "Mr Robho"),
        RefereeEntity(name = "Mr Mutsoka"),
        RefereeEntity(name = "Mr Amid"),
        RefereeEntity(name = "Mr Mudzve"),
        RefereeEntity(name = "Mr Samu"),
        RefereeEntity(name = "Mr Newton"),
        RefereeEntity(name = "Mr Muzhinji"),
        RefereeEntity(name = "Mr E Maregare"),
        RefereeEntity(name = "Mr Chauke")
    )

    val teamGroundMap = mapOf(
        "Prison Warriors" to "Vic High Ground",
        "ZRP Masvingo" to "Zimuto Camp",
        "FC Duchima" to "Boarder Sisk",
        "Motor Sales FC" to "Mucheke High",
        "GZU FC" to "Mucheke B Arena 2",
        "ZINWA Runde" to "Mucheke B Arena 2",
        "Sparklions" to "Fern Valley Vic Ranch",
        "Exor Stars" to "Pangolin",
        "Mutimurefu" to "Ndarama High ground",
        "Steers FC" to "Pangolin",
        "Tango FC" to "Shakashe Rujeko",
        "Safeguard Stars" to "Mamutse Stadium",
        "Careful Driving Academy" to "Mucheke B Arena 1",
        "Flesk FC" to "Masvingo Teachers ground",
        "Thorglot All Stars" to "St Donbosco Ground",
        "Mugodhi FC" to "Boarder Sisk",
        "Light Of God" to "Mamutse Stadium",
        "FC Whispers" to "Mucheke B Arena 1",
        "Morefire FC" to "Pecos Arena",
        "Cotrad" to "Masvingo Polytec"
    )

    val firstLegMatches: List<PreloadedMatch> = listOf(
        // Week 1
        PreloadedMatch(1, "Prison Warriors", "ZRP Masvingo", 3, 1),
        PreloadedMatch(1, "FC Duchima", "Motor Sales FC", 1, 0),
        PreloadedMatch(1, "GZU FC", "ZINWA Runde", 2, 2),
        PreloadedMatch(1, "Sparklions", "Exor Stars", 1, 2),
        PreloadedMatch(1, "Steers FC", "Mutimurefu", 1, 1),
        PreloadedMatch(1, "Tango FC", "Safeguard Stars", 3, 2),
        PreloadedMatch(1, "Careful Driving Academy", "Flesk FC", 1, 1),
        PreloadedMatch(1, "Thorglot All Stars", "Mugodhi FC", 3, 3),
        PreloadedMatch(1, "Light Of God", "FC Whispers", 2, 1),
        PreloadedMatch(1, "Morefire FC", "Cotrad", 3, 2),

        // Week 2
        PreloadedMatch(2, "FC Duchima", "Prison Warriors", 2, 2),
        PreloadedMatch(2, "ZINWA Runde", "ZRP Masvingo", 0, 3),
        PreloadedMatch(2, "Sparklions", "Motor Sales FC", 2, 0),
        PreloadedMatch(2, "Thorglot All Stars", "FC Whispers", 0, 3),
        PreloadedMatch(2, "Steers FC", "GZU FC", 3, 1),
        PreloadedMatch(2, "Tango FC", "Exor Stars", 0, 1),
        PreloadedMatch(2, "Flesk FC", "Mutimurefu", 5, 1),
        PreloadedMatch(2, "Morefire FC", "Safeguard Stars", 2, 0),
        PreloadedMatch(2, "Careful Driving Academy", "Mugodhi FC", 1, 1),
        PreloadedMatch(2, "Light Of God", "Cotrad", 1, 1),

        // Week 3
        PreloadedMatch(3, "Prison Warriors", "ZINWA Runde", 3, 3),
        PreloadedMatch(3, "Sparklions", "FC Duchima", 0, 0),
        PreloadedMatch(3, "ZRP Masvingo", "Steers FC", 1, 2),
        PreloadedMatch(3, "Motor Sales FC", "Tango FC", 0, 1),
        PreloadedMatch(3, "GZU FC", "Flesk FC", 1, 3),
        PreloadedMatch(3, "Exor Stars", "Morefire FC", 1, 2),
        PreloadedMatch(3, "Mugodhi FC", "Mutimurefu", 0, 3),
        PreloadedMatch(3, "Safeguard Stars", "Light Of God", 3, 2),
        PreloadedMatch(3, "FC Whispers", "Careful Driving Academy", 1, 3),
        PreloadedMatch(3, "Thorglot All Stars", "Cotrad", 1, 2),

        // Week 4
        PreloadedMatch(4, "Prison Warriors", "Sparklions", 1, 5),
        PreloadedMatch(4, "Steers FC", "ZINWA Runde", 2, 1),
        PreloadedMatch(4, "FC Duchima", "Tango FC", 0, 0),
        PreloadedMatch(4, "Flesk FC", "ZRP Masvingo", 2, 2),
        PreloadedMatch(4, "Morefire FC", "Motor Sales FC", 1, 3),
        PreloadedMatch(4, "GZU FC", "Mugodhi FC", 1, 2),
        PreloadedMatch(4, "Thorglot All Stars", "Safeguard Stars", 1, 2),
        PreloadedMatch(4, "Light Of God", "Exor Stars", 4, 2),
        PreloadedMatch(4, "Mutimurefu", "FC Whispers", 0, 3),
        PreloadedMatch(4, "Careful Driving Academy", "Cotrad", 5, 2),

        // Week 5
        PreloadedMatch(5, "Prison Warriors", "Steers FC", 1, 3),
        PreloadedMatch(5, "FC Whispers", "GZU FC", 1, 1),
        PreloadedMatch(5, "Tango FC", "Sparklions", 1, 2),
        PreloadedMatch(5, "ZINWA Runde", "Flesk FC", 1, 5),
        PreloadedMatch(5, "Morefire FC", "FC Duchima", 2, 2),
        PreloadedMatch(5, "ZRP Masvingo", "Mugodhi FC", 4, 1),
        PreloadedMatch(5, "Motor Sales FC", "Light Of God", 2, 2),
        PreloadedMatch(5, "Exor Stars", "Thorglot All Stars", 2, 1),
        PreloadedMatch(5, "Cotrad", "Mutimurefu", 3, 0),
        PreloadedMatch(5, "Safeguard Stars", "Careful Driving Academy", 6, 3),

        // Week 6
        PreloadedMatch(6, "Tango FC", "Prison Warriors", 3, 2),
        PreloadedMatch(6, "Steers FC", "Flesk FC", 0, 0),
        PreloadedMatch(6, "Sparklions", "Morefire FC", 1, 1),
        PreloadedMatch(6, "Mugodhi FC", "ZINWA Runde", 1, 1),
        PreloadedMatch(6, "Light Of God", "FC Duchima", 3, 2),
        PreloadedMatch(6, "ZRP Masvingo", "FC Whispers", 3, 5),
        PreloadedMatch(6, "Motor Sales FC", "Thorglot All Stars", 0, 2),
        PreloadedMatch(6, "GZU FC", "Cotrad", 1, 3),
        PreloadedMatch(6, "Careful Driving Academy", "Exor Stars", 1, 0),
        PreloadedMatch(6, "Mutimurefu", "Safeguard Stars", 0, 2),

        // Week 7
        PreloadedMatch(7, "Flesk FC", "Prison Warriors", 3, 0),
        PreloadedMatch(7, "Morefire FC", "Tango FC", 1, 3),
        PreloadedMatch(7, "Mugodhi FC", "Steers FC", 2, 1),
        PreloadedMatch(7, "FC Whispers", "ZINWA Runde", 6, 0),
        PreloadedMatch(7, "Sparklions", "Light Of God", 1, 1),
        PreloadedMatch(7, "Thorglot All Stars", "FC Duchima", 2, 2),
        PreloadedMatch(7, "Exor Stars", "Mutimurefu", 1, 3),
        PreloadedMatch(7, "Cotrad", "ZRP Masvingo", 5, 3),
        PreloadedMatch(7, "Motor Sales FC", "Careful Driving Academy", 2, 2),
        PreloadedMatch(7, "Safeguard Stars", "GZU FC", 1, 4),

        // Week 8
        PreloadedMatch(8, "Prison Warriors", "Morefire FC", 2, 1),
        PreloadedMatch(8, "Flesk FC", "Mugodhi FC", 5, 0),
        PreloadedMatch(8, "Light Of God", "Tango FC", 1, 1),
        PreloadedMatch(8, "Steers FC", "FC Whispers", 3, 1),
        PreloadedMatch(8, "Sparklions", "Thorglot All Stars", 1, 0),
        PreloadedMatch(8, "FC Duchima", "Careful Driving Academy", 0, 4),
        PreloadedMatch(8, "ZINWA Runde", "Cotrad", 0, 1),
        PreloadedMatch(8, "ZRP Masvingo", "Safeguard Stars", 0, 2),
        PreloadedMatch(8, "Mutimurefu", "Motor Sales FC", 1, 4),
        PreloadedMatch(8, "GZU FC", "Exor Stars", 0, 2),

        // Week 9
        PreloadedMatch(9, "Mugodhi FC", "Prison Warriors", 2, 0),
        PreloadedMatch(9, "FC Whispers", "Flesk FC", 0, 3),
        PreloadedMatch(9, "Morefire FC", "Light Of God", 0, 3),
        PreloadedMatch(9, "Tango FC", "Thorglot All Stars", 2, 1),
        PreloadedMatch(9, "Cotrad", "Steers FC", 0, 4),
        PreloadedMatch(9, "Sparklions", "Careful Driving Academy", 1, 1),
        PreloadedMatch(9, "Safeguard Stars", "ZINWA Runde", 5, 2),
        PreloadedMatch(9, "Mutimurefu", "FC Duchima", 2, 1),
        PreloadedMatch(9, "Exor Stars", "ZRP Masvingo", 3, 1),
        PreloadedMatch(9, "Motor Sales FC", "GZU FC", 5, 4),

        // Week 10
        PreloadedMatch(10, "Light Of God", "Prison Warriors", 0, 2),
        PreloadedMatch(10, "FC Whispers", "Mugodhi FC", 2, 0),
        PreloadedMatch(10, "Thorglot All Stars", "Morefire FC", 1, 2),
        PreloadedMatch(10, "Flesk FC", "Cotrad", 3, 0),
        PreloadedMatch(10, "Tango FC", "Careful Driving Academy", 1, 2),
        PreloadedMatch(10, "Steers FC", "Safeguard Stars", 5, 2),
        PreloadedMatch(10, "Mutimurefu", "Sparklions", 1, 3),
        PreloadedMatch(10, "ZINWA Runde", "Exor Stars", 1, 3),
        PreloadedMatch(10, "FC Duchima", "GZU FC", 3, 0),
        PreloadedMatch(10, "ZRP Masvingo", "Motor Sales FC", 1, 4),

        // Week 11
        PreloadedMatch(11, "Prison Warriors", "FC Whispers", 1, 0),
        PreloadedMatch(11, "Mugodhi FC", "Cotrad", 2, 1),
        PreloadedMatch(11, "Thorglot All Stars", "Light Of God", 2, 3),
        PreloadedMatch(11, "Careful Driving Academy", "Morefire FC", 1, 4),
        PreloadedMatch(11, "Safeguard Stars", "Flesk FC", 0, 3),
        PreloadedMatch(11, "Mutimurefu", "Tango FC", 0, 1),
        PreloadedMatch(11, "Exor Stars", "Steers FC", 0, 0),
        PreloadedMatch(11, "Sparklions", "GZU FC", 2, 1),
        PreloadedMatch(11, "ZINWA Runde", "Motor Sales FC", 1, 3),
        PreloadedMatch(11, "ZRP Masvingo", "FC Duchima", 2, 0),

        // Week 12
        PreloadedMatch(12, "Prison Warriors", "Thorglot All Stars", 6, 0),
        PreloadedMatch(12, "Cotrad", "FC Whispers", 2, 4),
        PreloadedMatch(12, "Careful Driving Academy", "Light Of God", 2, 0),
        PreloadedMatch(12, "Safeguard Stars", "Mugodhi FC", 2, 0),
        PreloadedMatch(12, "Morefire FC", "Mutimurefu", 0, 0),
        PreloadedMatch(12, "Flesk FC", "Exor Stars", 1, 0),
        PreloadedMatch(12, "Tango FC", "GZU FC", 3, 0),
        PreloadedMatch(12, "Steers FC", "Motor Sales FC", 2, 0),
        PreloadedMatch(12, "ZRP Masvingo", "Sparklions", 1, 5),
        PreloadedMatch(12, "ZINWA Runde", "FC Duchima", 2, 1),

        // Week 13
        PreloadedMatch(13, "Cotrad", "Prison Warriors", 1, 1),
        PreloadedMatch(13, "Thorglot All Stars", "Careful Driving Academy", 2, 4),
        PreloadedMatch(13, "FC Whispers", "Safeguard Stars", 2, 3),
        PreloadedMatch(13, "Mutimurefu", "Light Of God", 2, 1),
        PreloadedMatch(13, "Exor Stars", "Mugodhi FC", 3, 1),
        PreloadedMatch(13, "GZU FC", "Morefire FC", 2, 1),
        PreloadedMatch(13, "Tango FC", "ZRP Masvingo", 2, 2),
        PreloadedMatch(13, "Motor Sales FC", "Flesk FC", 1, 1),
        PreloadedMatch(13, "FC Duchima", "Steers FC", 3, 3),
        PreloadedMatch(13, "Sparklions", "ZINWA Runde", 2, 3),

        // Week 14
        PreloadedMatch(14, "Careful Driving Academy", "Prison Warriors", 6, 0),
        PreloadedMatch(14, "Cotrad", "Safeguard Stars", 2, 4),
        PreloadedMatch(14, "Mutimurefu", "Thorglot All Stars", 0, 1),
        PreloadedMatch(14, "ZRP Masvingo", "Morefire FC", 3, 4),
        PreloadedMatch(14, "Exor Stars", "FC Whispers", 4, 4),
        PreloadedMatch(14, "Light Of God", "GZU FC", 2, 2),
        PreloadedMatch(14, "ZINWA Runde", "Tango FC", 3, 1),
        PreloadedMatch(14, "Mugodhi FC", "Motor Sales FC", 3, 0),
        PreloadedMatch(14, "Flesk FC", "FC Duchima", 2, 0),
        PreloadedMatch(14, "Sparklions", "Steers FC", 2, 2),

        // Week 15
        PreloadedMatch(15, "Prison Warriors", "Safeguard Stars", 1, 1),
        PreloadedMatch(15, "Careful Driving Academy", "Mutimurefu", 2, 1),
        PreloadedMatch(15, "Cotrad", "Exor Stars", 1, 3),
        PreloadedMatch(15, "GZU FC", "Thorglot All Stars", 3, 1),
        PreloadedMatch(15, "Motor Sales FC", "FC Whispers", 2, 2),
        PreloadedMatch(15, "Light Of God", "ZRP Masvingo", 1, 2),
        PreloadedMatch(15, "FC Duchima", "Mugodhi FC", 0, 2),
        PreloadedMatch(15, "Morefire FC", "ZINWA Runde", 1, 1),
        PreloadedMatch(15, "Steers FC", "Tango FC", 2, 0),
        PreloadedMatch(15, "Flesk FC", "Sparklions", 4, 3),

        // Week 16
        PreloadedMatch(16, "Mutimurefu", "Prison Warriors", 0, 1),
        PreloadedMatch(16, "Exor Stars", "Safeguard Stars", 3, 0),
        PreloadedMatch(16, "GZU FC", "Careful Driving Academy", 1, 2),
        PreloadedMatch(16, "Cotrad", "Motor Sales FC", 1, 0),
        PreloadedMatch(16, "ZRP Masvingo", "Thorglot All Stars", 1, 1),
        PreloadedMatch(16, "FC Whispers", "FC Duchima", 3, 1),
        PreloadedMatch(16, "Light Of God", "ZINWA Runde", 0, 1),
        PreloadedMatch(16, "Mugodhi FC", "Sparklions", 2, 1),
        PreloadedMatch(16, "Morefire FC", "Steers FC", 3, 2),
        PreloadedMatch(16, "Tango FC", "Flesk FC", 2, 1),

        // Week 17
        PreloadedMatch(17, "Prison Warriors", "GZU FC", 1, 2),
        PreloadedMatch(17, "Motor Sales FC", "Exor Stars", 2, 1),
        PreloadedMatch(17, "ZRP Masvingo", "Mutimurefu", 1, 1),
        PreloadedMatch(17, "Safeguard Stars", "FC Duchima", 2, 3),
        PreloadedMatch(17, "ZINWA Runde", "Careful Driving Academy", 1, 1),
        PreloadedMatch(17, "Cotrad", "Sparklions", 3, 0),
        PreloadedMatch(17, "Steers FC", "Thorglot All Stars", 3, 0),
        PreloadedMatch(17, "FC Whispers", "Tango FC", 3, 3),
        PreloadedMatch(17, "Flesk FC", "Light Of God", 3, 0),
        PreloadedMatch(17, "Mugodhi FC", "Morefire FC", 3, 4),

        // Week 18
        PreloadedMatch(18, "Prison Warriors", "Exor Stars", 2, 5),
        PreloadedMatch(18, "GZU FC", "Mutimurefu", 3, 1),
        PreloadedMatch(18, "Safeguard Stars", "Motor Sales FC", 1, 3),
        PreloadedMatch(18, "ZRP Masvingo", "Careful Driving Academy", 4, 1),
        PreloadedMatch(18, "FC Duchima", "Cotrad", 2, 2),
        PreloadedMatch(18, "Thorglot All Stars", "ZINWA Runde", 2, 4),
        PreloadedMatch(18, "FC Whispers", "Sparklions", 1, 0),
        PreloadedMatch(18, "Steers FC", "Light Of God", 4, 1),
        PreloadedMatch(18, "Tango FC", "Mugodhi FC", 1, 1),
        PreloadedMatch(18, "Flesk FC", "Morefire FC", 0, 0),

        // Week 19
        PreloadedMatch(19, "Motor Sales FC", "Prison Warriors", 6, 3),
        PreloadedMatch(19, "ZRP Masvingo", "GZU FC", 3, 0),
        PreloadedMatch(19, "Exor Stars", "FC Duchima", 7, 0),
        PreloadedMatch(19, "ZINWA Runde", "Mutimurefu", 3, 5),
        PreloadedMatch(19, "Safeguard Stars", "Sparklions", 1, 3),
        PreloadedMatch(19, "Careful Driving Academy", "Steers FC", 0, 2),
        PreloadedMatch(19, "Cotrad", "Tango FC", 0, 1),
        PreloadedMatch(19, "Thorglot All Stars", "Flesk FC", 1, 4),
        PreloadedMatch(19, "Morefire FC", "FC Whispers", 1, 1),
        PreloadedMatch(19, "Mugodhi FC", "Light Of God", 0, 1)
    )

    val week20RefereeMap = mapOf(
        "ZRP Masvingo" to "Mr Nyahunda",
        "Motor Sales FC" to "Mr Kante",
        "ZINWA Runde" to "Mr Nangi",
        "Exor Stars" to "Mr Mutande",
        "Mutimurefu" to "Mr Maroveke",
        "Safeguard Stars" to "Mr Bruice Piyo",
        "Flesk FC" to "Mr Mudariki",
        "Mugodhi FC" to "Mr Robho",
        "FC Whispers" to "Mr Mutsoka",
        "Cotrad" to "Mr Amid"
    )

    val week21RefereeMap = mapOf(
        "Prison Warriors" to "Mr Samu",
        "ZRP Masvingo" to "Mr Kante",
        "Motor Sales FC" to "Mr Mudariki",
        "FC Whispers" to "Mr Mutande",
        "GZU FC" to "Mr Amid",
        "Exor Stars" to "Mr Bruice Piyo",
        "Mutimurefu" to "Mr Robho",
        "Safeguard Stars" to "Mr Newton",
        "Mugodhi FC" to "Mr Nangi",
        "Cotrad" to "Mr Muzhinji"
    )

    val week22RefereeMap = mapOf(
        "Sparklions" to "Mr Robho",
        "ZINWA Runde" to "Mr Kante",
        "Tango FC" to "Mr Muzhinji",
        "ZRP Masvingo" to "Mr Samu",
        "Motor Sales FC" to "Mr E Maregare",
        "Mugodhi FC" to "Mr Mudariki",
        "Safeguard Stars" to "Mr Mutande",
        "Exor Stars" to "Mr Chauke",
        "FC Whispers" to "TBA",
        "Cotrad" to "Mr Amid"
    )

    // Official First-Leg Week -> Second-Leg Week mapping (exact MOSSL 2026 schedule)
    private val firstLegToSecondLegWeekMap: Map<Int, Int> = mapOf(
        1 to 20,
        2 to 21,
        4 to 22,
        5 to 23,
        6 to 24,
        17 to 25,
        3 to 26,
        12 to 27,
        11 to 28,
        13 to 29,
        14 to 30,
        16 to 31,
        10 to 32,
        19 to 33,
        18 to 34,
        8 to 35,
        9 to 36,
        7 to 37,
        15 to 38
    )

    // Played Second Leg match results (Weeks 20-33)
    private val secondLegKnownScores: Map<Pair<Int, String>, Pair<Int, Int>> = mapOf(
        // Week 20
        (20 to "ZRP Masvingo") to Pair(5, 0),
        (20 to "Motor Sales FC") to Pair(1, 0),
        (20 to "ZINWA Runde") to Pair(2, 2),
        (20 to "Exor Stars") to Pair(1, 2),
        (20 to "Mutimurefu") to Pair(4, 5),
        (20 to "Safeguard Stars") to Pair(0, 4),
        (20 to "Flesk FC") to Pair(4, 0),
        (20 to "Mugodhi FC") to Pair(1, 0),
        (20 to "FC Whispers") to Pair(1, 3),
        (20 to "Cotrad") to Pair(0, 4),

        // Week 21
        (21 to "Prison Warriors") to Pair(3, 0),
        (21 to "ZRP Masvingo") to Pair(2, 3),
        (21 to "Motor Sales FC") to Pair(2, 2),
        (21 to "FC Whispers") to Pair(3, 5),
        (21 to "GZU FC") to Pair(1, 5),
        (21 to "Exor Stars") to Pair(3, 2),
        (21 to "Mutimurefu") to Pair(0, 3),
        (21 to "Safeguard Stars") to Pair(3, 2),
        (21 to "Mugodhi FC") to Pair(0, 1),
        (21 to "Cotrad") to Pair(0, 2),

        // Week 22
        (22 to "Sparklions") to Pair(1, 0),
        (22 to "ZINWA Runde") to Pair(1, 1),
        (22 to "Tango FC") to Pair(6, 0),
        (22 to "ZRP Masvingo") to Pair(1, 2),
        (22 to "Motor Sales FC") to Pair(4, 2),
        (22 to "Mugodhi FC") to Pair(1, 3),
        (22 to "Safeguard Stars") to Pair(5, 0),
        (22 to "Exor Stars") to Pair(3, 0),
        (22 to "FC Whispers") to Pair(2, 3),
        (22 to "Cotrad") to Pair(2, 0),

        // Week 23
        (23 to "Steers FC") to Pair(1, 3),
        (23 to "GZU FC") to Pair(7, 1),
        (23 to "Sparklions") to Pair(3, 3),
        (23 to "Flesk FC") to Pair(4, 1),
        (23 to "FC Duchima") to Pair(0, 6),
        (23 to "Mugodhi FC") to Pair(1, 4),
        (23 to "Light Of God") to Pair(0, 0),
        (23 to "Thorglot All Stars") to Pair(0, 3),
        (23 to "Mutimurefu") to Pair(2, 1),
        (23 to "Careful Driving Academy") to Pair(1, 0),

        // Week 24
        (24 to "Prison Warriors") to Pair(0, 1),
        (24 to "Flesk FC") to Pair(2, 4),
        (24 to "Morefire FC") to Pair(2, 3),
        (24 to "ZINWA Runde") to Pair(2, 3),
        (24 to "FC Duchima") to Pair(0, 5),
        (24 to "FC Whispers") to Pair(2, 8),
        // Thorglot All Stars vs Motor Sales FC (pending)
        (24 to "Cotrad") to Pair(2, 3),
        (24 to "Exor Stars") to Pair(0, 3),
        (24 to "Safeguard Stars") to Pair(1, 2),

        // Week 25
        (25 to "GZU FC") to Pair(2, 2),
        (25 to "Exor Stars") to Pair(1, 1),
        (25 to "Mutimurefu") to Pair(4, 1),
        (25 to "FC Duchima") to Pair(0, 1),
        (25 to "Careful Driving Academy") to Pair(4, 0),
        (25 to "Sparklions") to Pair(1, 1),
        (25 to "Thorglot All Stars") to Pair(0, 2),
        (25 to "Tango FC") to Pair(5, 2),
        (25 to "Light Of God") to Pair(1, 1),
        (25 to "Morefire FC") to Pair(0, 3),

        // Week 26
        (26 to "ZINWA Runde") to Pair(2, 1),
        (26 to "FC Duchima") to Pair(3, 0),
        (26 to "Steers FC") to Pair(4, 0),
        (26 to "Tango FC") to Pair(2, 1),
        (26 to "Flesk FC") to Pair(8, 0),
        (26 to "Morefire FC") to Pair(3, 2),
        (26 to "Mutimurefu") to Pair(0, 2),
        (26 to "Light Of God") to Pair(0, 0),
        (26 to "Careful Driving Academy") to Pair(3, 1),
        (26 to "Cotrad") to Pair(5, 2),

        // Week 27
        (27 to "Thorglot All Stars") to Pair(0, 4),
        (27 to "FC Whispers") to Pair(1, 2),
        (27 to "Light Of God") to Pair(4, 1),
        (27 to "Mugodhi FC") to Pair(1, 3),
        (27 to "Mutimurefu") to Pair(2, 1),
        // Exor Stars vs Flesk FC (pending)
        (27 to "GZU FC") to Pair(0, 3),
        (27 to "Motor Sales FC") to Pair(2, 3),
        (27 to "Sparklions") to Pair(2, 1),
        (27 to "FC Duchima") to Pair(1, 2),

        // Week 28
        (28 to "Cotrad") to Pair(3, 0),
        (28 to "Light Of God") to Pair(1, 2),
        (28 to "Morefire FC") to Pair(0, 3),
        (28 to "Flesk FC") to Pair(3, 0),
        (28 to "Tango FC") to Pair(0, 8),
        (28 to "Steers FC") to Pair(5, 0),
        (28 to "GZU FC") to Pair(0, 3),
        (28 to "Motor Sales FC") to Pair(2, 1),
        (28 to "FC Duchima") to Pair(2, 2),
        (28 to "FC Whispers") to Pair(2, 3),

        // Week 29
        (29 to "Prison Warriors") to Pair(3, 4),
        (29 to "Careful Driving Academy") to Pair(4, 1),
        (29 to "Safeguard Stars") to Pair(2, 0),
        // Light Of God vs Mutimurefu (pending)
        (29 to "Mugodhi FC") to Pair(1, 2),
        (29 to "Morefire FC") to Pair(0, 3),
        (29 to "ZRP Masvingo") to Pair(3, 0),
        (29 to "Flesk FC") to Pair(3, 0),
        (29 to "Steers FC") to Pair(8, 0),
        (29 to "ZINWA Runde") to Pair(1, 0),

        // Week 30
        (30 to "Prison Warriors") to Pair(1, 2),
        (30 to "Safeguard Stars") to Pair(1, 2),
        (30 to "Thorglot All Stars") to Pair(2, 1),
        (30 to "Morefire FC") to Pair(3, 3),
        (30 to "FC Whispers") to Pair(0, 3),
        (30 to "GZU FC") to Pair(1, 3),
        (30 to "Tango FC") to Pair(0, 3),
        (30 to "Motor Sales FC") to Pair(0, 2),
        (30 to "FC Duchima") to Pair(1, 10),
        (30 to "Steers FC") to Pair(2, 0),

        // Week 31
        (31 to "Prison Warriors") to Pair(1, 2),
        (31 to "Safeguard Stars") to Pair(4, 0),
        (31 to "Careful Driving Academy") to Pair(2, 0),
        (31 to "Motor Sales FC") to Pair(2, 1),
        (31 to "Thorglot All Stars") to Pair(3, 2),
        (31 to "FC Duchima") to Pair(2, 4),
        (31 to "ZINWA Runde") to Pair(1, 3),
        (31 to "Sparklions") to Pair(0, 0),
        (31 to "Steers FC") to Pair(0, 0),
        (31 to "Flesk FC") to Pair(0, 1),

        // Week 32
        (32 to "Prison Warriors") to Pair(0, 1),
        (32 to "Mugodhi FC") to Pair(2, 1),
        (32 to "Morefire FC") to Pair(4, 2),
        // Cotrad vs Flesk FC (pending)
        (32 to "Careful Driving Academy") to Pair(2, 2),
        (32 to "Safeguard Stars") to Pair(1, 2),
        (32 to "Sparklions") to Pair(1, 0),
        (32 to "Exor Stars") to Pair(2, 2),
        (32 to "GZU FC") to Pair(2, 0),
        (32 to "Motor Sales FC") to Pair(3, 2),

        // Week 33
        (33 to "Prison Warriors") to Pair(1, 1),
        (33 to "GZU FC") to Pair(0, 7),
        (33 to "FC Duchima") to Pair(1, 3),
        (33 to "Mutimurefu") to Pair(1, 1),
        (33 to "Sparklions") to Pair(0, 0),
        (33 to "Steers FC") to Pair(5, 0),
        (33 to "Tango FC") to Pair(0, 1),
        (33 to "Flesk FC") to Pair(1, 0),
        // FC Whispers vs Morefire FC (pending)
        (33 to "Light Of God") to Pair(4, 1)
    )

    // Complete 38-Week Season: Weeks 1-19 (First Leg) + Weeks 20-38 (Exact Return Leg with Reversed Home/Away)
    val allSeasonMatches: List<PreloadedMatch> = firstLegMatches + firstLegMatches.map { m ->
        val weekNum = firstLegToSecondLegWeekMap[m.week] ?: (m.week + 19)
        val homeTeam = m.awayTeamName
        val awayTeam = m.homeTeamName
        val score = secondLegKnownScores[weekNum to homeTeam]
        val refName = when (weekNum) {
            20 -> week20RefereeMap[homeTeam]
            21 -> week21RefereeMap[homeTeam]
            22 -> week22RefereeMap[homeTeam]
            else -> null
        }
        PreloadedMatch(
            week = weekNum,
            homeTeamName = homeTeam,
            awayTeamName = awayTeam,
            hGoals = score?.first,
            aGoals = score?.second,
            defaultRefereeName = if (refName != null && refName != "TBA") refName else null
        )
    }.sortedBy { it.week }

    // Official Top Goal Scorers (Weeks 1 to 19)
    val defaultGoalScorers = listOf(
        // 16 GOALS
        GoalScorerEntity(name = "Tatenda Ziwengwa", team = "Exor Stars", goals = 16),

        // 14 GOALS
        GoalScorerEntity(name = "Tanaka Manyokovere", team = "Safeguard", goals = 14),
        GoalScorerEntity(name = "Allan Kurauone", team = "Morefire FC", goals = 14),

        // 9 GOALS
        GoalScorerEntity(name = "Edrice Mujeyi", team = "Tango FC", goals = 9),
        GoalScorerEntity(name = "McDonald Nyati", team = "Flesk United FC", goals = 9),

        // 8 GOALS
        GoalScorerEntity(name = "Tinashe Tofa", team = "FC Whispers", goals = 8),
        GoalScorerEntity(name = "Tino Mavende", team = "Careful Driving Academy", goals = 8),
        GoalScorerEntity(name = "Codza", team = "Exor Stars", goals = 8),
        GoalScorerEntity(name = "Marlon Gogode", team = "Mugodhi FC", goals = 8),
        GoalScorerEntity(name = "Freeman Sibanda", team = "ZRP", goals = 8),

        // 7 GOALS
        GoalScorerEntity(name = "Terrance Shaka", team = "Sparklions", goals = 7),
        GoalScorerEntity(name = "Tawanda Mugwinyi", team = "Sparklions", goals = 7),
        GoalScorerEntity(name = "Motion Tshuma", team = "Careful Driving Academy", goals = 7),
        GoalScorerEntity(name = "Simbarashe Ruvangu", team = "Flesk United FC", goals = 7),
        GoalScorerEntity(name = "Tinotenda Mazani", team = "Flesk United FC", goals = 7),

        // 6 GOALS
        GoalScorerEntity(name = "Cosmas Chenjerai", team = "FC Duchima", goals = 6),
        GoalScorerEntity(name = "Godwin Runatsa", team = "Motorsales", goals = 6),
        GoalScorerEntity(name = "Doubt Banda", team = "Light Of God", goals = 6),
        GoalScorerEntity(name = "Brian Chikawa", team = "Sparklions", goals = 6),
        GoalScorerEntity(name = "Given", team = "Exor Stars", goals = 6),
        GoalScorerEntity(name = "Kelvin Mawanise", team = "Flesk United FC", goals = 6),

        // 5 GOALS
        GoalScorerEntity(name = "Tafadzwa Ndevo", team = "Careful Driving Academy", goals = 5),
        GoalScorerEntity(name = "Handsome", team = "Steers", goals = 5),
        GoalScorerEntity(name = "Evans Kuimba", team = "Motorsales", goals = 5),
        GoalScorerEntity(name = "Wandile Ndhovu", team = "FC Whispers", goals = 5),
        GoalScorerEntity(name = "James", team = "Exor Stars", goals = 5),
        GoalScorerEntity(name = "Tafadzwa Maguranye", team = "GZU FC", goals = 5),

        // 4 GOALS
        GoalScorerEntity(name = "Richard Mazhambe", team = "Light Of God", goals = 4),
        GoalScorerEntity(name = "Owen Tatsaukana", team = "ZRP", goals = 4),
        GoalScorerEntity(name = "Moses Muchemwa", team = "ZRP", goals = 4),
        GoalScorerEntity(name = "Vengai Hwachi", team = "ZRP", goals = 4),
        GoalScorerEntity(name = "Allan Svibira", team = "GZU FC", goals = 4),
        GoalScorerEntity(name = "Tatenda Mabhiza", team = "Mugodhi FC", goals = 4),
        GoalScorerEntity(name = "Takudzwa Mazodze", team = "Safeguard", goals = 4),

        // 3 GOALS
        GoalScorerEntity(name = "Vincent Mukumba", team = "Tango FC", goals = 3),
        GoalScorerEntity(name = "Bezel Kureva", team = "Morefire FC", goals = 3),
        GoalScorerEntity(name = "Isaac Manyatela", team = "FC Whispers", goals = 3),
        GoalScorerEntity(name = "Nelson", team = "Motorsales", goals = 3),
        GoalScorerEntity(name = "Peter Chirwa", team = "GZU FC", goals = 3),
        GoalScorerEntity(name = "Cowen Dziva", team = "GZU FC", goals = 3),
        GoalScorerEntity(name = "Ronald Msindo", team = "GZU FC", goals = 3),
        GoalScorerEntity(name = "Eric Mapfumo", team = "Careful Driving Academy", goals = 3),
        GoalScorerEntity(name = "Halaand", team = "Careful Driving Academy", goals = 3),
        GoalScorerEntity(name = "Tafadzwa Mutsoka", team = "Mugodhi FC", goals = 3),
        GoalScorerEntity(name = "Chaka Author", team = "Mugodhi FC", goals = 3),
        GoalScorerEntity(name = "Gafa", team = "Exor Stars", goals = 3),
        GoalScorerEntity(name = "Ossy", team = "Exor Stars", goals = 3),
        GoalScorerEntity(name = "Tanaka Tizai", team = "Safeguard", goals = 3),

        // 2 GOALS
        GoalScorerEntity(name = "Edward Mapuranga", team = "Tango FC", goals = 2),
        GoalScorerEntity(name = "Abel Makuvise", team = "Tango FC", goals = 2),
        GoalScorerEntity(name = "Chris Moyo", team = "Careful Driving Academy", goals = 2),
        GoalScorerEntity(name = "Lawrence", team = "Careful Driving Academy", goals = 2),
        GoalScorerEntity(name = "Marven", team = "Careful Driving Academy", goals = 2),
        GoalScorerEntity(name = "Gift Sithole", team = "GZU FC", goals = 2),
        GoalScorerEntity(name = "Gellie Chuma", team = "Sparklions", goals = 2),
        GoalScorerEntity(name = "Takudzwa Mupudzi", team = "Sparklions", goals = 2),
        GoalScorerEntity(name = "Behave Mabwinye", team = "Mugodhi FC", goals = 2),
        GoalScorerEntity(name = "Ishmael", team = "Mugodhi FC", goals = 2),
        GoalScorerEntity(name = "Kwedu James Musoni", team = "Morefire FC", goals = 2),
        GoalScorerEntity(name = "Blessing", team = "Morefire FC", goals = 2),
        GoalScorerEntity(name = "Nyasha Maroveke", team = "Safeguard", goals = 2),
        GoalScorerEntity(name = "Isheunesu Masukunye", team = "Safeguard", goals = 2),
        GoalScorerEntity(name = "Sean Gora", team = "Safeguard", goals = 2),
        GoalScorerEntity(name = "Give", team = "Exor Stars", goals = 2),
        GoalScorerEntity(name = "Manex", team = "Exor Stars", goals = 2),
        GoalScorerEntity(name = "Moyo T", team = "Flesk United FC", goals = 2),
        GoalScorerEntity(name = "Sydney", team = "Flesk United FC", goals = 2),
        GoalScorerEntity(name = "Hwata T", team = "Flesk United FC", goals = 2),

        // 1 GOAL
        GoalScorerEntity(name = "Munyaradzi Munyeketi", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Patrick R. Chikwashiwa", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Gerald Wafawanaka", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Kudzai Muganhu", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Providence Mashuro", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Tafadzwa Magande", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Panashe Vaiya", team = "Tango FC", goals = 1),
        GoalScorerEntity(name = "Blessed", team = "FC Whispers", goals = 1),
        GoalScorerEntity(name = "Ephius Zvivada", team = "FC Duchima", goals = 1),
        GoalScorerEntity(name = "Wellington Mumbire", team = "FC Duchima", goals = 1),
        GoalScorerEntity(name = "Blessing Madhuviko", team = "Careful Driving Academy", goals = 1),
        GoalScorerEntity(name = "Sylvester", team = "Careful Driving Academy", goals = 1),
        GoalScorerEntity(name = "Mawindow", team = "Careful Driving Academy", goals = 1),
        GoalScorerEntity(name = "Spongy B", team = "Careful Driving Academy", goals = 1),
        GoalScorerEntity(name = "Evermore", team = "Careful Driving Academy", goals = 1),
        GoalScorerEntity(name = "Tapiwa Nyoni", team = "GZU FC", goals = 1),
        GoalScorerEntity(name = "Sam Chakatanga", team = "GZU FC", goals = 1),
        GoalScorerEntity(name = "Lovemore Mazhakwe", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Valentine Jeremiah", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Edmore Muruvi", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Cornrad Maredza", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Shalom Mupura", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Thembinkosi Mazivazvose", team = "Sparklions", goals = 1),
        GoalScorerEntity(name = "Steven Marange", team = "Mugodhi FC", goals = 1),
        GoalScorerEntity(name = "Onward", team = "Mugodhi FC", goals = 1),
        GoalScorerEntity(name = "Brighton Maseko", team = "Morefire FC", goals = 1),
        GoalScorerEntity(name = "Trust", team = "Morefire FC", goals = 1),
        GoalScorerEntity(name = "Lennox Hamandishe", team = "Morefire FC", goals = 1),
        GoalScorerEntity(name = "Mutambi Tinotenda", team = "Light Of God", goals = 1),
        GoalScorerEntity(name = "Pardon Makowa", team = "Motorsales", goals = 1),
        GoalScorerEntity(name = "Panashe Janyure", team = "Motorsales", goals = 1),
        GoalScorerEntity(name = "Ishmael", team = "Steers", goals = 1),
        GoalScorerEntity(name = "Pardon Mujeuri", team = "Steers", goals = 1),
        GoalScorerEntity(name = "Gwenhamo", team = "Steers", goals = 1),
        GoalScorerEntity(name = "Talent Zvidzai", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "John Murinye", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "Simon Mabhiza", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "Arnold Makusha", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "Isaac Dzupurwa", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "Tapiwa Mazhizha", team = "Safeguard", goals = 1),
        GoalScorerEntity(name = "Elson Mazodze", team = "ZRP", goals = 1),
        GoalScorerEntity(name = "B. Matsika", team = "ZRP", goals = 1),
        GoalScorerEntity(name = "Shepherd", team = "ZRP", goals = 1),
        GoalScorerEntity(name = "Chenjerai Chishiri", team = "ZRP", goals = 1),
        GoalScorerEntity(name = "Chimhiti C", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Belton", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Brendon", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Anesu", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Chakonda M", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Bruce", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Mazani S", team = "Flesk United FC", goals = 1),
        GoalScorerEntity(name = "Chimbindi C", team = "Flesk United FC", goals = 1)
    )
}
