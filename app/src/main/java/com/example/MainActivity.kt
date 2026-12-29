package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.FogChessViewModel
import com.example.game.GameOutcome
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HowToPlaySheet
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MoveLogBottomSheet
import com.example.ui.screens.OutcomeDialog
import com.example.ui.screens.PromotionDialog
import com.example.ui.screens.ResignConfirmDialog
import com.example.ui.theme.FogChessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FogChessTheme {
                FogChessApp()
            }
        }
    }
}

@Composable
fun FogChessApp(
    viewModel: FogChessViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = state.screen,
        animationSpec = tween(durationMillis = 280),
        label = "screen_crossfade",
    ) { screen ->
        when (screen) {
            AppScreen.LOBBY -> {
                LobbyScreen(
                    state = state,
                    onUpdateConfig = viewModel::updateConfig,
                    onStartGame = viewModel::startNewGame,
                    onResumeGame = viewModel::resumeGame,
                    onShowHowToPlay = { viewModel.setHowToPlayVisible(true) },
                )
            }
            AppScreen.GAME -> {
                BackHandler {
                    viewModel.returnToLobby()
                }
                GameScreen(
                    state = state,
                    onBackToLobby = viewModel::returnToLobby,
                    onSquareTap = viewModel::onSquareTapped,
                    onFlipBoard = viewModel::toggleFlipBoard,
                    onUndo = viewModel::undoLastMove,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onShowResign = { viewModel.setResignDialogVisible(true) },
                    onShowHowToPlay = { viewModel.setHowToPlayVisible(true) },
                    onShowMoveLog = { viewModel.setMoveLogVisible(true) },
                    onToggleRevealFog = viewModel::toggleRevealFog,
                    onStepReplay = viewModel::stepReplay,
                    onJumpReplay = viewModel::jumpToReplayPly,
                    onRevealCurtain = viewModel::revealPrivacyCurtain,
                )
            }
        }
    }

    // Shared modal overlays
    if (state.showHowToPlay) {
        HowToPlaySheet(onDismiss = { viewModel.setHowToPlayVisible(false) })
    }
    if (state.showMoveLogSheet) {
        MoveLogBottomSheet(
            history = state.history,
            viewer = state.effectiveViewer,
            revealAll = state.revealAllFog,
            activeReplayPly = state.replayPlyIndex,
            onSelectPly = { ply ->
                viewModel.jumpToReplayPly(ply)
                viewModel.setMoveLogVisible(false)
            },
            onDismiss = { viewModel.setMoveLogVisible(false) },
        )
    }
    if (state.showResignDialog) {
        ResignConfirmDialog(
            onConfirm = viewModel::resignGame,
            onDismiss = { viewModel.setResignDialogVisible(false) },
        )
    }
    val pendingPromos = state.pendingPromotionMoves
    if (!pendingPromos.isNullOrEmpty()) {
        PromotionDialog(
            color = state.snapshot.sideToMove,
            onSelect = viewModel::choosePromotion,
            onDismiss = viewModel::cancelPromotion,
        )
    }
    if (state.showOutcomeDialog && state.outcome !is GameOutcome.Ongoing) {
        OutcomeDialog(
            state = state,
            onReviewReveal = { viewModel.enterReplay(revealFog = true) },
            onPlayAgain = viewModel::startNewGame,
            onLobby = viewModel::returnToLobby,
            onDismiss = viewModel::dismissOutcomeDialog,
        )
    }
}
