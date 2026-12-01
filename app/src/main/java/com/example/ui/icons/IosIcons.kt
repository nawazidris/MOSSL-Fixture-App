package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * SF-Symbol-inspired iOS vector icons built with clean Cupertino strokes and geometry.
 */
object IosIcons {

    private val strokeColor = SolidColor(Color.Black)
    private val fillColor = SolidColor(Color.Black)

    val HouseOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "HouseOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 10.5f)
                lineTo(12f, 3f)
                lineTo(21f, 10.5f)
                moveTo(5f, 9.2f)
                verticalLineTo(19.5f)
                curveTo(5f, 20.33f, 5.67f, 21f, 6.5f, 21f)
                horizontalLineTo(9.5f)
                verticalLineTo(15f)
                curveTo(9.5f, 14.17f, 10.17f, 13.5f, 11f, 13.5f)
                horizontalLineTo(13f)
                curveTo(13.83f, 13.5f, 14.5f, 14.17f, 14.5f, 15f)
                verticalLineTo(21f)
                horizontalLineTo(17.5f)
                curveTo(18.33f, 21f, 19f, 20.33f, 19f, 19.5f)
                verticalLineTo(9.2f)
            }
        }.build()
    }

    val HouseFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "HouseFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = fillColor) {
                moveTo(11.35f, 2.55f)
                curveTo(11.73f, 2.24f, 12.27f, 2.24f, 12.65f, 2.55f)
                lineTo(21.15f, 9.63f)
                curveTo(21.61f, 10.01f, 21.34f, 10.75f, 20.74f, 10.75f)
                horizontalLineTo(19.5f)
                verticalLineTo(19.5f)
                curveTo(19.5f, 20.6f, 18.6f, 21.5f, 17.5f, 21.5f)
                horizontalLineTo(14.5f)
                curveTo(14.09f, 21.5f, 13.75f, 21.16f, 13.75f, 20.75f)
                verticalLineTo(15.25f)
                curveTo(13.75f, 14.56f, 13.19f, 14f, 12.5f, 14f)
                horizontalLineTo(11.5f)
                curveTo(10.81f, 14f, 10.25f, 14.56f, 10.25f, 15.25f)
                verticalLineTo(20.75f)
                curveTo(10.25f, 21.16f, 9.91f, 21.5f, 9.5f, 21.5f)
                horizontalLineTo(6.5f)
                curveTo(5.4f, 21.5f, 4.5f, 20.6f, 4.5f, 19.5f)
                verticalLineTo(10.75f)
                horizontalLineTo(3.26f)
                curveTo(2.66f, 10.75f, 2.39f, 10.01f, 2.85f, 9.63f)
                close()
            }
        }.build()
    }

    val CalendarOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "CalendarOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 4.5f)
                horizontalLineTo(18.5f)
                curveTo(19.88f, 4.5f, 21f, 5.62f, 21f, 7f)
                verticalLineTo(18.5f)
                curveTo(21f, 19.88f, 19.88f, 21f, 18.5f, 21f)
                horizontalLineTo(5.5f)
                curveTo(4.12f, 21f, 3f, 19.88f, 3f, 18.5f)
                verticalLineTo(7f)
                curveTo(3f, 5.62f, 4.12f, 4.5f, 5.5f, 4.5f)
                close()
                moveTo(8f, 2.5f)
                verticalLineTo(5.5f)
                moveTo(16f, 2.5f)
                verticalLineTo(5.5f)
                moveTo(3f, 9.2f)
                horizontalLineTo(21f)
                moveTo(7.5f, 13.5f)
                horizontalLineTo(9.5f)
                moveTo(14.5f, 13.5f)
                horizontalLineTo(16.5f)
                moveTo(7.5f, 17f)
                horizontalLineTo(9.5f)
                moveTo(14.5f, 17f)
                horizontalLineTo(16.5f)
            }
        }.build()
    }

    val CalendarFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "CalendarFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = fillColor,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(7.75f, 2.25f)
                curveTo(8.16f, 2.25f, 8.5f, 2.59f, 8.5f, 3f)
                verticalLineTo(4f)
                horizontalLineTo(15.5f)
                verticalLineTo(3f)
                curveTo(15.5f, 2.59f, 15.84f, 2.25f, 16.25f, 2.25f)
                curveTo(16.66f, 2.25f, 17f, 2.59f, 17f, 3f)
                verticalLineTo(4f)
                horizontalLineTo(18.5f)
                curveTo(20.16f, 4f, 21.5f, 5.34f, 21.5f, 7f)
                verticalLineTo(18.5f)
                curveTo(21.5f, 20.16f, 20.16f, 21.5f, 18.5f, 21.5f)
                horizontalLineTo(5.5f)
                curveTo(3.84f, 21.5f, 2.5f, 20.16f, 2.5f, 18.5f)
                verticalLineTo(7f)
                curveTo(2.5f, 5.34f, 3.84f, 4f, 5.5f, 4f)
                horizontalLineTo(7f)
                verticalLineTo(3f)
                curveTo(7f, 2.59f, 7.34f, 2.25f, 7.75f, 2.25f)
                close()
                moveTo(4.25f, 9.5f)
                verticalLineTo(18.5f)
                curveTo(4.25f, 19.19f, 4.81f, 19.75f, 5.5f, 19.75f)
                horizontalLineTo(18.5f)
                curveTo(19.19f, 19.75f, 19.75f, 19.19f, 19.75f, 18.5f)
                verticalLineTo(9.5f)
                horizontalLineTo(4.25f)
                close()
                moveTo(7.25f, 12.25f)
                horizontalLineTo(10.25f)
                verticalLineTo(14.25f)
                horizontalLineTo(7.25f)
                close()
                moveTo(13.75f, 12.25f)
                horizontalLineTo(16.75f)
                verticalLineTo(14.25f)
                horizontalLineTo(13.75f)
                close()
                moveTo(7.25f, 16f)
                horizontalLineTo(10.25f)
                verticalLineTo(18f)
                horizontalLineTo(7.25f)
                close()
            }
        }.build()
    }

    val TrophyOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "TrophyOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4f)
                horizontalLineTo(17f)
                verticalLineTo(10.5f)
                curveTo(17f, 13.26f, 14.76f, 15.5f, 12f, 15.5f)
                curveTo(9.24f, 15.5f, 7f, 13.26f, 7f, 10.5f)
                verticalLineTo(4f)
                close()
                moveTo(7f, 5.5f)
                horizontalLineTo(4.2f)
                curveTo(3.54f, 5.5f, 3f, 6.04f, 3f, 6.7f)
                verticalLineTo(7.8f)
                curveTo(3f, 9.8f, 4.6f, 11.4f, 6.6f, 11.4f)
                horizontalLineTo(7f)
                moveTo(17f, 5.5f)
                horizontalLineTo(19.8f)
                curveTo(20.46f, 5.5f, 21f, 6.04f, 21f, 6.7f)
                verticalLineTo(7.8f)
                curveTo(21f, 9.8f, 19.4f, 11.4f, 17.4f, 11.4f)
                horizontalLineTo(17f)
                moveTo(12f, 15.5f)
                verticalLineTo(19.5f)
                moveTo(8f, 20.5f)
                horizontalLineTo(16f)
            }
        }.build()
    }

    val TrophyFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "TrophyFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = fillColor) {
                moveTo(6.5f, 3.25f)
                horizontalLineTo(17.5f)
                curveTo(17.91f, 3.25f, 18.25f, 3.59f, 18.25f, 4f)
                verticalLineTo(5f)
                horizontalLineTo(20f)
                curveTo(21.1f, 5f, 22f, 5.9f, 22f, 7f)
                verticalLineTo(8f)
                curveTo(22f, 10.48f, 20.06f, 12.5f, 17.61f, 12.69f)
                curveTo(16.82f, 14.55f, 15.09f, 15.9f, 13f, 16.17f)
                verticalLineTo(19.25f)
                horizontalLineTo(16f)
                curveTo(16.41f, 19.25f, 16.75f, 19.59f, 16.75f, 20f)
                curveTo(16.75f, 20.41f, 16.41f, 20.75f, 16f, 20.75f)
                horizontalLineTo(8f)
                curveTo(7.59f, 20.75f, 7.25f, 20.41f, 7.25f, 20f)
                curveTo(7.25f, 19.59f, 7.59f, 19.25f, 8f, 19.25f)
                horizontalLineTo(11f)
                verticalLineTo(16.17f)
                curveTo(8.91f, 15.9f, 7.18f, 14.55f, 6.39f, 12.69f)
                curveTo(3.94f, 12.5f, 2f, 10.48f, 2f, 8f)
                verticalLineTo(7f)
                curveTo(2f, 5.9f, 2.9f, 5f, 4f, 5f)
                horizontalLineTo(5.75f)
                verticalLineTo(4f)
                curveTo(5.75f, 3.59f, 6.09f, 3.25f, 6.5f, 3.25f)
                close()
                moveTo(4f, 6.75f)
                curveTo(3.86f, 6.75f, 3.75f, 6.86f, 3.75f, 7f)
                verticalLineTo(8f)
                curveTo(3.75f, 9.43f, 4.69f, 10.64f, 5.98f, 11.02f)
                curveTo(5.83f, 10.52f, 5.75f, 9.99f, 5.75f, 9.45f)
                verticalLineTo(6.75f)
                horizontalLineTo(4f)
                close()
                moveTo(20.25f, 7f)
                curveTo(20.25f, 6.86f, 20.14f, 6.75f, 20f, 6.75f)
                horizontalLineTo(18.25f)
                verticalLineTo(9.45f)
                curveTo(18.25f, 9.99f, 18.17f, 10.52f, 18.02f, 11.02f)
                curveTo(19.31f, 10.64f, 20.25f, 9.43f, 20.25f, 8f)
                verticalLineTo(7f)
                close()
            }
        }.build()
    }

    val ChartBarOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChartBarOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 19.5f)
                horizontalLineTo(20f)
                moveTo(5.5f, 19.5f)
                verticalLineTo(13f)
                curveTo(5.5f, 12.45f, 5.95f, 12f, 6.5f, 12f)
                horizontalLineTo(8.5f)
                curveTo(9.05f, 12f, 9.5f, 12.45f, 9.5f, 13f)
                verticalLineTo(19.5f)
                moveTo(10.5f, 19.5f)
                verticalLineTo(6f)
                curveTo(10.5f, 5.45f, 10.95f, 5f, 11.5f, 5f)
                horizontalLineTo(13.5f)
                curveTo(14.05f, 5f, 14.5f, 5.45f, 14.5f, 6f)
                verticalLineTo(19.5f)
                moveTo(15.5f, 19.5f)
                verticalLineTo(9.5f)
                curveTo(15.5f, 8.95f, 15.95f, 8.5f, 16.5f, 8.5f)
                horizontalLineTo(18.5f)
                curveTo(19.05f, 8.5f, 19.5f, 8.95f, 19.5f, 9.5f)
                verticalLineTo(19.5f)
            }
        }.build()
    }

    val ChartBarFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChartBarFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = fillColor) {
                // Bar 1
                moveTo(5f, 12.5f)
                curveTo(5f, 11.67f, 5.67f, 11f, 6.5f, 11f)
                horizontalLineTo(8.5f)
                curveTo(9.33f, 11f, 10f, 11.67f, 10f, 12.5f)
                verticalLineTo(19.5f)
                horizontalLineTo(5f)
                close()
                // Bar 2
                moveTo(10.5f, 5.5f)
                curveTo(10.5f, 4.67f, 11.17f, 4f, 12f, 4f)
                horizontalLineTo(13.5f)
                curveTo(14.33f, 4f, 15f, 4.67f, 15f, 5.5f)
                verticalLineTo(19.5f)
                horizontalLineTo(10.5f)
                close()
                // Bar 3
                moveTo(15.5f, 9.5f)
                curveTo(15.5f, 8.67f, 16.17f, 8f, 17f, 8f)
                horizontalLineTo(18.5f)
                curveTo(19.33f, 8f, 20f, 8.67f, 20f, 9.5f)
                verticalLineTo(19.5f)
                horizontalLineTo(15.5f)
                close()
                // Baseline
                moveTo(3.5f, 19.25f)
                horizontalLineTo(21f)
                curveTo(21.41f, 19.25f, 21.75f, 19.59f, 21.75f, 20f)
                curveTo(21.75f, 20.41f, 21.41f, 20.75f, 21f, 20.75f)
                horizontalLineTo(3.5f)
                curveTo(3.09f, 20.75f, 2.75f, 20.41f, 2.75f, 20f)
                curveTo(2.75f, 19.59f, 3.09f, 19.25f, 3.5f, 19.25f)
                close()
            }
        }.build()
    }

    val GridOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "GridOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top-left
                moveTo(5f, 4f)
                horizontalLineTo(9.5f)
                curveTo(10.05f, 4f, 10.5f, 4.45f, 10.5f, 5f)
                verticalLineTo(9.5f)
                curveTo(10.5f, 10.05f, 10.05f, 10.5f, 9.5f, 10.5f)
                horizontalLineTo(5f)
                curveTo(4.45f, 10.5f, 4f, 10.05f, 4f, 9.5f)
                verticalLineTo(5f)
                curveTo(4f, 4.45f, 4.45f, 4f, 5f, 4f)
                close()
                // Top-right
                moveTo(14.5f, 4f)
                horizontalLineTo(19f)
                curveTo(19.55f, 4f, 20f, 4.45f, 20f, 5f)
                verticalLineTo(9.5f)
                curveTo(20f, 10.05f, 19.55f, 10.5f, 19f, 10.5f)
                horizontalLineTo(14.5f)
                curveTo(13.95f, 10.5f, 13.5f, 10.05f, 13.5f, 9.5f)
                verticalLineTo(5f)
                curveTo(13.5f, 4.45f, 13.95f, 4f, 14.5f, 4f)
                close()
                // Bottom-left
                moveTo(5f, 13.5f)
                horizontalLineTo(9.5f)
                curveTo(10.05f, 13.5f, 10.5f, 13.95f, 10.5f, 14.5f)
                verticalLineTo(19f)
                curveTo(10.5f, 19.55f, 10.05f, 20f, 9.5f, 20f)
                horizontalLineTo(5f)
                curveTo(4.45f, 20f, 4f, 19.55f, 4f, 19f)
                verticalLineTo(14.5f)
                curveTo(4f, 13.95f, 4.45f, 13.5f, 5f, 13.5f)
                close()
                // Bottom-right
                moveTo(14.5f, 13.5f)
                horizontalLineTo(19f)
                curveTo(19.55f, 13.5f, 20f, 13.95f, 20f, 14.5f)
                verticalLineTo(19f)
                curveTo(20f, 19.55f, 19.55f, 20f, 19f, 20f)
                horizontalLineTo(14.5f)
                curveTo(13.95f, 20f, 13.5f, 19.55f, 13.5f, 19f)
                verticalLineTo(14.5f)
                curveTo(13.5f, 13.95f, 13.95f, 13.5f, 14.5f, 13.5f)
                close()
            }
        }.build()
    }

    val GridFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "GridFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = fillColor) {
                moveTo(5f, 3.5f)
                horizontalLineTo(9.5f)
                curveTo(10.33f, 3.5f, 11f, 4.17f, 11f, 5f)
                verticalLineTo(9.5f)
                curveTo(11f, 10.33f, 10.33f, 11f, 9.5f, 11f)
                horizontalLineTo(5f)
                curveTo(4.17f, 11f, 3.5f, 10.33f, 3.5f, 9.5f)
                verticalLineTo(5f)
                curveTo(3.5f, 4.17f, 4.17f, 3.5f, 5f, 3.5f)
                close()
                moveTo(14.5f, 3.5f)
                horizontalLineTo(19f)
                curveTo(19.83f, 3.5f, 20.5f, 4.17f, 20.5f, 5f)
                verticalLineTo(9.5f)
                curveTo(20.5f, 10.33f, 19.83f, 11f, 19f, 11f)
                horizontalLineTo(14.5f)
                curveTo(13.67f, 11f, 13f, 10.33f, 13f, 9.5f)
                verticalLineTo(5f)
                curveTo(13f, 4.17f, 13.67f, 3.5f, 14.5f, 3.5f)
                close()
                moveTo(5f, 13f)
                horizontalLineTo(9.5f)
                curveTo(10.33f, 13f, 11f, 13.67f, 11f, 14.5f)
                verticalLineTo(19f)
                curveTo(11f, 19.83f, 10.33f, 20.5f, 9.5f, 20.5f)
                horizontalLineTo(5f)
                curveTo(4.17f, 20.5f, 3.5f, 19.83f, 3.5f, 19f)
                verticalLineTo(14.5f)
                curveTo(3.5f, 13.67f, 4.17f, 13f, 5f, 13f)
                close()
                moveTo(14.5f, 13f)
                horizontalLineTo(19f)
                curveTo(19.83f, 13f, 20.5f, 13.67f, 20.5f, 14.5f)
                verticalLineTo(19f)
                curveTo(20.5f, 19.83f, 19.83f, 20.5f, 19f, 20.5f)
                horizontalLineTo(14.5f)
                curveTo(13.67f, 20.5f, 13f, 19.83f, 13f, 19f)
                verticalLineTo(14.5f)
                curveTo(13f, 13.67f, 13.67f, 13f, 14.5f, 13f)
                close()
            }
        }.build()
    }

    val ChevronLeft: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronLeft",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 5f)
                lineTo(8f, 12f)
                lineTo(15f, 19f)
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 5f)
                lineTo(16f, 12f)
                lineTo(9f, 19f)
            }
        }.build()
    }

    val ChevronDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }.build()
    }

    // Authentic iOS square.and.arrow.up share icon
    val ShareIos: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShareIos",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                verticalLineTo(14.5f)
                moveTo(8f, 6.8f)
                lineTo(12f, 2.8f)
                lineTo(16f, 6.8f)
                moveTo(8.5f, 10f)
                horizontalLineTo(6f)
                curveTo(4.9f, 10f, 4f, 10.9f, 4f, 12f)
                verticalLineTo(19f)
                curveTo(4f, 20.1f, 4.9f, 21f, 6f, 21f)
                horizontalLineTo(18f)
                curveTo(19.1f, 21f, 20f, 20.1f, 20f, 19f)
                verticalLineTo(12f)
                curveTo(20f, 10.9f, 19.1f, 10f, 18f, 10f)
                horizontalLineTo(15.5f)
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4f)
                curveTo(14.87f, 4f, 18f, 7.13f, 18f, 11f)
                curveTo(18f, 14.87f, 14.87f, 18f, 11f, 18f)
                curveTo(7.13f, 18f, 4f, 14.87f, 4f, 11f)
                curveTo(4f, 7.13f, 7.13f, 4f, 11f, 4f)
                close()
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            }
        }.build()
    }

    val PlusCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "PlusCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                curveTo(16.97f, 3f, 21f, 7.03f, 21f, 12f)
                curveTo(21f, 16.97f, 16.97f, 21f, 12f, 21f)
                curveTo(7.03f, 21f, 3f, 16.97f, 3f, 12f)
                curveTo(3f, 7.03f, 7.03f, 3f, 12f, 3f)
                close()
                moveTo(12f, 8f)
                verticalLineTo(16f)
                moveTo(8f, 12f)
                horizontalLineTo(16f)
            }
        }.build()
    }

    val Pencil: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pencil",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 3.8f)
                lineTo(20.2f, 7.5f)
                lineTo(8.5f, 19.2f)
                lineTo(3.8f, 20.2f)
                lineTo(4.8f, 15.5f)
                close()
                moveTo(14.2f, 6.1f)
                lineTo(17.9f, 9.8f)
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6.5f)
                horizontalLineTo(20f)
                moveTo(9.5f, 6.5f)
                verticalLineTo(4.2f)
                curveTo(9.5f, 3.65f, 9.95f, 3.2f, 10.5f, 3.2f)
                horizontalLineTo(13.5f)
                curveTo(14.05f, 3.2f, 14.5f, 3.65f, 14.5f, 4.2f)
                verticalLineTo(6.5f)
                moveTo(6.2f, 6.5f)
                lineTo(7.2f, 19.5f)
                curveTo(7.28f, 20.35f, 7.98f, 21f, 8.83f, 21f)
                horizontalLineTo(15.17f)
                curveTo(16.02f, 21f, 16.72f, 20.35f, 16.8f, 19.5f)
                lineTo(17.8f, 6.5f)
                moveTo(10f, 10.5f)
                verticalLineTo(17f)
                moveTo(14f, 10.5f)
                verticalLineTo(17f)
            }
        }.build()
    }

    val Checkmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "Checkmark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12.5f)
                lineTo(9.5f, 17.5f)
                lineTo(19.5f, 6.5f)
            }
        }.build()
    }

    val XMark: ImageVector by lazy {
        ImageVector.Builder(
            name = "XMark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }.build()
    }

    val PersonBadge: ImageVector by lazy {
        ImageVector.Builder(
            name = "PersonBadge",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                curveTo(14.07f, 3.5f, 15.75f, 5.18f, 15.75f, 7.25f)
                curveTo(15.75f, 9.32f, 14.07f, 11f, 12f, 11f)
                curveTo(9.93f, 11f, 8.25f, 9.32f, 8.25f, 7.25f)
                curveTo(8.25f, 5.18f, 9.93f, 3.5f, 12f, 3.5f)
                close()
                moveTo(4.5f, 20.5f)
                curveTo(5.1f, 16.3f, 8.15f, 13.8f, 12f, 13.8f)
                curveTo(15.85f, 13.8f, 18.9f, 16.3f, 19.5f, 20.5f)
            }
        }.build()
    }

    val People: ImageVector by lazy {
        ImageVector.Builder(
            name = "People",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 4.5f)
                curveTo(10.8f, 4.5f, 12.25f, 5.95f, 12.25f, 7.75f)
                curveTo(12.25f, 9.55f, 10.8f, 11f, 9f, 11f)
                curveTo(7.2f, 11f, 5.75f, 9.55f, 5.75f, 7.75f)
                curveTo(5.75f, 5.95f, 7.2f, 4.5f, 9f, 4.5f)
                close()
                moveTo(2.8f, 19.5f)
                curveTo(3.4f, 16.0f, 5.95f, 13.8f, 9f, 13.8f)
                curveTo(12.05f, 13.8f, 14.6f, 16.0f, 15.2f, 19.5f)
                moveTo(15.5f, 5.5f)
                curveTo(16.95f, 5.5f, 18.1f, 6.65f, 18.1f, 8.1f)
                curveTo(18.1f, 9.55f, 16.95f, 10.7f, 15.5f, 10.7f)
                moveTo(16.8f, 14.2f)
                curveTo(19.15f, 14.65f, 20.8f, 16.6f, 21.2f, 19.5f)
            }
        }.build()
    }

    val MapPin: ImageVector by lazy {
        ImageVector.Builder(
            name = "MapPin",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                curveTo(15.6f, 2.8f, 18.5f, 5.6f, 18.5f, 9.1f)
                curveTo(18.5f, 13.8f, 12f, 20.8f, 12f, 20.8f)
                curveTo(12f, 20.8f, 5.5f, 13.8f, 5.5f, 9.1f)
                curveTo(5.5f, 5.6f, 8.4f, 2.8f, 12f, 2.8f)
                close()
                moveTo(12f, 6.8f)
                curveTo(13.27f, 6.8f, 14.3f, 7.83f, 14.3f, 9.1f)
                curveTo(14.3f, 10.37f, 13.27f, 11.4f, 12f, 11.4f)
                curveTo(10.73f, 11.4f, 9.7f, 10.37f, 9.7f, 9.1f)
                curveTo(9.7f, 7.83f, 10.73f, 6.8f, 12f, 6.8f)
                close()
            }
        }.build()
    }

    val DocText: ImageVector by lazy {
        ImageVector.Builder(
            name = "DocText",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.5f, 3f)
                horizontalLineTo(7f)
                curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                verticalLineTo(19f)
                curveTo(5f, 20.1f, 5.9f, 21f, 7f, 21f)
                horizontalLineTo(17f)
                curveTo(18.1f, 21f, 19f, 20.1f, 19f, 19f)
                verticalLineTo(7.5f)
                close()
                moveTo(14.5f, 3f)
                verticalLineTo(7.5f)
                horizontalLineTo(19f)
                moveTo(8.5f, 11.5f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 15f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 18f)
                horizontalLineTo(12.5f)
            }
        }.build()
    }

    val SoccerBall: ImageVector by lazy {
        ImageVector.Builder(
            name = "SoccerBall",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer circle
                moveTo(12f, 3f)
                curveTo(16.97f, 3f, 21f, 7.03f, 21f, 12f)
                curveTo(21f, 16.97f, 16.97f, 21f, 12f, 21f)
                curveTo(7.03f, 21f, 3f, 16.97f, 3f, 12f)
                curveTo(3f, 7.03f, 7.03f, 3f, 12f, 3f)
                close()
                // Center pentagon
                moveTo(12f, 8.2f)
                lineTo(15.6f, 10.8f)
                lineTo(14.2f, 15f)
                horizontalLineTo(9.8f)
                lineTo(8.4f, 10.8f)
                close()
                // Spokes
                moveTo(12f, 8.2f)
                verticalLineTo(3.5f)
                moveTo(15.6f, 10.8f)
                lineTo(20.2f, 9.2f)
                moveTo(14.2f, 15f)
                lineTo(17.5f, 18.8f)
                moveTo(9.8f, 15f)
                lineTo(6.5f, 18.8f)
                moveTo(8.4f, 10.8f)
                lineTo(3.8f, 9.2f)
            }
        }.build()
    }

    val UploadDoc: ImageVector by lazy {
        ImageVector.Builder(
            name = "UploadDoc",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15.5f)
                verticalLineTo(5.5f)
                moveTo(8.5f, 9f)
                lineTo(12f, 5.5f)
                lineTo(15.5f, 9f)
                moveTo(4f, 14.5f)
                verticalLineTo(18f)
                curveTo(4f, 19.38f, 5.12f, 20.5f, 6.5f, 20.5f)
                horizontalLineTo(17.5f)
                curveTo(18.88f, 20.5f, 20f, 19.38f, 20f, 18f)
                verticalLineTo(14.5f)
            }
        }.build()
    }

    val ArrowCounterClockwise: ImageVector by lazy {
        ImageVector.Builder(
            name = "ArrowCounterClockwise",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 10f)
                verticalLineTo(5f)
                moveTo(4.5f, 10f)
                horizontalLineTo(9.5f)
                moveTo(4.8f, 9.7f)
                curveTo(6.1f, 6.3f, 9.4f, 4f, 13.1f, 4.2f)
                curveTo(17.4f, 4.4f, 20.7f, 8.1f, 20.5f, 12.4f)
                curveTo(20.3f, 16.7f, 16.6f, 20f, 12.3f, 19.8f)
                curveTo(9.2f, 19.7f, 6.6f, 17.8f, 5.4f, 15.1f)
            }
        }.build()
    }

    val ShieldCheck: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShieldCheck",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19f, 5.8f)
                verticalLineTo(11.5f)
                curveTo(19f, 16f, 16f, 19.5f, 12f, 21f)
                curveTo(8f, 19.5f, 5f, 16f, 5f, 11.5f)
                verticalLineTo(5.8f)
                close()
                moveTo(9f, 12.2f)
                lineTo(11.1f, 14.3f)
                lineTo(15.2f, 9.8f)
            }
        }.build()
    }

    val Clipboard: ImageVector by lazy {
        ImageVector.Builder(
            name = "Clipboard",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 4.5f)
                horizontalLineTo(7f)
                curveTo(5.9f, 4.5f, 5f, 5.4f, 5f, 6.5f)
                verticalLineTo(19f)
                curveTo(5f, 20.1f, 5.9f, 21f, 7f, 21f)
                horizontalLineTo(17f)
                curveTo(18.1f, 21f, 19f, 20.1f, 19f, 19f)
                verticalLineTo(6.5f)
                curveTo(19f, 5.4f, 18.1f, 4.5f, 17f, 4.5f)
                horizontalLineTo(15f)
                moveTo(9.5f, 3f)
                horizontalLineTo(14.5f)
                curveTo(15.05f, 3f, 15.5f, 3.45f, 15.5f, 4f)
                verticalLineTo(5.5f)
                curveTo(15.5f, 6.05f, 15.05f, 6.5f, 14.5f, 6.5f)
                horizontalLineTo(9.5f)
                curveTo(8.95f, 6.5f, 8.5f, 6.05f, 8.5f, 5.5f)
                verticalLineTo(4f)
                curveTo(8.5f, 3.45f, 8.95f, 3f, 9.5f, 3f)
                close()
                moveTo(8.5f, 11f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 15f)
                horizontalLineTo(13.5f)
            }
        }.build()
    }

    val MinusCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "MinusCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                close()
                moveTo(8f, 12f)
                horizontalLineTo(16f)
            }
        }.build()
    }

    val Clock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Clock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                close()
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(15.5f, 14f)
            }
        }.build()
    }

    val ExclamationTriangle: ImageVector by lazy {
        ImageVector.Builder(
            name = "ExclamationTriangle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.3f, 3.86f)
                lineTo(2.1f, 18.2f)
                curveTo(1.56f, 19.14f, 2.24f, 20.3f, 3.32f, 20.3f)
                horizontalLineTo(20.68f)
                curveTo(21.76f, 20.3f, 22.44f, 19.14f, 21.9f, 18.2f)
                lineTo(13.7f, 3.86f)
                curveTo(13.16f, 2.92f, 10.84f, 2.92f, 10.3f, 3.86f)
                close()
                moveTo(12f, 9.5f)
                verticalLineTo(13.8f)
                moveTo(12f, 17f)
                verticalLineTo(17.1f)
            }
        }.build()
    }

    val SlashCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "SlashCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                close()
                moveTo(5.8f, 5.8f)
                lineTo(18.2f, 18.2f)
            }
        }.build()
    }

    val ChevronUp: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronUp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 15f)
                lineTo(12f, 9f)
                lineTo(18f, 15f)
            }
        }.build()
    }

    val Sun: ImageVector by lazy {
        ImageVector.Builder(
            name = "Sun",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 7.5f)
                curveTo(14.49f, 7.5f, 16.5f, 9.51f, 16.5f, 12f)
                curveTo(16.5f, 14.49f, 14.49f, 16.5f, 12f, 16.5f)
                curveTo(9.51f, 16.5f, 7.5f, 14.49f, 7.5f, 12f)
                curveTo(7.5f, 9.51f, 9.51f, 7.5f, 12f, 7.5f)
                close()
                moveTo(12f, 2.5f)
                verticalLineTo(4.5f)
                moveTo(12f, 19.5f)
                verticalLineTo(21.5f)
                moveTo(2.5f, 12f)
                horizontalLineTo(4.5f)
                moveTo(19.5f, 12f)
                horizontalLineTo(21.5f)
                moveTo(5.28f, 5.28f)
                lineTo(6.7f, 6.7f)
                moveTo(17.3f, 17.3f)
                lineTo(18.72f, 18.72f)
                moveTo(18.72f, 5.28f)
                lineTo(17.3f, 6.7f)
                moveTo(6.7f, 17.3f)
                lineTo(5.28f, 18.72f)
            }
        }.build()
    }

    val Moon: ImageVector by lazy {
        ImageVector.Builder(
            name = "Moon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.2f, 14.6f)
                curveTo(19.0f, 15.1f, 17.68f, 15.35f, 16.3f, 15.35f)
                curveTo(11.36f, 15.35f, 7.35f, 11.34f, 7.35f, 6.4f)
                curveTo(7.35f, 5.12f, 7.62f, 3.9f, 8.1f, 2.8f)
                curveTo(4.78f, 4.18f, 2.65f, 7.56f, 2.8f, 11.42f)
                curveTo(3.0f, 16.5f, 7.1f, 20.6f, 12.18f, 20.8f)
                curveTo(15.96f, 20.95f, 19.24f, 18.78f, 20.2f, 14.6f)
                close()
            }
        }.build()
    }
}
