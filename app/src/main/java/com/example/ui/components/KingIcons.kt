package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

object KingIcons {
    val AdminPanelSettings: ImageVector by lazy {
        ImageVector.Builder(
            name = "AdminPanelSettings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(17.0f, 11.0f)
                    curveToRelative(0.34f, 0f, 0.67f, 0.04f, 1f, 0.09f)
                    verticalLineTo(6.27f)
                    lineTo(10.5f, 3.0f)
                    lineTo(3.0f, 6.27f)
                    verticalLineToRelative(4.91f)
                    curveToRelative(0f, 4.54f, 3.2f, 8.79f, 7.5f, 9.82f)
                    curveToRelative(0.55f, -0.13f, 1.08f, -0.32f, 1.6f, -0.55f)
                    curveTo(11.41f, 19.47f, 11.0f, 18.28f, 11.0f, 17.0f)
                    curveTo(11.0f, 13.69f, 13.69f, 11.0f, 17.0f, 11.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(17.0f, 13.0f)
                    curveToRelative(-2.21f, 0f, -4.0f, 1.79f, -4.0f, 4.0f)
                    curveToRelative(0f, 2.21f, 1.79f, 4.0f, 4.0f, 4.0f)
                    reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
                    curveTo(21.0f, 14.79f, 19.21f, 13.0f, 17.0f, 13.0f)
                    close()
                    moveTo(17.0f, 14.38f)
                    curveToRelative(0.62f, 0f, 1.12f, 0.51f, 1.12f, 1.12f)
                    reflectiveCurveToRelative(-0.51f, 1.12f, -1.12f, 1.12f)
                    reflectiveCurveToRelative(-1.12f, -0.51f, -1.12f, -1.12f)
                    reflectiveCurveTo(16.38f, 14.38f, 17.0f, 14.38f)
                    close()
                    moveTo(17.0f, 19.75f)
                    curveToRelative(-0.93f, 0f, -1.74f, -0.46f, -2.24f, -1.17f)
                    curveToRelative(0.05f, -0.72f, 1.51f, -1.08f, 2.24f, -1.08f)
                    reflectiveCurveToRelative(2.19f, 0.36f, 2.24f, 1.08f)
                    curveTo(18.74f, 19.29f, 17.93f, 19.75f, 17.0f, 19.75f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val AutoAwesome: ImageVector by lazy {
        ImageVector.Builder(
            name = "AutoAwesome",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.0f, 9.0f)
                    lineToRelative(1.25f, -2.75f)
                    lineTo(23.0f, 5.0f)
                    lineToRelative(-2.75f, -1.25f)
                    lineTo(19.0f, 1f)
                    lineToRelative(-1.25f, 2.75f)
                    lineTo(15.0f, 5.0f)
                    lineToRelative(2.75f, 1.25f)
                    lineTo(19.0f, 9.0f)
                    close()
                    moveTo(11.5f, 9.5f)
                    lineTo(9.0f, 4.0f)
                    lineTo(6.5f, 9.5f)
                    lineTo(1f, 12.0f)
                    lineToRelative(5.5f, 2.5f)
                    lineTo(9.0f, 20.0f)
                    lineToRelative(2.5f, -5.5f)
                    lineTo(17.0f, 12.0f)
                    lineToRelative(-5.5f, -2.5f)
                    close()
                    moveTo(19.0f, 15.0f)
                    lineToRelative(-1.25f, 2.75f)
                    lineTo(15.0f, 19.0f)
                    lineToRelative(2.75f, 1.25f)
                    lineTo(19.0f, 23.0f)
                    lineToRelative(1.25f, -2.75f)
                    lineTo(23.0f, 19.0f)
                    lineToRelative(-2.75f, -1.25f)
                    lineTo(19.0f, 15.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val Movie: ImageVector by lazy {
        ImageVector.Builder(
            name = "Movie",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(18.0f, 4.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineToRelative(-2.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineTo(8.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineTo(7.0f)
                    lineTo(5.0f, 4.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                    lineTo(2f, 18.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineTo(4.0f)
                    horizontalLineToRelative(-4.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val VideoLibrary: ImageVector by lazy {
        ImageVector.Builder(
            name = "VideoLibrary",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(4.0f, 6.0f)
                    lineTo(2f, 6.0f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(14.0f)
                    verticalLineToRelative(-2.0f)
                    lineTo(4.0f, 20.0f)
                    lineTo(4.0f, 6.0f)
                    close()
                    moveTo(20.0f, 2f)
                    lineTo(8.0f, 2f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(12.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    lineTo(22.0f, 4.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(12.0f, 14.5f)
                    verticalLineToRelative(-9.0f)
                    lineToRelative(6.0f, 4.5f)
                    lineToRelative(-6.0f, 4.5f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val WorkspacePremium: ImageVector by lazy {
        ImageVector.Builder(
            name = "WorkspacePremium",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(9.68f, 13.69f)
                    lineTo(12.0f, 11.93f)
                    lineToRelative(2.31f, 1.76f)
                    lineToRelative(-0.88f, -2.85f)
                    lineTo(15.75f, 9.0f)
                    horizontalLineToRelative(-2.84f)
                    lineTo(12.0f, 6.19f)
                    lineTo(11.09f, 9.0f)
                    horizontalLineTo(8.25f)
                    lineToRelative(2.31f, 1.84f)
                    lineTo(9.68f, 13.69f)
                    close()
                    moveTo(20.0f, 10.0f)
                    curveToRelative(0f, -4.42f, -3.58f, -8.0f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(-8.0f, 3.58f, -8.0f, 8.0f)
                    curveToRelative(0f, 2.03f, 0.76f, 3.87f, 2f, 5.28f)
                    verticalLineTo(23.0f)
                    lineToRelative(6.0f, -2.0f)
                    lineToRelative(6.0f, 2f)
                    verticalLineToRelative(-7.72f)
                    curveTo(19.24f, 13.87f, 20.0f, 12.03f, 20.0f, 10.0f)
                    close()
                    moveTo(12.0f, 4.0f)
                    curveToRelative(3.31f, 0f, 6.0f, 2.69f, 6.0f, 6.0f)
                    reflectiveCurveToRelative(-2.69f, 6.0f, -6.0f, 6.0f)
                    reflectiveCurveToRelative(-6.0f, -2.69f, -6.0f, -6.0f)
                    reflectiveCurveTo(8.69f, 4.0f, 12.0f, 4.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val PhoneAndroid: ImageVector by lazy {
        ImageVector.Builder(
            name = "PhoneAndroid",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(16.0f, 1f)
                    lineTo(8.0f, 1f)
                    curveTo(6.34f, 1f, 5.0f, 2.34f, 5.0f, 4.0f)
                    verticalLineToRelative(16.0f)
                    curveToRelative(0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(1.66f, 0f, 3.0f, -1.34f, 3.0f, -3.0f)
                    lineTo(19.0f, 4.0f)
                    curveToRelative(0f, -1.66f, -1.34f, -3.0f, -3.0f, -3.0f)
                    close()
                    moveTo(14.0f, 21.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(-1.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(1f)
                    close()
                    moveTo(17.25f, 18.0f)
                    lineTo(6.75f, 18.0f)
                    lineTo(6.75f, 4.0f)
                    horizontalLineToRelative(10.5f)
                    verticalLineToRelative(14.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val Key: ImageVector by lazy {
        ImageVector.Builder(
            name = "Key",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(21.0f, 10.0f)
                    horizontalLineToRelative(-8.35f)
                    curveTo(11.83f, 7.67f, 9.61f, 6.0f, 7.0f, 6.0f)
                    curveToRelative(-3.31f, 0f, -6.0f, 2.69f, -6.0f, 6.0f)
                    reflectiveCurveToRelative(2.69f, 6.0f, 6.0f, 6.0f)
                    curveToRelative(2.61f, 0f, 4.83f, -1.67f, 5.65f, -4.0f)
                    horizontalLineTo(13.0f)
                    lineToRelative(2f, 2f)
                    lineToRelative(2f, -2.0f)
                    lineToRelative(2f, 2f)
                    lineToRelative(4.0f, -4.04f)
                    lineTo(21.0f, 10.0f)
                    close()
                    moveTo(7.0f, 15.0f)
                    curveToRelative(-1.65f, 0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    curveToRelative(0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
                    reflectiveCurveToRelative(3.0f, 1.35f, 3.0f, 3.0f)
                    curveTo(10.0f, 13.65f, 8.65f, 15.0f, 7.0f, 15.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val ContentCopy: ImageVector by lazy {
        ImageVector.Builder(
            name = "ContentCopy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(16.0f, 1f)
                    lineTo(4.0f, 1f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(14.0f)
                    horizontalLineToRelative(2f)
                    lineTo(4.0f, 3.0f)
                    horizontalLineToRelative(12.0f)
                    lineTo(16.0f, 1f)
                    close()
                    moveTo(19.0f, 5.0f)
                    lineTo(8.0f, 5.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(11.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    lineTo(21.0f, 7.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(19.0f, 21.0f)
                    lineTo(8.0f, 21.0f)
                    lineTo(8.0f, 7.0f)
                    horizontalLineToRelative(11.0f)
                    verticalLineToRelative(14.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val AddPhotoAlternate: ImageVector by lazy {
        ImageVector.Builder(
            name = "AddPhotoAlternate",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.0f, 7.0f)
                    verticalLineToRelative(2.99f)
                    reflectiveCurveToRelative(-1.99f, 0.01f, -2.0f, 0f)
                    lineTo(17.0f, 7.0f)
                    horizontalLineToRelative(-3.0f)
                    reflectiveCurveToRelative(0.01f, -1.99f, 0f, -2.0f)
                    horizontalLineToRelative(3.0f)
                    lineTo(17.0f, 2f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(3.0f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-3.0f)
                    close()
                    moveTo(16.0f, 11.0f)
                    lineTo(16.0f, 8.0f)
                    horizontalLineToRelative(-3.0f)
                    lineTo(13.0f, 5.0f)
                    lineTo(5.0f, 5.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(12.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineToRelative(-8.0f)
                    horizontalLineToRelative(-3.0f)
                    close()
                    moveTo(5.0f, 19.0f)
                    lineToRelative(3.0f, -4.0f)
                    lineToRelative(2f, 3.0f)
                    lineToRelative(3.0f, -4.0f)
                    lineToRelative(4.0f, 5.0f)
                    lineTo(5.0f, 19.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(10.0f, 6.0f)
                    lineTo(8.59f, 7.41f)
                    lineTo(13.17f, 12.0f)
                    lineToRelative(-4.58f, 4.59f)
                    lineTo(10.0f, 18.0f)
                    lineToRelative(6.0f, -6.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "MusicNote",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 3.0f)
                    verticalLineToRelative(10.55f)
                    curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2.0f, -0.55f)
                    curveToRelative(-2.21f, 0f, -4.0f, 1.79f, -4.0f, 4.0f)
                    reflectiveCurveToRelative(1.79f, 4.0f, 4.0f, 4.0f)
                    reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
                    verticalLineTo(7.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineTo(3.0f)
                    horizontalLineToRelative(-6.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val MusicOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "MusicOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(4.27f, 3.0f)
                    lineTo(3.0f, 4.27f)
                    lineToRelative(9.0f, 9.0f)
                    verticalLineToRelative(0.28f)
                    curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2.0f, -0.55f)
                    curveToRelative(-2.21f, 0f, -4.0f, 1.79f, -4.0f, 4.0f)
                    reflectiveCurveToRelative(1.79f, 4.0f, 4.0f, 4.0f)
                    reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
                    verticalLineToRelative(-1.73f)
                    lineTo(19.73f, 21.0f)
                    lineTo(21.0f, 19.73f)
                    lineTo(4.27f, 3.0f)
                    close()
                    moveTo(14.0f, 7.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineTo(3.0f)
                    horizontalLineToRelative(-6.0f)
                    verticalLineToRelative(5.18f)
                    lineToRelative(2f, 2f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val GraphicEq: ImageVector by lazy {
        ImageVector.Builder(
            name = "GraphicEq",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(7.0f, 18.0f)
                    horizontalLineToRelative(2f)
                    lineTo(9.0f, 6.0f)
                    lineTo(7.0f, 6.0f)
                    verticalLineToRelative(12.0f)
                    close()
                    moveTo(11.0f, 22.0f)
                    horizontalLineToRelative(2f)
                    lineTo(13.0f, 2f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(20.0f)
                    close()
                    moveTo(3.0f, 14.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(-4.0f)
                    lineTo(3.0f, 10.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(15.0f, 18.0f)
                    horizontalLineToRelative(2f)
                    lineTo(17.0f, 6.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(12.0f)
                    close()
                    moveTo(19.0f, 10.0f)
                    verticalLineToRelative(4.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(-4.0f)
                    horizontalLineToRelative(-2.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val Shield: ImageVector by lazy {
        ImageVector.Builder(
            name = "Shield",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 1f)
                    lineTo(3.0f, 5.0f)
                    verticalLineToRelative(6.0f)
                    curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                    curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                    verticalLineTo(5.0f)
                    lineToRelative(-9.0f, -4.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val Timer: ImageVector by lazy {
        ImageVector.Builder(
            name = "Timer",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(9.0f, 1f)
                    horizontalLineToRelative(6.0f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-6.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.03f, 7.39f)
                    lineToRelative(1.42f, -1.42f)
                    curveToRelative(-0.43f, -0.51f, -0.9f, -0.99f, -1.41f, -1.41f)
                    lineToRelative(-1.42f, 1.42f)
                    curveTo(16.07f, 4.74f, 14.12f, 4.0f, 12.0f, 4.0f)
                    curveToRelative(-4.97f, 0f, -9.0f, 4.03f, -9.0f, 9.0f)
                    curveToRelative(0f, 4.97f, 4.02f, 9.0f, 9.0f, 9.0f)
                    reflectiveCurveToRelative(9.0f, -4.03f, 9.0f, -9.0f)
                    curveTo(21.0f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
                    close()
                    moveTo(13.0f, 14.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineTo(8.0f)
                    horizontalLineToRelative(2f)
                    verticalLineTo(14.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val MovieCreation: ImageVector by lazy {
        ImageVector.Builder(
            name = "MovieCreation",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(18.0f, 4.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineToRelative(-2.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineTo(8.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineTo(7.0f)
                    lineTo(5.0f, 4.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                    lineTo(2f, 18.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineTo(4.0f)
                    horizontalLineToRelative(-4.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val SlowMotionVideo: ImageVector by lazy {
        ImageVector.Builder(
            name = "SlowMotionVideo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(13.05f, 9.79f)
                    lineTo(10.0f, 7.5f)
                    verticalLineToRelative(9.0f)
                    lineToRelative(3.05f, -2.29f)
                    lineTo(16.0f, 12.0f)
                    close()
                    moveTo(13.05f, 9.79f)
                    lineTo(10.0f, 7.5f)
                    verticalLineToRelative(9.0f)
                    lineToRelative(3.05f, -2.29f)
                    lineTo(16.0f, 12.0f)
                    close()
                    moveTo(13.05f, 9.79f)
                    lineTo(10.0f, 7.5f)
                    verticalLineToRelative(9.0f)
                    lineToRelative(3.05f, -2.29f)
                    lineTo(16.0f, 12.0f)
                    close()
                    moveTo(11.0f, 4.07f)
                    lineTo(11.0f, 2.05f)
                    curveToRelative(-2.01f, 0.2f, -3.84f, 1f, -5.32f, 2.21f)
                    lineTo(7.1f, 5.69f)
                    curveToRelative(1.11f, -0.86f, 2.44f, -1.44f, 3.9f, -1.62f)
                    close()
                    moveTo(5.69f, 7.1f)
                    lineTo(4.26f, 5.68f)
                    curveTo(3.05f, 7.16f, 2.25f, 8.99f, 2.05f, 11.0f)
                    horizontalLineToRelative(2.02f)
                    curveToRelative(0.18f, -1.46f, 0.76f, -2.79f, 1.62f, -3.9f)
                    close()
                    moveTo(4.07f, 13.0f)
                    lineTo(2.05f, 13.0f)
                    curveToRelative(0.2f, 2.01f, 1f, 3.84f, 2.21f, 5.32f)
                    lineToRelative(1.43f, -1.43f)
                    curveToRelative(-0.86f, -1.1f, -1.44f, -2.43f, -1.62f, -3.89f)
                    close()
                    moveTo(5.68f, 19.74f)
                    curveTo(7.16f, 20.95f, 9.0f, 21.75f, 11.0f, 21.95f)
                    verticalLineToRelative(-2.02f)
                    curveToRelative(-1.46f, -0.18f, -2.79f, -0.76f, -3.9f, -1.62f)
                    lineToRelative(-1.42f, 1.43f)
                    close()
                    moveTo(22.0f, 12.0f)
                    curveToRelative(0f, 5.16f, -3.92f, 9.42f, -8.95f, 9.95f)
                    verticalLineToRelative(-2.02f)
                    curveTo(16.97f, 19.41f, 20.0f, 16.05f, 20.0f, 12.0f)
                    reflectiveCurveToRelative(-3.03f, -7.41f, -6.95f, -7.93f)
                    lineTo(13.05f, 2.05f)
                    curveTo(18.08f, 2.58f, 22.0f, 6.84f, 22.0f, 12.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val Bolt: ImageVector by lazy {
        ImageVector.Builder(
            name = "Bolt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.0f, 21.0f)
                    horizontalLineToRelative(-1.0f)
                    lineToRelative(1f, -7.0f)
                    horizontalLineTo(7.5f)
                    curveToRelative(-0.58f, 0f, -0.57f, -0.32f, -0.38f, -0.66f)
                    curveToRelative(0.19f, -0.34f, 0.05f, -0.08f, 0.07f, -0.12f)
                    curveTo(8.48f, 10.94f, 10.42f, 7.54f, 13.0f, 3.0f)
                    horizontalLineToRelative(1f)
                    lineToRelative(-1.0f, 7.0f)
                    horizontalLineToRelative(3.5f)
                    curveToRelative(0.49f, 0f, 0.56f, 0.33f, 0.47f, 0.51f)
                    lineToRelative(-0.07f, 0.15f)
                    curveTo(12.96f, 17.55f, 11.0f, 21.0f, 11.0f, 21.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val OutlinedAutoAwesome: ImageVector by lazy {
        ImageVector.Builder(
            name = "OutlinedAutoAwesome",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.0f, 9.0f)
                    lineToRelative(1.25f, -2.75f)
                    lineToRelative(2.75f, -1.25f)
                    lineToRelative(-2.75f, -1.25f)
                    lineToRelative(-1.25f, -2.75f)
                    lineToRelative(-1.25f, 2.75f)
                    lineToRelative(-2.75f, 1.25f)
                    lineToRelative(2.75f, 1.25f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.0f, 15.0f)
                    lineToRelative(-1.25f, 2.75f)
                    lineToRelative(-2.75f, 1.25f)
                    lineToRelative(2.75f, 1.25f)
                    lineToRelative(1.25f, 2.75f)
                    lineToRelative(1.25f, -2.75f)
                    lineToRelative(2.75f, -1.25f)
                    lineToRelative(-2.75f, -1.25f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.5f, 9.5f)
                    lineTo(9.0f, 4.0f)
                    lineTo(6.5f, 9.5f)
                    lineTo(1f, 12.0f)
                    lineToRelative(5.5f, 2.5f)
                    lineTo(9.0f, 20.0f)
                    lineToRelative(2.5f, -5.5f)
                    lineTo(17.0f, 12.0f)
                    lineTo(11.5f, 9.5f)
                    close()
                    moveTo(9.99f, 12.99f)
                    lineTo(9.0f, 15.17f)
                    lineToRelative(-0.99f, -2.18f)
                    lineTo(5.83f, 12.0f)
                    lineToRelative(2.18f, -0.99f)
                    lineTo(9.0f, 8.83f)
                    lineToRelative(0.99f, 2.18f)
                    lineTo(12.17f, 12.0f)
                    lineTo(9.99f, 12.99f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val OutlinedMovie: ImageVector by lazy {
        ImageVector.Builder(
            name = "OutlinedMovie",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(4.0f, 6.47f)
                    lineTo(5.76f, 10.0f)
                    horizontalLineTo(20.0f)
                    verticalLineToRelative(8.0f)
                    horizontalLineTo(4.0f)
                    verticalLineTo(6.47f)
                    moveTo(22.0f, 4.0f)
                    horizontalLineToRelative(-4.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineToRelative(-2.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineToRelative(-3.0f)
                    lineToRelative(-2.0f, -4.0f)
                    horizontalLineTo(8.0f)
                    lineToRelative(2f, 4.0f)
                    horizontalLineTo(7.0f)
                    lineTo(5.0f, 4.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                    lineTo(2f, 18.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineTo(4.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val OutlinedVideoLibrary: ImageVector by lazy {
        ImageVector.Builder(
            name = "OutlinedVideoLibrary",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(4.0f, 6.0f)
                    lineTo(2f, 6.0f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(14.0f)
                    verticalLineToRelative(-2.0f)
                    lineTo(4.0f, 20.0f)
                    lineTo(4.0f, 6.0f)
                    close()
                    moveTo(20.0f, 2f)
                    lineTo(8.0f, 2f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(12.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    lineTo(22.0f, 4.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(20.0f, 16.0f)
                    lineTo(8.0f, 16.0f)
                    lineTo(8.0f, 4.0f)
                    horizontalLineToRelative(12.0f)
                    verticalLineToRelative(12.0f)
                    close()
                    moveTo(12.0f, 5.5f)
                    verticalLineToRelative(9.0f)
                    lineToRelative(6.0f, -4.5f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val OutlinedWorkspacePremium: ImageVector by lazy {
        ImageVector.Builder(
            name = "OutlinedWorkspacePremium",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(9.68f, 13.69f)
                    lineTo(12.0f, 11.93f)
                    lineToRelative(2.31f, 1.76f)
                    lineToRelative(-0.88f, -2.85f)
                    lineTo(15.75f, 9.0f)
                    horizontalLineToRelative(-2.84f)
                    lineTo(12.0f, 6.19f)
                    lineTo(11.09f, 9.0f)
                    horizontalLineTo(8.25f)
                    lineToRelative(2.31f, 1.84f)
                    lineTo(9.68f, 13.69f)
                    close()
                    moveTo(20.0f, 10.0f)
                    curveToRelative(0f, -4.42f, -3.58f, -8.0f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(-8.0f, 3.58f, -8.0f, 8.0f)
                    curveToRelative(0f, 2.03f, 0.76f, 3.87f, 2f, 5.28f)
                    verticalLineTo(23.0f)
                    lineToRelative(6.0f, -2.0f)
                    lineToRelative(6.0f, 2f)
                    verticalLineToRelative(-7.72f)
                    curveTo(19.24f, 13.87f, 20.0f, 12.03f, 20.0f, 10.0f)
                    close()
                    moveTo(12.0f, 4.0f)
                    curveToRelative(3.31f, 0f, 6.0f, 2.69f, 6.0f, 6.0f)
                    reflectiveCurveToRelative(-2.69f, 6.0f, -6.0f, 6.0f)
                    reflectiveCurveToRelative(-6.0f, -2.69f, -6.0f, -6.0f)
                    reflectiveCurveTo(8.69f, 4.0f, 12.0f, 4.0f)
                    close()
                    moveTo(12.0f, 19.0f)
                    lineToRelative(-4.0f, 1.02f)
                    verticalLineToRelative(-3.1f)
                    curveTo(9.18f, 17.6f, 10.54f, 18.0f, 12.0f, 18.0f)
                    reflectiveCurveToRelative(2.82f, -0.4f, 4.0f, -1.08f)
                    verticalLineToRelative(3.1f)
                    lineTo(12.0f, 19.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val AutoMirroredReceiptLong: ImageVector by lazy {
        ImageVector.Builder(
            name = "AutoMirroredReceiptLong",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.5f, 3.5f)
                    lineTo(18.0f, 2f)
                    lineToRelative(-1.5f, 1.5f)
                    lineTo(15.0f, 2f)
                    lineToRelative(-1.5f, 1.5f)
                    lineTo(12.0f, 2f)
                    lineToRelative(-1.5f, 1.5f)
                    lineTo(9.0f, 2f)
                    lineTo(7.5f, 3.5f)
                    lineTo(6.0f, 2f)
                    verticalLineToRelative(14.0f)
                    horizontalLineTo(3.0f)
                    verticalLineToRelative(3.0f)
                    curveToRelative(0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.66f, 0f, 3.0f, -1.34f, 3.0f, -3.0f)
                    verticalLineTo(2f)
                    lineTo(19.5f, 3.5f)
                    close()
                    moveTo(19.0f, 19.0f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-3.0f)
                    horizontalLineTo(8.0f)
                    verticalLineTo(5.0f)
                    horizontalLineToRelative(11.0f)
                    verticalLineTo(19.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(9.0f, 7.0f)
                    horizontalLineToRelative(6.0f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-6.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(16.0f, 7.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-2.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(9.0f, 10.0f)
                    horizontalLineToRelative(6.0f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-6.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(16.0f, 10.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-2.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

    val AutoMirroredLogout: ImageVector by lazy {
        ImageVector.Builder(
            name = "AutoMirroredLogout",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(17.0f, 7.0f)
                    lineToRelative(-1.41f, 1.41f)
                    lineTo(18.17f, 11.0f)
                    horizontalLineTo(8.0f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(10.17f)
                    lineToRelative(-2.58f, 2.58f)
                    lineTo(17.0f, 17.0f)
                    lineToRelative(5.0f, -5.0f)
                    close()
                    moveTo(4.0f, 5.0f)
                    horizontalLineToRelative(8.0f)
                    verticalLineTo(3.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(8.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineTo(4.0f)
                    verticalLineTo(5.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }.build()
    }

}
