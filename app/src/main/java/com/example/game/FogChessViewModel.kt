package com.example.game

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class AppScreen {
    LOBBY,
    GAME,
}

@Immutable
data class FogChessUiState(
    val screen: AppScreen = AppScreen.LOBBY,
    val config: GameConfig = GameConfig(),
    val hasActiveGame: Boolean = false,
    val snapshot: BoardSnapshot = ChessEngine.initialSnapshot(),
    val history: List<MoveRecord> = emptyList(),
    val playerSide: PieceColor = PieceColor.WHITE,
    val viewerSide: PieceColor = PieceColor.WHITE,
    val boardFlipped: Boolean = false,
    val selectedSquare: Square? = null,
    val legalMovesForSelected: List<Move> = emptyList(),
    val pendingPromotionMoves: List<Move>? = null,
    val outcome: GameOutcome = GameOutcome.Ongoing,
    val isAiThinking: Boolean = false,
    val showPrivacyCurtain: Boolean = false,
    val revealAllFog: Boolean = false,
    val replayPlyIndex: Int? = null, // null = live
    val whiteTimeSeconds: Int? = null,
    val blackTimeSeconds: Int? = null,
    val ambushAlert: AmbushAlert? = null,
    val lastSeenForWhite: Map<Square, LastSeenGhost> = emptyMap(),
    val lastSeenForBlack: Map<Square, LastSeenGhost> = emptyMap(),
    val showHowToPlay: Boolean = false,
    val showResignDialog: Boolean = false,
    val showMoveLogSheet: Boolean = false,
    val showOutcomeDialog: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val peakVisibleWhite: Int = 0,
    val peakVisibleBlack: Int = 0,
    val ambushCount: Int = 0,
) {
    val activeSnapshot: BoardSnapshot
        get() = when {
            replayPlyIndex == null -> snapshot
            replayPlyIndex == 0 -> ChessEngine.initialSnapshot()
            else -> history.getOrNull(replayPlyIndex - 1)?.snapshotAfter ?: snapshot
        }

    val isInReplay: Boolean
        get() = replayPlyIndex != null

    val effectiveViewer: PieceColor
        get() = when {
            config.mode == GameMode.VS_AI -> playerSide
            else -> viewerSide
        }

    val visibleSquares: Set<Square>
        get() = if (revealAllFog) {
            ALL_SQUARES
        } else {
            ChessEngine.computeVisibleSquares(activeSnapshot, effectiveViewer)
        }

    val currentGhosts: Map<Square, LastSeenGhost>
        get() = if (!config.memoryGhosts || revealAllFog || isInReplay) {
            emptyMap()
        } else if (effectiveViewer == PieceColor.WHITE) {
            lastSeenForWhite
        } else {
            lastSeenForBlack
        }

    val checkSquare: Square?
        get() {
            if (config.strictDarkRules) return null
            val side = activeSnapshot.sideToMove
            if (side != effectiveViewer && !revealAllFog) return null
            return if (ChessEngine.isInCheck(activeSnapshot, side)) activeSnapshot.findKing(side) else null
        }

    val isHumanTurn: Boolean
        get() = outcome is GameOutcome.Ongoing &&
            !isInReplay &&
            !showPrivacyCurtain &&
            !isAiThinking &&
            (config.mode == GameMode.PASS_AND_PLAY || snapshot.sideToMove == playerSide)

    val capturedByWhite: List<Piece>
        get() = history.mapNotNull { it.capturedPiece }.filter { it.color == PieceColor.BLACK }

    val capturedByBlack: List<Piece>
        get() = history.mapNotNull { it.capturedPiece }.filter { it.color == PieceColor.WHITE }

    val visibleCapturedCountForOpponent: Int
        get() = if (effectiveViewer == PieceColor.WHITE) capturedByBlack.size else capturedByWhite.size

    companion object {
        val ALL_SQUARES: Set<Square> = buildSet(64) {
            for (r in 0..7) for (c in 0..7) add(Square(r, c))
        }
    }
}

class FogChessViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FogChessUiState())
    val uiState: StateFlow<FogChessUiState> = _uiState.asStateFlow()

    private var clockJob: Job? = null
    private var aiJob: Job? = null
    private var ambushDismissJob: Job? = null
    private var alertIdCounter = 0L

    fun updateConfig(transform: (GameConfig) -> GameConfig) {
        _uiState.update { it.copy(config = transform(it.config)) }
    }

    fun startNewGame() {
        cancelBackgroundJobs()
        val cfg = _uiState.value.config
        val chosenPlayerSide = when {
            cfg.mode == GameMode.PASS_AND_PLAY -> PieceColor.WHITE
            cfg.sideChoice == SideChoice.WHITE -> PieceColor.WHITE
            cfg.sideChoice == SideChoice.BLACK -> PieceColor.BLACK
            else -> if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
        }
        val initial = ChessEngine.initialSnapshot()
        val whiteVis = ChessEngine.computeVisibleSquares(initial, PieceColor.WHITE).size
        val blackVis = ChessEngine.computeVisibleSquares(initial, PieceColor.BLACK).size

        _uiState.update {
            FogChessUiState(
                screen = AppScreen.GAME,
                config = cfg,
                hasActiveGame = true,
                snapshot = initial,
                history = emptyList(),
                playerSide = chosenPlayerSide,
                viewerSide = PieceColor.WHITE,
                boardFlipped = chosenPlayerSide == PieceColor.BLACK,
                whiteTimeSeconds = cfg.timeControl.initialSeconds,
                blackTimeSeconds = cfg.timeControl.initialSeconds,
                hapticsEnabled = it.hapticsEnabled,
                peakVisibleWhite = whiteVis,
                peakVisibleBlack = blackVis,
            )
        }
        startClockLoop()
        if (cfg.mode == GameMode.VS_AI && chosenPlayerSide == PieceColor.BLACK) {
            triggerAiTurn()
        }
    }

    fun resumeGame() {
        if (!_uiState.value.hasActiveGame) return
        _uiState.update { it.copy(screen = AppScreen.GAME) }
        val state = _uiState.value
        if (state.outcome is GameOutcome.Ongoing) {
            startClockLoop()
            if (state.config.mode == GameMode.VS_AI && state.snapshot.sideToMove != state.playerSide && !state.isAiThinking) {
                triggerAiTurn()
            }
        }
    }

    fun returnToLobby() {
        cancelClockOnly()
        _uiState.update {
            it.copy(
                screen = AppScreen.LOBBY,
                showOutcomeDialog = false,
                showMoveLogSheet = false,
                showResignDialog = false,
                hasActiveGame = it.outcome is GameOutcome.Ongoing || it.history.isNotEmpty(),
            )
        }
    }

    fun toggleFlipBoard() {
        _uiState.update { it.copy(boardFlipped = !it.boardFlipped) }
    }

    fun toggleHaptics() {
        _uiState.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
    }

    fun setHowToPlayVisible(visible: Boolean) {
        _uiState.update { it.copy(showHowToPlay = visible) }
    }

    fun setMoveLogVisible(visible: Boolean) {
        _uiState.update { it.copy(showMoveLogSheet = visible) }
    }

    fun setResignDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showResignDialog = visible) }
    }

    fun dismissOutcomeDialog() {
        _uiState.update { it.copy(showOutcomeDialog = false) }
    }

    fun revealPrivacyCurtain() {
        _uiState.update {
            val side = it.snapshot.sideToMove
            it.copy(
                showPrivacyCurtain = false,
                viewerSide = side,
                boardFlipped = side == PieceColor.BLACK,
            )
        }
    }

    fun resignGame() {
        val state = _uiState.value
        if (state.outcome !is GameOutcome.Ongoing) return
        cancelBackgroundJobs()
        val winner = if (state.config.mode == GameMode.VS_AI) {
            state.playerSide.opposite()
        } else {
            state.snapshot.sideToMove.opposite()
        }
        _uiState.update {
            it.copy(
                outcome = GameOutcome.Victory(winner, "${winner.opposite().displayName} resigned"),
                showResignDialog = false,
                showOutcomeDialog = true,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                pendingPromotionMoves = null,
            )
        }
    }

    fun onSquareTapped(square: Square): TapFeedback {
        val state = _uiState.value
        if (!state.isHumanTurn) return TapFeedback.NONE

        val selected = state.selectedSquare
        // If tapping a valid legal destination for the selected piece
        if (selected != null) {
            val matching = state.legalMovesForSelected.filter { it.to == square }
            if (matching.size == 1) {
                executeMove(matching.first())
                val isCapture = state.snapshot[square] != null || matching.first().isEnPassant
                return if (isCapture) TapFeedback.CAPTURE else TapFeedback.MOVE
            } else if (matching.size > 1) {
                // Promotion choices
                _uiState.update { it.copy(pendingPromotionMoves = matching) }
                return TapFeedback.SELECT
            }
        }

        // Otherwise, select own piece if present
        val tappedPiece = state.snapshot[square]
        if (tappedPiece != null && tappedPiece.color == state.snapshot.sideToMove) {
            if (selected == square) {
                _uiState.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
                return TapFeedback.NONE
            }
            val moves = ChessEngine.legalMovesFrom(state.snapshot, square, state.config.strictDarkRules)
            _uiState.update {
                it.copy(
                    selectedSquare = square,
                    legalMovesForSelected = moves,
                )
            }
            return TapFeedback.SELECT
        }

        // Tapping empty/fog clears selection
        if (selected != null) {
            _uiState.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
        }
        return TapFeedback.NONE
    }

    fun choosePromotion(pieceType: PieceType) {
        val choices = _uiState.value.pendingPromotionMoves ?: return
        val move = choices.firstOrNull { it.promotion == pieceType } ?: choices.first()
        _uiState.update { it.copy(pendingPromotionMoves = null) }
        executeMove(move)
    }

    fun cancelPromotion() {
        _uiState.update { it.copy(pendingPromotionMoves = null) }
    }

    fun undoLastMove() {
        val state = _uiState.value
        if (state.history.isEmpty() || state.isAiThinking || state.isInReplay) return
        if (state.config.mode == GameMode.PASS_AND_PLAY) return // keep fair in pass & play

        val stepsBack = if (state.snapshot.sideToMove == state.playerSide && state.history.size >= 2) 2 else 1
        val targetSize = (state.history.size - stepsBack).coerceAtLeast(0)
        val trimmed = state.history.take(targetSize)
        val restoredSnapshot = trimmed.lastOrNull()?.snapshotAfter ?: ChessEngine.initialSnapshot()

        _uiState.update {
            it.copy(
                snapshot = restoredSnapshot,
                history = trimmed,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                pendingPromotionMoves = null,
                outcome = GameOutcome.Ongoing,
                showOutcomeDialog = false,
                revealAllFog = false,
                ambushAlert = null,
                lastSeenForWhite = emptyMap(),
                lastSeenForBlack = emptyMap(),
            )
        }
        startClockLoop()
    }

    fun toggleRevealFog() {
        val state = _uiState.value
        if (state.outcome is GameOutcome.Ongoing) return // Never allow peeking live!
        _uiState.update { it.copy(revealAllFog = !it.revealAllFog) }
    }

    fun enterReplay(revealFog: Boolean = true) {
        _uiState.update {
            it.copy(
                showOutcomeDialog = false,
                revealAllFog = revealFog,
                replayPlyIndex = it.history.size,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
            )
        }
    }

    fun stepReplay(delta: Int) {
        val state = _uiState.value
        val current = state.replayPlyIndex ?: state.history.size
        val next = (current + delta).coerceIn(0, state.history.size)
        _uiState.update { it.copy(replayPlyIndex = next) }
    }

    fun jumpToReplayPly(ply: Int) {
        val max = _uiState.value.history.size
        _uiState.update { it.copy(replayPlyIndex = ply.coerceIn(0, max)) }
    }

    private fun executeMove(move: Move) {
        val state = _uiState.value
        val prevSnapshot = state.snapshot
        val prevVisibleWhite = ChessEngine.computeVisibleSquares(prevSnapshot, PieceColor.WHITE)
        val prevVisibleBlack = ChessEngine.computeVisibleSquares(prevSnapshot, PieceColor.BLACK)

        val record = ChessEngine.applyMove(
            snapshot = prevSnapshot,
            move = move,
            plyIndex = state.history.size + 1,
            strictDarkRules = state.config.strictDarkRules,
        )
        val nextSnapshot = record.snapshotAfter
        val newHistory = state.history + record
        val newOutcome = ChessEngine.evaluateOutcome(nextSnapshot, state.config.strictDarkRules)

        // Update ghost memories (enemies seen before that slipped back into fog)
        val nextGhostsWhite = updateGhosts(
            existing = state.lastSeenForWhite,
            prevSnapshot = prevSnapshot,
            nextSnapshot = nextSnapshot,
            prevVisible = prevVisibleWhite,
            nextVisible = record.visibleToWhiteAfter,
            viewer = PieceColor.WHITE,
        )
        val nextGhostsBlack = updateGhosts(
            existing = state.lastSeenForBlack,
            prevSnapshot = prevSnapshot,
            nextSnapshot = nextSnapshot,
            prevVisible = prevVisibleBlack,
            nextVisible = record.visibleToBlackAfter,
            viewer = PieceColor.BLACK,
        )

        // Check for Ambush alert (opponent captured one of the viewer's pieces)
        var newAlert = state.ambushAlert
        var ambushIncrement = 0
        val captured = record.capturedPiece
        if (captured != null && captured.type != PieceType.KING) {
            val notifyForHuman = when (state.config.mode) {
                GameMode.VS_AI -> captured.color == state.playerSide
                GameMode.PASS_AND_PLAY -> true
            }
            if (notifyForHuman) {
                alertIdCounter += 1
                newAlert = AmbushAlert(
                    square = move.to,
                    capturedType = captured.type,
                    victimColor = captured.color,
                    id = alertIdCounter,
                )
                if (captured.color == state.playerSide) ambushIncrement = 1
            }
        }

        val showCurtain = state.config.mode == GameMode.PASS_AND_PLAY && newOutcome is GameOutcome.Ongoing

        _uiState.update {
            it.copy(
                snapshot = nextSnapshot,
                history = newHistory,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                pendingPromotionMoves = null,
                outcome = newOutcome,
                showOutcomeDialog = newOutcome !is GameOutcome.Ongoing,
                showPrivacyCurtain = showCurtain,
                revealAllFog = if (newOutcome !is GameOutcome.Ongoing) false else it.revealAllFog,
                ambushAlert = newAlert,
                lastSeenForWhite = nextGhostsWhite,
                lastSeenForBlack = nextGhostsBlack,
                peakVisibleWhite = maxOf(it.peakVisibleWhite, record.visibleToWhiteAfter.size),
                peakVisibleBlack = maxOf(it.peakVisibleBlack, record.visibleToBlackAfter.size),
                ambushCount = it.ambushCount + ambushIncrement,
            )
        }

        if (newAlert != null && newAlert.id == alertIdCounter) {
            scheduleAmbushDismiss(newAlert.id)
        }

        if (newOutcome !is GameOutcome.Ongoing) {
            cancelBackgroundJobs()
            return
        }

        if (state.config.mode == GameMode.VS_AI && nextSnapshot.sideToMove != state.playerSide) {
            triggerAiTurn()
        }
    }

    private fun triggerAiTurn() {
        aiJob?.cancel()
        _uiState.update { it.copy(isAiThinking = true) }
        aiJob = viewModelScope.launch {
            delay(460L)
            val state = _uiState.value
            if (state.outcome !is GameOutcome.Ongoing || state.snapshot.sideToMove == state.playerSide) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val aiGhosts = if (state.snapshot.sideToMove == PieceColor.WHITE) {
                state.lastSeenForWhite
            } else {
                state.lastSeenForBlack
            }
            val chosenMove = withContext(Dispatchers.Default) {
                FogAiEngine.chooseMove(
                    snapshot = state.snapshot,
                    difficulty = state.config.difficulty,
                    strictDarkRules = state.config.strictDarkRules,
                    rememberedEnemies = aiGhosts.filterValues { it.turnsAgo <= 3 },
                )
            }
            _uiState.update { it.copy(isAiThinking = false) }
            if (chosenMove != null && _uiState.value.outcome is GameOutcome.Ongoing) {
                executeMove(chosenMove)
            }
        }
    }

    private fun updateGhosts(
        existing: Map<Square, LastSeenGhost>,
        prevSnapshot: BoardSnapshot,
        nextSnapshot: BoardSnapshot,
        prevVisible: Set<Square>,
        nextVisible: Set<Square>,
        viewer: PieceColor,
    ): Map<Square, LastSeenGhost> {
        val updated = HashMap<Square, LastSeenGhost>()
        // Age existing ghosts if still in fog
        for ((sq, ghost) in existing) {
            if (sq !in nextVisible && ghost.turnsAgo < 6) {
                updated[sq] = ghost.copy(turnsAgo = ghost.turnsAgo + 1)
            }
        }
        // Any enemy that WAS visible and is NOW fogged becomes a fresh ghost
        for (sq in prevVisible) {
            if (sq !in nextVisible) {
                val p = prevSnapshot[sq]
                if (p != null && p.color != viewer) {
                    updated[sq] = LastSeenGhost(sq, p, turnsAgo = 1)
                }
            }
        }
        // Clear ghosts on squares currently occupied by friendly pieces or visibly empty
        for (sq in nextVisible) {
            updated.remove(sq)
        }
        // Also clear ghost if a friendly move actually captured on it
        val lastMove = nextSnapshot.lastMove
        if (lastMove != null) updated.remove(lastMove.to)
        return updated
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        val state = _uiState.value
        if (state.config.timeControl.initialSeconds == null) return

        clockJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value
                if (s.screen != AppScreen.GAME || s.outcome !is GameOutcome.Ongoing || s.showPrivacyCurtain) {
                    continue
                }
                if (s.snapshot.sideToMove == PieceColor.WHITE) {
                    val left = (s.whiteTimeSeconds ?: return@launch) - 1
                    if (left <= 0) {
                        _uiState.update {
                            it.copy(
                                whiteTimeSeconds = 0,
                                outcome = GameOutcome.Victory(PieceColor.BLACK, "White ran out of time"),
                                showOutcomeDialog = true,
                            )
                        }
                        break
                    } else {
                        _uiState.update { it.copy(whiteTimeSeconds = left) }
                    }
                } else {
                    val left = (s.blackTimeSeconds ?: return@launch) - 1
                    if (left <= 0) {
                        _uiState.update {
                            it.copy(
                                blackTimeSeconds = 0,
                                outcome = GameOutcome.Victory(PieceColor.WHITE, "Black ran out of time"),
                                showOutcomeDialog = true,
                            )
                        }
                        break
                    } else {
                        _uiState.update { it.copy(blackTimeSeconds = left) }
                    }
                }
            }
        }
    }

    private fun scheduleAmbushDismiss(id: Long) {
        ambushDismissJob?.cancel()
        ambushDismissJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update {
                if (it.ambushAlert?.id == id) it.copy(ambushAlert = null) else it
            }
        }
    }

    private fun cancelClockOnly() {
        clockJob?.cancel()
        clockJob = null
    }

    private fun cancelBackgroundJobs() {
        clockJob?.cancel()
        clockJob = null
        aiJob?.cancel()
        aiJob = null
        ambushDismissJob?.cancel()
        ambushDismissJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelBackgroundJobs()
    }
}

enum class TapFeedback {
    NONE,
    SELECT,
    MOVE,
    CAPTURE,
}
