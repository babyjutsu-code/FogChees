package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FogChessUiState
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.Piece
import com.example.game.PieceColor
import com.example.game.Square
import com.example.game.TapFeedback
import com.example.ui.components.ChessPieceIcon
import com.example.ui.components.FogChessBoard
import com.example.ui.theme.AmbushCrimson
import com.example.ui.theme.AmbushCrimsonSoft
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MistTeal
import com.example.ui.theme.MutedMistText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    state: FogChessUiState,
    onBackToLobby: () -> Unit,
    onSquareTap: (Square) -> TapFeedback,
    onFlipBoard: () -> Unit,
    onUndo: () -> Unit,
    onToggleHaptics: () -> Unit,
    onShowResign: () -> Unit,
    onShowHowToPlay: () -> Unit,
    onShowMoveLog: () -> Unit,
    onToggleRevealFog: () -> Unit,
    onStepReplay: (Int) -> Unit,
    onJumpReplay: (Int) -> Unit,
    onRevealCurtain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val visibleCount = state.visibleSquares.size
    val visibleRatio by animateFloatAsState(
        targetValue = (visibleCount / 64f).coerceIn(0f, 1f),
        label = "vision_ratio",
    )

    val topSide = if (state.boardFlipped) PieceColor.WHITE else PieceColor.BLACK
    val bottomSide = topSide.opposite()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131A22), ObsidianNight, Color(0xFF0C1014))
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top HUD bar
            TopGameBar(
                visibleCount = visibleCount,
                visibleRatio = visibleRatio,
                revealAll = state.revealAllFog,
                hapticsEnabled = state.hapticsEnabled,
                onBack = onBackToLobby,
                onToggleHaptics = onToggleHaptics,
                onShowHelp = onShowHowToPlay,
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                val isWide = maxWidth >= 700.dp

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            PlayerBar(
                                state = state,
                                side = topSide,
                                isTop = true,
                                modifier = Modifier.widthIn(max = 560.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            FogChessBoard(
                                snapshot = state.activeSnapshot,
                                visibleSquares = state.visibleSquares,
                                selectedSquare = if (state.isInReplay) null else state.selectedSquare,
                                legalMoves = if (state.isInReplay) emptyList() else state.legalMovesForSelected,
                                flipped = state.boardFlipped,
                                ghosts = state.currentGhosts,
                                checkSquare = state.checkSquare,
                                ambushAlert = state.ambushAlert,
                                revealAll = state.revealAllFog,
                                onSquareClick = { sq ->
                                    val fb = onSquareTap(sq)
                                    if (state.hapticsEnabled && fb != TapFeedback.NONE) {
                                        haptic.performHapticFeedback(
                                            if (fb == TapFeedback.CAPTURE) HapticFeedbackType.LongPress
                                            else HapticFeedbackType.TextHandleMove
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .widthIn(max = 560.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            PlayerBar(
                                state = state,
                                side = bottomSide,
                                isTop = false,
                                modifier = Modifier.widthIn(max = 560.dp),
                            )
                        }

                        // Right supporting pane: Live Recon Log & status
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .width(280.dp)
                                .fillMaxHeight(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                ReconLogPanel(
                                    history = state.history,
                                    viewer = state.effectiveViewer,
                                    revealAll = state.revealAllFog,
                                    activeReplayPly = state.replayPlyIndex,
                                    onSelectPly = onJumpReplay,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.height(12.dp))
                                StatusCalloutPill(state)
                            }
                        }
                    }
                } else {
                    // Phone portrait layout
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Ambush banner floats smoothly above opponent panel when triggered
                        AnimatedVisibility(
                            visible = state.ambushAlert != null || state.isAiThinking,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically(),
                        ) {
                            if (state.ambushAlert != null) {
                                Surface(
                                    color = AmbushCrimsonSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AmbushCrimson.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp)
                                        .testTag("ambush_banner"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = AmbushCrimson,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Ambush! ${state.ambushAlert.victimColor.displayName} ${state.ambushAlert.capturedType.displayName} lost on ${state.ambushAlert.square.algebraic}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            } else if (state.isAiThinking) {
                                Surface(
                                    color = SlateElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MistTeal.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = MistTeal,
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "${state.config.difficulty.label} AI probing the fog…",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MistTeal,
                                        )
                                    }
                                }
                            }
                        }

                        PlayerBar(
                            state = state,
                            side = topSide,
                            isTop = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        FogChessBoard(
                            snapshot = state.activeSnapshot,
                            visibleSquares = state.visibleSquares,
                            selectedSquare = if (state.isInReplay) null else state.selectedSquare,
                            legalMoves = if (state.isInReplay) emptyList() else state.legalMovesForSelected,
                            flipped = state.boardFlipped,
                            ghosts = state.currentGhosts,
                            checkSquare = state.checkSquare,
                            ambushAlert = state.ambushAlert,
                            revealAll = state.revealAllFog,
                            onSquareClick = { sq ->
                                val fb = onSquareTap(sq)
                                if (state.hapticsEnabled && fb != TapFeedback.NONE) {
                                    haptic.performHapticFeedback(
                                        if (fb == TapFeedback.CAPTURE) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        PlayerBar(
                            state = state,
                            side = bottomSide,
                            isTop = false,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        StatusCalloutPill(state)
                    }
                }
            }

            // Bottom Action Bar (Live vs Replay mode)
            if (state.outcome !is GameOutcome.Ongoing && state.isInReplay) {
                ReplayControlBar(
                    currentPly = state.replayPlyIndex ?: state.history.size,
                    maxPly = state.history.size,
                    revealAll = state.revealAllFog,
                    onStepBack = { onStepReplay(-1) },
                    onStepForward = { onStepReplay(1) },
                    onJumpPly = onJumpReplay,
                    onToggleReveal = onToggleRevealFog,
                    onLobby = onBackToLobby,
                )
            } else {
                LiveActionBar(
                    state = state,
                    onFlip = onFlipBoard,
                    onUndo = onUndo,
                    onShowLog = onShowMoveLog,
                    onShowResign = onShowResign,
                    onToggleReveal = onToggleRevealFog,
                )
            }
        }

        // Pass & Play Privacy Curtain (completely hides board between turns)
        AnimatedVisibility(
            visible = state.showPrivacyCurtain,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            PrivacyCurtainOverlay(
                nextSide = state.snapshot.sideToMove,
                lastMoveCapture = state.history.lastOrNull()?.capturedPiece != null,
                onReveal = onRevealCurtain,
            )
        }
    }
}

@Composable
private fun TopGameBar(
    visibleCount: Int,
    visibleRatio: Float,
    revealAll: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleHaptics: () -> Unit,
    onShowHelp: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("game_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to lobby",
                tint = IvoryText,
            )
        }

        // Vision Telemetry Gauge
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (revealAll) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = if (revealAll) BrassGold else MistTeal,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (revealAll) "FOG LIFTED" else "VISION",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (revealAll) BrassGold else MistTeal,
                        letterSpacing = 1.2.sp,
                    )
                }
                Text(
                    text = "$visibleCount / 64",
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryText,
                )
            }
            LinearProgressIndicator(
                progress = { visibleRatio },
                color = if (revealAll) BrassGold else MistTeal,
                trackColor = SlateSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }

        IconButton(
            onClick = onToggleHaptics,
            modifier = Modifier.testTag("toggle_haptics_button"),
        ) {
            Icon(
                imageVector = Icons.Default.Vibration,
                contentDescription = if (hapticsEnabled) "Disable haptics" else "Enable haptics",
                tint = if (hapticsEnabled) BrassGold else MutedMistText.copy(alpha = 0.45f),
            )
        }

        IconButton(
            onClick = onShowHelp,
            modifier = Modifier.testTag("game_help_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = "How fog works",
                tint = MutedMistText,
            )
        }
    }
}

@Composable
private fun PlayerBar(
    state: FogChessUiState,
    side: PieceColor,
    isTop: Boolean,
    modifier: Modifier = Modifier,
) {
    val isTurn = state.activeSnapshot.sideToMove == side && state.outcome is GameOutcome.Ongoing
    val isViewer = side == state.effectiveViewer
    val label = when {
        state.config.mode == GameMode.PASS_AND_PLAY -> "${side.displayName} Player"
        isViewer -> "You (${side.displayName})"
        else -> "${state.config.difficulty.label} AI (${side.displayName})"
    }

    val capturedPieces: List<Piece> = if (side == PieceColor.WHITE) {
        state.capturedByWhite
    } else {
        state.capturedByBlack
    }

    val timeSeconds = if (side == PieceColor.WHITE) state.whiteTimeSeconds else state.blackTimeSeconds

    Surface(
        color = if (isTurn) SlateElevated else DeepSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isTurn) 1.2.dp else 1.dp,
            color = if (isTurn) BrassGold.copy(alpha = 0.6f) else SlateBorder.copy(alpha = 0.55f),
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (side == PieceColor.WHITE) IvoryText else ObsidianNight)
                    .border(
                        width = 1.5.dp,
                        color = if (isTurn) BrassGold else SlateBorder,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isTurn) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(BrassGold)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isTurn) IvoryText else MutedMistText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (capturedPieces.isEmpty()) {
                        Text(
                            text = if (isTop) "In the mist" else "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedMistText.copy(alpha = 0.7f),
                        )
                    } else {
                        // In fog rules, you see exact pieces you captured AND pieces you lost
                        capturedPieces.take(8).forEach { cap ->
                            ChessPieceIcon(
                                piece = cap,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        if (capturedPieces.size > 8) {
                            Text(
                                text = "+${capturedPieces.size - 8}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedMistText,
                            )
                        }
                    }
                }
            }

            if (timeSeconds != null) {
                val mins = timeSeconds / 60
                val secs = timeSeconds % 60
                val isLow = timeSeconds < 30
                Surface(
                    color = if (isLow) AmbushCrimsonSoft else ObsidianNight.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isLow) AmbushCrimson else SlateBorder),
                ) {
                    Text(
                        text = "%d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = when {
                            isLow -> AmbushCrimson
                            isTurn -> BrassGoldBright
                            else -> MutedMistText
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCalloutPill(state: FogChessUiState) {
    val text = when {
        state.isInReplay -> {
            val ply = state.replayPlyIndex ?: state.history.size
            if (ply == 0) "Starting Position"
            else {
                val rec = state.history.getOrNull(ply - 1)
                "Ply $ply / ${state.history.size} • ${rec?.side?.displayName}: ${rec?.displayNotationFor(state.effectiveViewer, state.revealAllFog) ?: ""}"
            }
        }
        state.outcome !is GameOutcome.Ongoing -> {
            when (val o = state.outcome) {
                is GameOutcome.Victory -> "${o.winner.displayName} wins — ${o.reason}"
                is GameOutcome.Draw -> o.reason
                GameOutcome.Ongoing -> ""
            }
        }
        state.checkSquare != null -> "Check! Protect your King"
        state.config.strictDarkRules -> "Dark Rules active • Capture the King"
        else -> "${state.snapshot.sideToMove.displayName} to move"
    }

    val isWarning = state.checkSquare != null
    Surface(
        color = if (isWarning) AmbushCrimsonSoft else SlateSurface.copy(alpha = 0.75f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (isWarning) AmbushCrimson else SlateBorder.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isWarning) IvoryText else MutedMistText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LiveActionBar(
    state: FogChessUiState,
    onFlip: () -> Unit,
    onUndo: () -> Unit,
    onShowLog: () -> Unit,
    onShowResign: () -> Unit,
    onToggleReveal: () -> Unit,
) {
    val gameOver = state.outcome !is GameOutcome.Ongoing
    Surface(
        color = DeepSlate,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ActionBarItem(
                icon = Icons.Default.ScreenRotation,
                label = stringResource(R.string.flip_board),
                enabled = true,
                onClick = onFlip,
                testTag = "action_flip",
            )
            if (gameOver) {
                ActionBarItem(
                    icon = if (state.revealAllFog) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    label = if (state.revealAllFog) stringResource(R.string.hide_fog) else stringResource(R.string.lift_fog),
                    enabled = true,
                    tint = BrassGold,
                    onClick = onToggleReveal,
                    testTag = "action_toggle_fog",
                )
            } else {
                ActionBarItem(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    label = stringResource(R.string.undo),
                    enabled = state.config.mode == GameMode.VS_AI && state.history.isNotEmpty() && !state.isAiThinking,
                    onClick = onUndo,
                    testTag = "action_undo",
                )
            }
            ActionBarItem(
                icon = Icons.Default.History,
                label = "Log (${state.history.size})",
                enabled = true,
                onClick = onShowLog,
                testTag = "action_log",
            )
            if (!gameOver) {
                ActionBarItem(
                    icon = Icons.Default.Flag,
                    label = stringResource(R.string.resign),
                    enabled = true,
                    tint = AmbushCrimson.copy(alpha = 0.9f),
                    onClick = onShowResign,
                    testTag = "action_resign",
                )
            }
        }
    }
}

@Composable
private fun ReplayControlBar(
    currentPly: Int,
    maxPly: Int,
    revealAll: Boolean,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onJumpPly: (Int) -> Unit,
    onToggleReveal: () -> Unit,
    onLobby: () -> Unit,
) {
    Surface(
        color = DeepSlate,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("replay_bar"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (maxPly > 0) {
                Slider(
                    value = currentPly.toFloat(),
                    onValueChange = { onJumpPly(it.roundToInt()) },
                    valueRange = 0f..maxPly.toFloat(),
                    steps = (maxPly - 1).coerceAtLeast(0),
                    colors = SliderDefaults.colors(
                        thumbColor = BrassGold,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = SlateSurface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onStepBack,
                    enabled = currentPly > 0,
                    modifier = Modifier.testTag("replay_prev"),
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous move",
                        tint = if (currentPly > 0) IvoryText else MutedMistText.copy(alpha = 0.4f),
                    )
                }

                Button(
                    onClick = onToggleReveal,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (revealAll) MistTeal.copy(alpha = 0.2f) else BrassGold,
                        contentColor = if (revealAll) MistTeal else ObsidianNight,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("replay_toggle_fog"),
                ) {
                    Icon(
                        imageVector = if (revealAll) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (revealAll) stringResource(R.string.hide_fog) else stringResource(R.string.lift_fog),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                IconButton(
                    onClick = onStepForward,
                    enabled = currentPly < maxPly,
                    modifier = Modifier.testTag("replay_next"),
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next move",
                        tint = if (currentPly < maxPly) IvoryText else MutedMistText.copy(alpha = 0.4f),
                    )
                }

                Button(
                    onClick = onLobby,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateSurface,
                        contentColor = IvoryText,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("replay_lobby_button"),
                ) {
                    Text(
                        text = stringResource(R.string.back_to_lobby),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionBarItem(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    tint: Color = IvoryText,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 64.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else MutedMistText.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) MutedMistText else MutedMistText.copy(alpha = 0.35f),
                maxLines = 1,
            )
        }
    }
}
