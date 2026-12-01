package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.DEFAULT_SEASON_NAME
import com.example.ScorerStat
import com.example.StandingRow
import com.example.data.MatchEntity
import com.example.data.RefereeEntity
import com.example.data.isAwayWalkoverDefault
import com.example.data.isHomeWalkoverDefault
import com.example.data.isStandardResult
import com.example.formatDate
import com.example.normalizeSeasonName
import java.io.File
import java.io.FileOutputStream

private fun shareBitmapPng(context: Context, bitmap: Bitmap, fileName: String, chooserTitle: String) {
    try {
        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    } catch (e: Exception) {
        Toast.makeText(context, "Image export error: ${e.message}", Toast.LENGTH_LONG).show()
    } finally {
        bitmap.recycle()
    }
}

private fun drawCardHeaderAndFooter(
    canvas: Canvas,
    width: Int,
    height: Int,
    title: String,
    subtitle: String
) {
    // Rich deep navy background gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                Color.parseColor("#0B162C"),
                Color.parseColor("#111F3B"),
                Color.parseColor("#0A1324")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Top emerald/gold accent ribbon
    val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, width.toFloat(), 0f,
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), 12f, ribbonPaint)

    // Header badge
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A355B")
    }
    canvas.drawRoundRect(RectF(44f, 40f, width - 44f, 168f), 24f, 24f, pillPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(title, 72f, 96f, titlePaint)

    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34D399")
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(subtitle, 72f, 138f, subPaint)

    // Footer strip
    val footerLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#334155")
        strokeWidth = 2f
    }
    canvas.drawLine(44f, height - 74f, width - 44f, height - 74f, footerLinePaint)

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = 21f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("#MOSSL for Socializing  •  © 2026 Nawaz", 48f, height - 34f, footerPaint)
}

fun shareStandingsImageCard(
    context: Context,
    standings: List<StandingRow>,
    currentWeek: Int,
    seasonName: String = DEFAULT_SEASON_NAME
) {
    if (standings.isEmpty()) {
        Toast.makeText(context, "No standings data to export.", Toast.LENGTH_SHORT).show()
        return
    }
    val width = 1080
    val rowHeight = 52
    val height = 270 + (standings.size * rowHeight) + 120
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cleanSeason = normalizeSeasonName(seasonName).uppercase()
    drawCardHeaderAndFooter(
        canvas = canvas,
        width = width,
        height = height,
        title = "$cleanSeason — LEAGUE TABLE",
        subtitle = "Official Standings • Matchweek $currentWeek"
    )

    // Column headers
    val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B") }
    canvas.drawRoundRect(RectF(44f, 190f, width - 44f, 244f), 14f, 14f, headerBg)

    val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = 21f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val colRightPaint = Paint(colPaint).apply { textAlign = Paint.Align.RIGHT }

    val hy = 224f
    canvas.drawText("#", 68f, hy, colPaint)
    canvas.drawText("CLUB", 122f, hy, colPaint)
    canvas.drawText("P", 600f, hy, colRightPaint)
    canvas.drawText("W", 672f, hy, colRightPaint)
    canvas.drawText("D", 744f, hy, colRightPaint)
    canvas.drawText("L", 816f, hy, colRightPaint)
    canvas.drawText("GD", 904f, hy, colRightPaint)
    canvas.drawText("PTS", 1012f, hy, colRightPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 23f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0")
        textSize = 22f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    val ptsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        textSize = 24f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    standings.forEachIndexed { idx, s ->
        val pos = idx + 1
        val top = 258f + idx * rowHeight
        val rowRect = RectF(44f, top, width - 44f, top + rowHeight - 6f)

        val rowBgColor = when {
            pos in 1..4 -> Color.parseColor("#132F24")
            pos in 5..7 -> Color.parseColor("#162844")
            pos in 17..20 -> Color.parseColor("#351822")
            idx % 2 == 0 -> Color.parseColor("#141E30")
            else -> Color.parseColor("#192438")
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rowBgColor }
        canvas.drawRoundRect(rowRect, 10f, 10f, rowPaint)

        val zoneColor = when (pos) {
            in 1..4 -> Color.parseColor("#34D399")
            in 5..7 -> Color.parseColor("#60A5FA")
            in 17..20 -> Color.parseColor("#F87171")
            else -> Color.TRANSPARENT
        }
        if (zoneColor != Color.TRANSPARENT) {
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = zoneColor }
            canvas.drawRoundRect(RectF(48f, top + 6f, 56f, top + rowHeight - 12f), 4f, 4f, barPaint)
        }

        val cy = top + 31f
        val rankPaint = Paint(textPaint).apply {
            color = if (zoneColor != Color.TRANSPARENT) zoneColor else Color.parseColor("#CBD5E1")
            textSize = 22f
        }
        canvas.drawText("$pos", 68f, cy, rankPaint)

        val maxClubName = if (s.name.length > 22) s.name.take(21) + "…" else s.name
        canvas.drawText(maxClubName, 122f, cy, textPaint)
        canvas.drawText("${s.played}", 600f, cy, numPaint)
        canvas.drawText("${s.won}", 672f, cy, numPaint)
        canvas.drawText("${s.drawn}", 744f, cy, numPaint)
        canvas.drawText("${s.lost}", 816f, cy, numPaint)

        val gdStr = if (s.goalDifference > 0) "+${s.goalDifference}" else "${s.goalDifference}"
        val gdPaint = Paint(numPaint).apply {
            color = when {
                s.goalDifference > 0 -> Color.parseColor("#4ADE80")
                s.goalDifference < 0 -> Color.parseColor("#F87171")
                else -> Color.parseColor("#94A3B8")
            }
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(gdStr, 904f, cy, gdPaint)
        canvas.drawText("${s.points}", 1012f, cy, ptsPaint)
    }

    val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val legendY = height - 92f
    canvas.drawText("● 1–4 Promotion    ● 5–7 Play-offs    ● 17–20 Relegation", 56f, legendY, legendPaint)

    shareBitmapPng(
        context = context,
        bitmap = bitmap,
        fileName = "mossl_standings_wk$currentWeek.png",
        chooserTitle = "Share League Table Image"
    )
}

fun shareMatchweekImageCard(
    context: Context,
    matches: List<MatchEntity>,
    referees: List<RefereeEntity>,
    week: Int,
    isResultsMode: Boolean,
    includeReferees: Boolean,
    seasonName: String = DEFAULT_SEASON_NAME
) {
    val weekMatches = matches.filter { it.week == week }
    if (weekMatches.isEmpty()) {
        Toast.makeText(context, "No fixtures found for Week $week.", Toast.LENGTH_SHORT).show()
        return
    }
    val width = 1080
    val rowHeight = if (includeReferees) 114 else 92
    val height = 230 + (weekMatches.size * rowHeight) + 110
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cleanSeason = normalizeSeasonName(seasonName).uppercase()
    val dateLabel = formatDate(weekMatches.firstOrNull()?.dateStr ?: "")
    val title = if (isResultsMode) "$cleanSeason — WEEK $week RESULTS" else "$cleanSeason — WEEK $week FIXTURES"
    val sub = if (isResultsMode) "Matchday Results • $dateLabel" else "Kick-off 3:00 PM • $dateLabel"

    drawCardHeaderAndFooter(canvas, width, height, title, sub)

    val teamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        textSize = 28f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = 19f
    }

    weekMatches.forEachIndexed { idx, m ->
        val top = 198f + idx * rowHeight
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (idx % 2 == 0) Color.parseColor("#16233B") else Color.parseColor("#1B2A46")
        }
        canvas.drawRoundRect(RectF(44f, top, width - 44f, top + rowHeight - 10f), 16f, 16f, cardPaint)

        val homePaint = Paint(teamPaint).apply { textAlign = Paint.Align.RIGHT }
        val awayPaint = Paint(teamPaint).apply { textAlign = Paint.Align.LEFT }

        val homeName = if (m.homeTeamName.length > 18) m.homeTeamName.take(17) + "…" else m.homeTeamName
        val awayName = if (m.awayTeamName.length > 18) m.awayTeamName.take(17) + "…" else m.awayTeamName

        val centerY = top + 40f
        canvas.drawText(homeName, 458f, centerY, homePaint)
        canvas.drawText(awayName, 622f, centerY, awayPaint)

        val centerBox = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when {
                m.isWalkover -> Color.parseColor("#4C1D95")
                m.isAbandoned -> Color.parseColor("#7C2D12")
                m.isPostponed -> Color.parseColor("#78350F")
                m.isStandardResult -> Color.parseColor("#065F46")
                else -> Color.parseColor("#1E3A5F")
            }
        }
        canvas.drawRoundRect(RectF(476f, top + 12f, 604f, top + 54f), 12f, 12f, centerBox)

        val badgeText = when {
            isResultsMode && (m.isStandardResult || m.isWalkover || m.isAbandoned) ->
                "${m.hGoals ?: 0} - ${m.aGoals ?: 0}"
            m.isPostponed -> "PPD"
            m.isNoResult -> "N/R"
            else -> "VS"
        }
        canvas.drawText(badgeText, 540f, top + 42f, scorePaint)

        val statusExtra = when {
            m.isWalkover -> {
                val def = when {
                    m.isHomeWalkoverDefault -> "${m.homeTeamName} Walkover"
                    m.isAwayWalkoverDefault -> "${m.awayTeamName} Walkover"
                    else -> "Walkover"
                }
                "Venue: ${m.venue}  •  $def"
            }
            m.isAbandoned -> "Venue: ${m.venue}  •  Abandoned ${m.abandonedMinute ?: ""}'"
            m.isPostponed -> "Venue: ${m.venue}  •  Postponed"
            else -> "Venue: ${m.venue}"
        }
        canvas.drawText(statusExtra, 68f, top + 72f, metaPaint)

        if (includeReferees) {
            val refName = referees.find { it.id == m.refereeId }?.name ?: "TBD"
            canvas.drawText("Referee: $refName", 68f, top + 96f, metaPaint)
        }
    }

    shareBitmapPng(
        context = context,
        bitmap = bitmap,
        fileName = "mossl_wk${week}_${if (isResultsMode) "results" else "fixtures"}.png",
        chooserTitle = if (isResultsMode) "Share Week $week Results Image" else "Share Week $week Fixtures Image"
    )
}

fun shareTopScorersImageCard(
    context: Context,
    scorers: List<ScorerStat>,
    seasonName: String = DEFAULT_SEASON_NAME
) {
    val topList = scorers.take(15)
    if (topList.isEmpty()) {
        Toast.makeText(context, "No goal scorers recorded yet.", Toast.LENGTH_SHORT).show()
        return
    }
    val width = 1080
    val rowHeight = 60
    val height = 230 + (topList.size * rowHeight) + 110
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cleanSeason = normalizeSeasonName(seasonName).uppercase()
    drawCardHeaderAndFooter(
        canvas = canvas,
        width = width,
        height = height,
        title = "$cleanSeason — GOLDEN BOOT",
        subtitle = "Leading Goal Scorers Leaderboard"
    )

    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val clubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = 21f
    }
    val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        textSize = 26f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    topList.forEachIndexed { idx, s ->
        val top = 198f + idx * rowHeight
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (idx == 0) Color.parseColor("#3B2E12") else if (idx % 2 == 0) Color.parseColor("#16233B") else Color.parseColor("#1B2A46")
        }
        canvas.drawRoundRect(RectF(44f, top, width - 44f, top + rowHeight - 8f), 12f, 12f, bgPaint)

        val rankPaint = Paint(namePaint).apply {
            color = when (idx) {
                0 -> Color.parseColor("#FBBF24")
                1 -> Color.parseColor("#CBD5E1")
                2 -> Color.parseColor("#F59E0B")
                else -> Color.parseColor("#64748B")
            }
        }
        canvas.drawText("#${idx + 1}", 68f, top + 36f, rankPaint)
        canvas.drawText(s.name, 148f, top + 36f, namePaint)
        canvas.drawText(s.team, 540f, top + 36f, clubPaint)
        canvas.drawText("${s.goals} Goals", 1010f, top + 36f, goalPaint)
    }

    shareBitmapPng(
        context = context,
        bitmap = bitmap,
        fileName = "mossl_top_scorers.png",
        chooserTitle = "Share Top Scorers Image"
    )
}
