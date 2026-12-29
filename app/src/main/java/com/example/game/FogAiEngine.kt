package com.example.game

import kotlin.random.Random

/**
 * Belief-aware AI that plays from its own Fog of War perspective so it never cheats
 * by peeking at unseen opponent pieces.
 */
object FogAiEngine {

    private val PAWN_TABLE = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5,  5, 10, 27, 27, 10,  5,  5,
        0,  0,  0, 22, 22,  0,  0,  0,
        5, -5,-10,  0,  0,-10, -5,  5,
        5, 10, 10,-20,-20, 10, 10,  5,
        0,  0,  0,  0,  0,  0,  0,  0,
    )

    private val KNIGHT_TABLE = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -30,  5, 15, 20, 20, 15,  5,-30,
        -30,  5, 20, 24, 24, 20,  5,-30,
        -30,  0, 18, 24, 24, 18,  0,-30,
        -30,  5, 12, 16, 16, 12,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50,
    )

    private val BISHOP_TABLE = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  5,  0,  0,  0,  0,  5,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  0, 12, 14, 14, 12,  0,-10,
        -10,  5,  8, 14, 14,  8,  5,-10,
        -10,  0,  8, 10, 10,  8,  0,-10,
        -10,  8,  0,  0,  0,  0,  8,-10,
        -20,-10,-10,-10,-10,-10,-10,-20,
    )

    private val ROOK_TABLE = intArrayOf(
        0,  0,  0,  5,  5,  0,  0,  0,
        5, 10, 10, 10, 10, 10, 10,  5,
        -5, 0,  0,  0,  0,  0,  0, -5,
        -5, 0,  0,  0,  0,  0,  0, -5,
        -5, 0,  0,  0,  0,  0,  0, -5,
        -5, 0,  0,  0,  0,  0,  0, -5,
        -5, 0,  0,  0,  0,  0,  0, -5,
        0,  0,  2,  8,  8,  2,  0,  0,
    )

    private val KING_TABLE = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
        20, 20,  0,  0,  0,  0, 20, 20,
        20, 30, 10,  0,  0, 10, 30, 20,
        20, 35, 15,  0,  0, 15, 35, 20,
    )

    /**
     * Picks the best legal move for [snapshot.sideToMove] strictly using information visible
     * to that side (plus [rememberedEnemies] recently spotted inside the fog).
     */
    fun chooseMove(
        snapshot: BoardSnapshot,
        difficulty: AiDifficulty,
        strictDarkRules: Boolean,
        rememberedEnemies: Map<Square, LastSeenGhost> = emptyMap(),
        random: Random = Random.Default,
    ): Move? {
        val aiColor = snapshot.sideToMove
        val legalMoves = ChessEngine.generateLegalMoves(snapshot, aiColor, strictDarkRules)
        if (legalMoves.isEmpty()) return null

        // Always grab an immediately visible King capture!
        val kingCapture = legalMoves.firstOrNull { snapshot[it.to]?.type == PieceType.KING }
        if (kingCapture != null) return kingCapture

        // Build a fog-filtered belief snapshot containing only own pieces + visible enemies + fresh ghosts
        val visibleNow = ChessEngine.computeVisibleSquares(snapshot, aiColor)
        val beliefCells = MutableList<Piece?>(64) { idx ->
            val r = idx / 8
            val c = idx % 8
            val sq = Square(r, c)
            val realPiece = snapshot[sq]
            when {
                realPiece != null && realPiece.color == aiColor -> realPiece
                sq in visibleNow -> realPiece
                rememberedEnemies.containsKey(sq) -> rememberedEnemies[sq]!!.piece
                else -> null
            }
        }
        val beliefSnapshot = snapshot.copy(cells = beliefCells)

        // Filter moves ordered by tactical promise
        val scoredMoves = legalMoves.map { move ->
            val immediateCapture = snapshot[move.to]
            val afterRealVis = ChessEngine.applyMoveInternal(snapshot, move)
            val newVisionCount = ChessEngine.computeVisibleSquares(afterRealVis, aiColor).size
            val explorationBonus = (newVisionCount - visibleNow.size) * 4

            val score = when (difficulty) {
                AiDifficulty.SCOUT -> {
                    val capScore = (immediateCapture?.type?.materialValue ?: 0) * 1.1
                    val posScore = positionalScore(beliefSnapshot, move, aiColor)
                    val dangerPenalty = if (ChessEngine.isSquareAttacked(beliefSnapshot.copy(cells = beliefCells), move.to, aiColor.opposite())) {
                        (snapshot[move.from]?.type?.materialValue ?: 0) * 0.45
                    } else 0.0
                    capScore + posScore + explorationBonus + random.nextInt(-110, 110) - dangerPenalty
                }
                AiDifficulty.TACTICIAN -> {
                    val nextBelief = ChessEngine.applyMoveInternal(beliefSnapshot, move)
                    val minimax = alphaBeta(nextBelief, depth = 1, alpha = -999999, beta = 999999, maximizingFor = aiColor, strictDarkRules = strictDarkRules)
                    minimax.toDouble() + explorationBonus * 1.2 + random.nextInt(-22, 22)
                }
                AiDifficulty.MASTER -> {
                    val nextBelief = ChessEngine.applyMoveInternal(beliefSnapshot, move)
                    val minimax = alphaBeta(nextBelief, depth = 2, alpha = -999999, beta = 999999, maximizingFor = aiColor, strictDarkRules = strictDarkRules)
                    minimax.toDouble() + explorationBonus * 1.5 + random.nextInt(-8, 8)
                }
            }
            move to score
        }

        return scoredMoves.maxByOrNull { it.second }?.first
    }

    private fun alphaBeta(
        snapshot: BoardSnapshot,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingFor: PieceColor,
        strictDarkRules: Boolean,
    ): Int {
        if (depth == 0) return evaluateBoard(snapshot, maximizingFor)

        val moves = ChessEngine.generateLegalMoves(snapshot, snapshot.sideToMove, strictDarkRules)
        if (moves.isEmpty()) return evaluateBoard(snapshot, maximizingFor)

        // Prioritize captures and promotions for sharper pruning
        val ordered = moves.sortedByDescending { move ->
            val cap = snapshot[move.to]?.type?.materialValue ?: 0
            val promo = move.promotion?.materialValue ?: 0
            cap * 10 + promo
        }.take(24)

        var a = alpha
        var b = beta
        val isMax = snapshot.sideToMove == maximizingFor

        if (isMax) {
            var best = -999999
            for (move in ordered) {
                val captured = snapshot[move.to]
                if (captured?.type == PieceType.KING) return 500000 + depth * 100
                val next = ChessEngine.applyMoveInternal(snapshot, move)
                val valScore = alphaBeta(next, depth - 1, a, b, maximizingFor, strictDarkRules)
                if (valScore > best) best = valScore
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = 999999
            for (move in ordered) {
                val captured = snapshot[move.to]
                if (captured?.type == PieceType.KING) return -500000 - depth * 100
                val next = ChessEngine.applyMoveInternal(snapshot, move)
                val valScore = alphaBeta(next, depth - 1, a, b, maximizingFor, strictDarkRules)
                if (valScore < best) best = valScore
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    private fun evaluateBoard(snapshot: BoardSnapshot, perspective: PieceColor): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = snapshot[r, c] ?: continue
                val tableIdx = if (p.color == PieceColor.WHITE) r * 8 + c else (7 - r) * 8 + c
                val pst = when (p.type) {
                    PieceType.PAWN -> PAWN_TABLE[tableIdx]
                    PieceType.KNIGHT -> KNIGHT_TABLE[tableIdx]
                    PieceType.BISHOP -> BISHOP_TABLE[tableIdx]
                    PieceType.ROOK -> ROOK_TABLE[tableIdx]
                    PieceType.KING -> KING_TABLE[tableIdx]
                    PieceType.QUEEN -> (BISHOP_TABLE[tableIdx] + ROOK_TABLE[tableIdx]) / 2
                }
                val total = p.type.materialValue + pst
                if (p.color == perspective) score += total else score -= total
            }
        }
        return score
    }

    private fun positionalScore(snapshot: BoardSnapshot, move: Move, color: PieceColor): Int {
        val piece = snapshot[move.from] ?: return 0
        val idxFrom = if (color == PieceColor.WHITE) move.from.row * 8 + move.from.col else (7 - move.from.row) * 8 + move.from.col
        val idxTo = if (color == PieceColor.WHITE) move.to.row * 8 + move.to.col else (7 - move.to.row) * 8 + move.to.col
        val table = when (piece.type) {
            PieceType.PAWN -> PAWN_TABLE
            PieceType.KNIGHT -> KNIGHT_TABLE
            PieceType.BISHOP -> BISHOP_TABLE
            PieceType.ROOK -> ROOK_TABLE
            PieceType.KING -> KING_TABLE
            PieceType.QUEEN -> BISHOP_TABLE
        }
        return table[idxTo] - table[idxFrom]
    }
}
