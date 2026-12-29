package com.example.game

import androidx.compose.runtime.Immutable

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE

    val displayName: String
        get() = if (this == WHITE) "White" else "Black"
}

enum class PieceType(
    val materialValue: Int,
    val letter: String,
    val displayName: String,
) {
    KING(10000, "K", "King"),
    QUEEN(900, "Q", "Queen"),
    ROOK(500, "R", "Rook"),
    BISHOP(330, "B", "Bishop"),
    KNIGHT(320, "N", "Knight"),
    PAWN(100, "", "Pawn");

    companion object {
        val promotionOptions = listOf(QUEEN, ROOK, BISHOP, KNIGHT)
    }
}

@Immutable
data class Piece(
    val color: PieceColor,
    val type: PieceType,
    val hasMoved: Boolean = false,
)

@Immutable
data class Square(
    val row: Int, // 0 = rank 8, 7 = rank 1
    val col: Int, // 0 = file a, 7 = file h
) {
    val isValid: Boolean
        get() = row in 0..7 && col in 0..7

    val isLight: Boolean
        get() = (row + col) % 2 == 0

    val fileChar: Char
        get() = ('a' + col)

    val rankNum: Int
        get() = 8 - row

    val algebraic: String
        get() = "$fileChar$rankNum"

    companion object {
        fun fromAlgebraic(notation: String): Square {
            require(notation.length == 2)
            val col = notation[0] - 'a'
            val row = 8 - (notation[1] - '0')
            return Square(row, col)
        }
    }
}

@Immutable
data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false,
) {
    val uci: String
        get() = from.algebraic + to.algebraic + (promotion?.letter?.lowercase() ?: "")
}

@Immutable
data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
)

/**
 * Immutable 64-square board snapshot (row-major 0..63).
 */
@Immutable
data class BoardSnapshot(
    val cells: List<Piece?>,
    val sideToMove: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val lastMove: Move? = null,
) {
    operator fun get(square: Square): Piece? =
        if (square.isValid) cells[square.row * 8 + square.col] else null

    operator fun get(row: Int, col: Int): Piece? =
        if (row in 0..7 && col in 0..7) cells[row * 8 + col] else null

    fun findKing(color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = cells[r * 8 + c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun countPieces(color: PieceColor): Int = cells.count { it?.color == color }
}

enum class GameMode {
    VS_AI,
    PASS_AND_PLAY,
}

enum class AiDifficulty(val label: String, val subtitle: String) {
    SCOUT("Scout", "Curious & forgiving"),
    TACTICIAN("Tactician", "Balanced ambushes"),
    MASTER("Master", "Sharp fog calculation"),
}

enum class SideChoice(val label: String) {
    WHITE("White"),
    BLACK("Black"),
    RANDOM("Random"),
}

enum class TimeControl(val label: String, val initialSeconds: Int?) {
    UNTIMED("Untimed", null),
    BLITZ_5("5 min", 300),
    RAPID_10("10 min", 600),
}

@Immutable
data class GameConfig(
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: AiDifficulty = AiDifficulty.TACTICIAN,
    val sideChoice: SideChoice = SideChoice.WHITE,
    val timeControl: TimeControl = TimeControl.UNTIMED,
    val strictDarkRules: Boolean = true,
    val memoryGhosts: Boolean = false,
)

sealed interface GameOutcome {
    data object Ongoing : GameOutcome
    data class Victory(val winner: PieceColor, val reason: String) : GameOutcome
    data class Draw(val reason: String) : GameOutcome
}

@Immutable
data class MoveRecord(
    val plyIndex: Int, // 1-based ply count
    val moveNumber: Int,
    val side: PieceColor,
    val move: Move,
    val san: String,
    val capturedPiece: Piece?,
    val snapshotAfter: BoardSnapshot,
    val visibleToWhiteAfter: Set<Square>,
    val visibleToBlackAfter: Set<Square>,
    val wasVisibleToWhiteAtOrigin: Boolean,
    val wasVisibleToBlackAtOrigin: Boolean,
) {
    fun displayNotationFor(viewer: PieceColor, revealAll: Boolean): String {
        if (revealAll || side == viewer) return san
        val originVisible = if (viewer == PieceColor.WHITE) wasVisibleToWhiteAtOrigin else wasVisibleToBlackAtOrigin
        val destVisible = if (viewer == PieceColor.WHITE) {
            move.to in visibleToWhiteAfter
        } else {
            move.to in visibleToBlackAfter
        }
        return when {
            capturedPiece != null && capturedPiece.color == viewer -> "Ambush ×${move.to.algebraic}"
            originVisible && destVisible -> san
            destVisible -> "???→${move.to.algebraic}"
            else -> "???"
        }
    }
}

@Immutable
data class LastSeenGhost(
    val square: Square,
    val piece: Piece,
    val turnsAgo: Int,
)

@Immutable
data class AmbushAlert(
    val square: Square,
    val capturedType: PieceType,
    val victimColor: PieceColor,
    val id: Long,
)
