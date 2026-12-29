package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.Piece
import com.example.game.PieceColor
import com.example.game.PieceType
import com.example.ui.theme.BoardPalette

@Composable
fun ChessPieceIcon(
    piece: Piece,
    modifier: Modifier = Modifier.size(40.dp),
    isGhost: Boolean = false,
) {
    val alpha = if (isGhost) 0.42f else 1f
    Canvas(modifier = modifier) {
        drawChessPiece(
            piece = piece,
            alpha = alpha,
            ghostTint = isGhost,
        )
    }
}

fun DrawScope.drawChessPiece(
    piece: Piece,
    alpha: Float = 1f,
    ghostTint: Boolean = false,
) {
    val w = size.width
    val h = size.height
    val isWhite = piece.color == PieceColor.WHITE

    val topColor = when {
        ghostTint -> BoardPalette.BlackAccent.copy(alpha = 0.55f)
        isWhite -> BoardPalette.WhiteBodyTop
        else -> BoardPalette.BlackBodyTop
    }
    val bottomColor = when {
        ghostTint -> BoardPalette.FogWisp.copy(alpha = 0.4f)
        isWhite -> BoardPalette.WhiteBodyBottom
        else -> BoardPalette.BlackBodyBottom
    }
    val strokeColor = when {
        ghostTint -> BoardPalette.BlackAccent.copy(alpha = 0.8f)
        isWhite -> BoardPalette.WhiteStroke
        else -> BoardPalette.BlackStroke
    }
    val accentColor = when {
        ghostTint -> BoardPalette.BlackAccent.copy(alpha = 0.7f)
        isWhite -> BoardPalette.WhiteAccent
        else -> BoardPalette.BlackAccent
    }

    val fillBrush = Brush.verticalGradient(
        colors = listOf(topColor, bottomColor),
        startY = h * 0.08f,
        endY = h * 0.92f,
    )
    val stroke = Stroke(
        width = (w * 0.042f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )

    // Subtle ground contact shadow
    if (!ghostTint) {
        drawOval(
            color = Color.Black.copy(alpha = 0.34f * alpha),
            topLeft = Offset(w * 0.16f, h * 0.84f),
            size = Size(w * 0.68f, h * 0.12f),
        )
    }

    when (piece.type) {
        PieceType.PAWN -> drawPawn(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
        PieceType.ROOK -> drawRook(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
        PieceType.KNIGHT -> drawKnight(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
        PieceType.BISHOP -> drawBishop(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
        PieceType.QUEEN -> drawQueen(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
        PieceType.KING -> drawKing(w, h, fillBrush, strokeColor, stroke, accentColor, alpha)
    }
}

private fun DrawScope.drawBasePlate(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    alpha: Float,
    left: Float = 0.22f,
    right: Float = 0.78f,
    top: Float = 0.76f,
    bottom: Float = 0.89f,
) {
    val rectW = w * (right - left)
    val rectH = h * (bottom - top)
    drawRoundRect(
        brush = fill,
        topLeft = Offset(w * left, h * top),
        size = Size(rectW, rectH),
        cornerRadius = CornerRadius(rectH * 0.45f, rectH * 0.45f),
        alpha = alpha,
    )
    drawRoundRect(
        color = strokeColor,
        topLeft = Offset(w * left, h * top),
        size = Size(rectW, rectH),
        cornerRadius = CornerRadius(rectH * 0.45f, rectH * 0.45f),
        style = stroke,
        alpha = alpha,
    )
}

private fun DrawScope.drawPawn(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    val body = Path().apply {
        moveTo(w * 0.28f, h * 0.77f)
        cubicTo(w * 0.30f, h * 0.62f, w * 0.38f, h * 0.56f, w * 0.41f, h * 0.46f)
        lineTo(w * 0.59f, h * 0.46f)
        cubicTo(w * 0.62f, h * 0.56f, w * 0.70f, h * 0.62f, w * 0.72f, h * 0.77f)
        close()
    }
    drawPath(body, fill, alpha = alpha)
    drawPath(body, strokeColor, style = stroke, alpha = alpha)

    // Collar ring
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.36f, h * 0.43f),
        size = Size(w * 0.28f, h * 0.055f),
        cornerRadius = CornerRadius(h * 0.025f, h * 0.025f),
        alpha = alpha,
    )
    drawRoundRect(
        color = strokeColor,
        topLeft = Offset(w * 0.36f, h * 0.43f),
        size = Size(w * 0.28f, h * 0.055f),
        cornerRadius = CornerRadius(h * 0.025f, h * 0.025f),
        style = Stroke(stroke.width * 0.75f),
        alpha = alpha,
    )

    // Head sphere
    drawCircle(
        brush = fill,
        radius = w * 0.145f,
        center = Offset(w * 0.50f, h * 0.31f),
        alpha = alpha,
    )
    drawCircle(
        color = strokeColor,
        radius = w * 0.145f,
        center = Offset(w * 0.50f, h * 0.31f),
        style = stroke,
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.24f, right = 0.76f)
}

private fun DrawScope.drawRook(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    val body = Path().apply {
        // Battlements
        moveTo(w * 0.25f, h * 0.18f)
        lineTo(w * 0.36f, h * 0.18f)
        lineTo(w * 0.36f, h * 0.27f)
        lineTo(w * 0.44f, h * 0.27f)
        lineTo(w * 0.44f, h * 0.18f)
        lineTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.56f, h * 0.27f)
        lineTo(w * 0.64f, h * 0.27f)
        lineTo(w * 0.64f, h * 0.18f)
        lineTo(w * 0.75f, h * 0.18f)
        lineTo(w * 0.75f, h * 0.35f)
        lineTo(w * 0.65f, h * 0.43f)
        lineTo(w * 0.69f, h * 0.77f)
        lineTo(w * 0.31f, h * 0.77f)
        lineTo(w * 0.35f, h * 0.43f)
        lineTo(w * 0.25f, h * 0.35f)
        close()
    }
    drawPath(body, fill, alpha = alpha)
    drawPath(body, strokeColor, style = stroke, alpha = alpha)

    // Accent trim band
    drawLine(
        color = accent,
        start = Offset(w * 0.34f, h * 0.42f),
        end = Offset(w * 0.66f, h * 0.42f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.21f, right = 0.79f)
}

private fun DrawScope.drawKnight(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    val body = Path().apply {
        moveTo(w * 0.25f, h * 0.77f)
        cubicTo(w * 0.24f, h * 0.60f, w * 0.32f, h * 0.46f, w * 0.42f, h * 0.39f)
        // Snout / jaw
        lineTo(w * 0.26f, h * 0.45f)
        cubicTo(w * 0.19f, h * 0.47f, w * 0.17f, h * 0.39f, w * 0.23f, h * 0.34f)
        // Forehead & ear
        lineTo(w * 0.38f, h * 0.22f)
        lineTo(w * 0.44f, h * 0.13f)
        lineTo(w * 0.50f, h * 0.21f)
        // Arched mane
        cubicTo(w * 0.68f, h * 0.22f, w * 0.76f, h * 0.38f, w * 0.73f, h * 0.77f)
        close()
    }
    drawPath(body, fill, alpha = alpha)
    drawPath(body, strokeColor, style = stroke, alpha = alpha)

    // Mane accent curve
    val mane = Path().apply {
        moveTo(w * 0.55f, h * 0.28f)
        cubicTo(w * 0.65f, h * 0.36f, w * 0.65f, h * 0.54f, w * 0.59f, h * 0.68f)
    }
    drawPath(
        mane,
        accent,
        style = Stroke(width = w * 0.036f, cap = StrokeCap.Round),
        alpha = alpha,
    )
    // Eye
    drawCircle(
        color = accent,
        radius = w * 0.036f,
        center = Offset(w * 0.40f, h * 0.30f),
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.20f, right = 0.80f)
}

private fun DrawScope.drawBishop(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    // Finial orb
    drawCircle(
        color = accent,
        radius = w * 0.055f,
        center = Offset(w * 0.50f, h * 0.14f),
        alpha = alpha,
    )
    drawCircle(
        color = strokeColor,
        radius = w * 0.055f,
        center = Offset(w * 0.50f, h * 0.14f),
        style = Stroke(stroke.width * 0.7f),
        alpha = alpha,
    )

    // Mitre head + body
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.19f)
        cubicTo(w * 0.67f, h * 0.28f, w * 0.68f, h * 0.46f, w * 0.58f, h * 0.54f)
        cubicTo(w * 0.66f, h * 0.62f, w * 0.72f, h * 0.68f, w * 0.72f, h * 0.77f)
        lineTo(w * 0.28f, h * 0.77f)
        cubicTo(w * 0.28f, h * 0.68f, w * 0.34f, h * 0.62f, w * 0.42f, h * 0.54f)
        cubicTo(w * 0.32f, h * 0.46f, w * 0.33f, h * 0.28f, w * 0.50f, h * 0.19f)
        close()
    }
    drawPath(body, fill, alpha = alpha)
    drawPath(body, strokeColor, style = stroke, alpha = alpha)

    // Diagonal mitre slit
    drawLine(
        color = accent,
        start = Offset(w * 0.44f, h * 0.32f),
        end = Offset(w * 0.57f, h * 0.43f),
        strokeWidth = w * 0.042f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    // Collar line
    drawLine(
        color = accent,
        start = Offset(w * 0.39f, h * 0.55f),
        end = Offset(w * 0.61f, h * 0.55f),
        strokeWidth = w * 0.04f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.21f, right = 0.79f)
}

private fun DrawScope.drawQueen(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    val crown = Path().apply {
        moveTo(w * 0.27f, h * 0.77f)
        lineTo(w * 0.18f, h * 0.32f)
        lineTo(w * 0.36f, h * 0.49f)
        lineTo(w * 0.50f, h * 0.21f)
        lineTo(w * 0.64f, h * 0.49f)
        lineTo(w * 0.82f, h * 0.32f)
        lineTo(w * 0.73f, h * 0.77f)
        close()
    }
    drawPath(crown, fill, alpha = alpha)
    drawPath(crown, strokeColor, style = stroke, alpha = alpha)

    // Crown jewels
    val jewelCenters = listOf(
        Offset(w * 0.18f, h * 0.28f),
        Offset(w * 0.50f, h * 0.17f),
        Offset(w * 0.82f, h * 0.28f),
    )
    for (center in jewelCenters) {
        drawCircle(color = accent, radius = w * 0.052f, center = center, alpha = alpha)
        drawCircle(
            color = strokeColor,
            radius = w * 0.052f,
            center = center,
            style = Stroke(stroke.width * 0.65f),
            alpha = alpha,
        )
    }
    // Lower circlet accent
    drawLine(
        color = accent,
        start = Offset(w * 0.31f, h * 0.68f),
        end = Offset(w * 0.69f, h * 0.68f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.20f, right = 0.80f)
}

private fun DrawScope.drawKing(
    w: Float,
    h: Float,
    fill: Brush,
    strokeColor: Color,
    stroke: Stroke,
    accent: Color,
    alpha: Float,
) {
    // Regal Cross
    val crossStroke = Stroke(width = w * 0.068f, cap = StrokeCap.Round)
    drawLine(
        color = accent,
        start = Offset(w * 0.50f, h * 0.09f),
        end = Offset(w * 0.50f, h * 0.27f),
        strokeWidth = crossStroke.width,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.41f, h * 0.16f),
        end = Offset(w * 0.59f, h * 0.16f),
        strokeWidth = crossStroke.width,
        cap = StrokeCap.Round,
        alpha = alpha,
    )

    // Broad imperial crown body
    val body = Path().apply {
        moveTo(w * 0.28f, h * 0.77f)
        cubicTo(w * 0.16f, h * 0.52f, w * 0.17f, h * 0.30f, w * 0.37f, h * 0.31f)
        quadraticTo(w * 0.50f, h * 0.34f, w * 0.50f, h * 0.25f)
        quadraticTo(w * 0.50f, h * 0.34f, w * 0.63f, h * 0.31f)
        cubicTo(w * 0.83f, h * 0.30f, w * 0.84f, h * 0.52f, w * 0.72f, h * 0.77f)
        close()
    }
    drawPath(body, fill, alpha = alpha)
    drawPath(body, strokeColor, style = stroke, alpha = alpha)

    // Center imperial ridge & circlet
    drawLine(
        color = accent,
        start = Offset(w * 0.50f, h * 0.32f),
        end = Offset(w * 0.50f, h * 0.67f),
        strokeWidth = w * 0.036f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.30f, h * 0.67f),
        end = Offset(w * 0.70f, h * 0.67f),
        strokeWidth = w * 0.048f,
        cap = StrokeCap.Round,
        alpha = alpha,
    )
    drawBasePlate(w, h, fill, strokeColor, stroke, alpha, left = 0.20f, right = 0.80f)
}
