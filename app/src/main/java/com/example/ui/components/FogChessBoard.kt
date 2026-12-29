package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AmbushAlert
import com.example.game.BoardSnapshot
import com.example.game.LastSeenGhost
import com.example.game.Move
import com.example.game.Square
import com.example.ui.theme.BoardPalette
import com.example.ui.theme.BrassGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SubtleFogText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FogChessBoard(
    snapshot: BoardSnapshot,
    visibleSquares: Set<Square>,
    selectedSquare: Square?,
    legalMoves: List<Move>,
    flipped: Boolean,
    ghosts: Map<Square, LastSeenGhost>,
    checkSquare: Square?,
    ambushAlert: AmbushAlert?,
    revealAll: Boolean,
    onSquareClick: (Square) -> Unit,
    modifier: Modifier = Modifier,
) {
    val legalDestSet = remember(legalMoves) { legalMoves.map { it.to }.toSet() }
    val infiniteTransition = rememberInfiniteTransition(label = "fog_drift")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift_phase",
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_phase",
    )

    val frameShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(16.dp, frameShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(frameShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF28221B), Color(0xFF14181D), Color(0xFF231F19))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(BrassGold.copy(alpha = 0.55f), SlateBorder, BrassGold.copy(alpha = 0.35f))
                ),
                shape = frameShape,
            )
            .padding(6.dp)
            .testTag("chess_board"),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp)),
        ) {
            val cellSize = maxWidth / 8

            // 1. Base board tiles, selection, legal move rings, coordinates & pieces
            for (displayRow in 0..7) {
                for (displayCol in 0..7) {
                    val boardRow = if (flipped) 7 - displayRow else displayRow
                    val boardCol = if (flipped) 7 - displayCol else displayCol
                    val sq = Square(boardRow, boardCol)
                    val isVisible = revealAll || sq in visibleSquares
                    val piece = snapshot[sq]
                    val ghost = if (!isVisible) ghosts[sq] else null
                    val isSelected = selectedSquare == sq
                    val isLegalDest = sq in legalDestSet
                    val isLastMoveSquare = isVisible &&
                        (snapshot.lastMove?.from == sq || snapshot.lastMove?.to == sq)
                    val isCheckSq = checkSquare == sq
                    val isAmbushSq = ambushAlert?.square == sq

                    val fogAlpha by animateFloatAsState(
                        targetValue = if (isVisible) 0f else 1f,
                        animationSpec = tween(durationMillis = 360),
                        label = "fog_${boardRow}_${boardCol}",
                    )

                    val squareColor = when {
                        isSelected -> if (sq.isLight) BoardPalette.LightSquareSelected else BoardPalette.DarkSquareSelected
                        isLastMoveSquare -> if (sq.isLight) BoardPalette.LastMoveLight else BoardPalette.LastMoveDark
                        else -> if (sq.isLight) BoardPalette.LightSquare else BoardPalette.DarkSquare
                    }

                    val coordTextColor = if (isVisible) {
                        if (sq.isLight) Color(0xFF53483A) else Color(0xFFD6CCB7)
                    } else {
                        SubtleFogText.copy(alpha = 0.45f)
                    }

                    val description = buildString {
                        append(sq.algebraic)
                        if (!isVisible) {
                            append(", fogged")
                            if (ghost != null) append(", last seen ${ghost.piece.color.displayName} ${ghost.piece.type.displayName}")
                        } else if (piece != null) {
                            append(", ${piece.color.displayName} ${piece.type.displayName}")
                        } else {
                            append(", empty")
                        }
                        if (isLegalDest) append(", legal move")
                    }

                    Box(
                        modifier = Modifier
                            .offset(x = cellSize * displayCol, y = cellSize * displayRow)
                            .size(cellSize)
                            .background(squareColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSquareClick(sq) }
                            .semantics { contentDescription = description }
                            .testTag("sq_${sq.algebraic}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Subtle check highlight (Standard rules only)
                        if (isCheckSq) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                BoardPalette.DangerCheck.copy(alpha = 0.85f),
                                                BoardPalette.DangerCheck.copy(alpha = 0.25f),
                                                Color.Transparent,
                                            )
                                        )
                                    )
                            )
                        }

                        // Piece (only rendered if visible)
                        if (isVisible && piece != null) {
                            ChessPieceIcon(
                                piece = piece,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp),
                            )
                        }

                        // Smooth volumetric fog overlay on unseen tiles
                        if (fogAlpha > 0.01f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val seed = (boardRow * 13 + boardCol * 29).toFloat()
                                val wispShiftX = sin(driftPhase + seed * 0.45f) * w * 0.14f
                                val wispShiftY = cos(driftPhase * 0.7f + seed * 0.35f) * h * 0.09f

                                // Base dark mist slate with subtle checkerboard echo
                                val baseColor = if (sq.isLight) Color(0xFF19242F) else Color(0xFF111921)
                                drawRect(color = baseColor.copy(alpha = fogAlpha))

                                // Drifting cloud wisp
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            BoardPalette.FogWisp.copy(alpha = 0.48f * fogAlpha),
                                            BoardPalette.FogMid.copy(alpha = 0.18f * fogAlpha),
                                            Color.Transparent,
                                        ),
                                        center = Offset(w * 0.5f + wispShiftX, h * 0.52f + wispShiftY),
                                        radius = w * 0.82f,
                                    ),
                                    radius = w * 0.82f,
                                    center = Offset(w * 0.5f + wispShiftX, h * 0.52f + wispShiftY),
                                )

                                // Faint etched fog tile grid line
                                drawRect(
                                    color = BoardPalette.FogBorder.copy(alpha = 0.55f * fogAlpha),
                                    style = Stroke(width = 1f),
                                )
                            }
                        }

                        // Optional Last-Seen Ghost silhouette inside fog
                        if (!isVisible && ghost != null) {
                            ChessPieceIcon(
                                piece = ghost.piece,
                                isGhost = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp),
                            )
                        }

                        // Selection corner brackets
                        if (isSelected) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val len = size.width * 0.24f
                                val s = 2.6.dp.toPx()
                                val inset = s / 2f
                                val col = Color(0xFF3E2E0C)
                                // Top-left
                                drawLine(col, Offset(inset, inset), Offset(len, inset), s, StrokeCap.Round)
                                drawLine(col, Offset(inset, inset), Offset(inset, len), s, StrokeCap.Round)
                                // Top-right
                                drawLine(col, Offset(size.width - len, inset), Offset(size.width - inset, inset), s, StrokeCap.Round)
                                drawLine(col, Offset(size.width - inset, inset), Offset(size.width - inset, len), s, StrokeCap.Round)
                                // Bottom-left
                                drawLine(col, Offset(inset, size.height - inset), Offset(len, size.height - inset), s, StrokeCap.Round)
                                drawLine(col, Offset(inset, size.height - len), Offset(inset, size.height - inset), s, StrokeCap.Round)
                                // Bottom-right
                                drawLine(col, Offset(size.width - len, size.height - inset), Offset(size.width - inset, size.height - inset), s, StrokeCap.Round)
                                drawLine(col, Offset(size.width - inset, size.height - len), Offset(size.width - inset, size.height - inset), s, StrokeCap.Round)
                            }
                        }

                        // Legal move indicator (dot for empty, brass ring for enemy capture)
                        if (isLegalDest) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                if (piece != null && isVisible) {
                                    drawRoundRect(
                                        color = BoardPalette.CaptureRing.copy(alpha = 0.92f),
                                        topLeft = Offset(size.width * 0.07f, size.height * 0.07f),
                                        size = Size(size.width * 0.86f, size.height * 0.86f),
                                        cornerRadius = CornerRadius(size.width * 0.22f, size.width * 0.22f),
                                        style = Stroke(width = 3.2.dp.toPx()),
                                    )
                                } else {
                                    drawCircle(
                                        color = Color(0xFF142029).copy(alpha = 0.56f),
                                        radius = size.width * 0.16f,
                                        center = center,
                                    )
                                    drawCircle(
                                        color = BrassGold.copy(alpha = 0.8f),
                                        radius = size.width * 0.075f,
                                        center = center,
                                    )
                                }
                            }
                        }

                        // Ambush crimson flash when a piece was just captured on this tile
                        if (isAmbushSq) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRect(
                                    color = BoardPalette.DangerCheck.copy(alpha = 0.38f * pulsePhase),
                                )
                                drawRect(
                                    color = BoardPalette.DangerCheck.copy(alpha = 0.9f * pulsePhase),
                                    style = Stroke(width = 2.8.dp.toPx()),
                                )
                            }
                        }

                        // File coordinate on bottom row
                        if (displayRow == 7) {
                            Text(
                                text = sq.fileChar.toString(),
                                color = coordTextColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = JetBrainsMonoFontFamily,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 3.dp, bottom = 1.dp),
                            )
                        }
                        // Rank coordinate on left column
                        if (displayCol == 0) {
                            Text(
                                text = sq.rankNum.toString(),
                                color = coordTextColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = JetBrainsMonoFontFamily,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 3.dp, top = 1.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
