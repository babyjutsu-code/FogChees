package com.example

import com.example.game.AiDifficulty
import com.example.game.BoardSnapshot
import com.example.game.CastlingRights
import com.example.game.ChessEngine
import com.example.game.FogAiEngine
import com.example.game.GameOutcome
import com.example.game.Move
import com.example.game.Piece
import com.example.game.PieceColor
import com.example.game.PieceType
import com.example.game.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FogChessEngineTest {

    @Test
    fun initialPosition_whiteSeesRanks1To4InFrontOfPawnsAndKnights() {
        val board = ChessEngine.initialSnapshot()
        val visible = ChessEngine.computeVisibleSquares(board, PieceColor.WHITE)

        // All 16 white pieces visible
        assertTrue(Square.fromAlgebraic("e1") in visible)
        assertTrue(Square.fromAlgebraic("a2") in visible)
        // Rank 3 & 4 empty squares ahead of pawns visible
        assertTrue(Square.fromAlgebraic("e3") in visible)
        assertTrue(Square.fromAlgebraic("e4") in visible)
        // Black pieces deep in fog are NOT visible
        assertFalse(Square.fromAlgebraic("e8") in visible)
        assertFalse(Square.fromAlgebraic("d7") in visible)
        assertEquals(32, visible.size) // ranks 1..4 completely visible at start
    }

    @Test
    fun pawnDiagonal_hiddenWhenEmpty_visibleWhenEnemyWaits() {
        val emptyCells = MutableList<Piece?>(64) { null }
        emptyCells[Square.fromAlgebraic("e4").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.PAWN)
        emptyCells[Square.fromAlgebraic("e1").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.KING)
        val boardNoEnemy = BoardSnapshot(cells = emptyCells)
        val visNoEnemy = ChessEngine.computeVisibleSquares(boardNoEnemy, PieceColor.WHITE)
        assertFalse(Square.fromAlgebraic("d5") in visNoEnemy)
        assertTrue(Square.fromAlgebraic("e5") in visNoEnemy)

        val cellsWithEnemy = emptyCells.toMutableList()
        cellsWithEnemy[Square.fromAlgebraic("d5").let { it.row * 8 + it.col }] = Piece(PieceColor.BLACK, PieceType.PAWN)
        val boardWithEnemy = BoardSnapshot(cells = cellsWithEnemy)
        val visWithEnemy = ChessEngine.computeVisibleSquares(boardWithEnemy, PieceColor.WHITE)
        assertTrue(Square.fromAlgebraic("d5") in visWithEnemy)
    }

    @Test
    fun darkRules_kingCaptureEndsGameImmediately() {
        val cells = MutableList<Piece?>(64) { null }
        cells[Square.fromAlgebraic("e1").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.KING)
        cells[Square.fromAlgebraic("e4").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.ROOK)
        cells[Square.fromAlgebraic("e8").let { it.row * 8 + it.col }] = Piece(PieceColor.BLACK, PieceType.KING)
        val board = BoardSnapshot(cells = cells, sideToMove = PieceColor.WHITE)

        val captureKing = Move(Square.fromAlgebraic("e4"), Square.fromAlgebraic("e8"))
        val record = ChessEngine.applyMove(board, captureKing, plyIndex = 1, strictDarkRules = true)
        val outcome = ChessEngine.evaluateOutcome(record.snapshotAfter, strictDarkRules = true)

        assertTrue(outcome is GameOutcome.Victory)
        assertEquals(PieceColor.WHITE, (outcome as GameOutcome.Victory).winner)
    }

    @Test
    fun maskedNotation_hidesUnseenOpponentMove() {
        val board = ChessEngine.initialSnapshot()
        val afterWhite = ChessEngine.applyMove(
            board,
            Move(Square.fromAlgebraic("a2"), Square.fromAlgebraic("a3")),
            plyIndex = 1,
            strictDarkRules = true,
        ).snapshotAfter
        val blackMove = ChessEngine.applyMove(
            afterWhite,
            Move(Square.fromAlgebraic("h7"), Square.fromAlgebraic("h6")),
            plyIndex = 2,
            strictDarkRules = true,
        )

        assertEquals("???", blackMove.displayNotationFor(PieceColor.WHITE, revealAll = false))
        assertEquals("h6", blackMove.displayNotationFor(PieceColor.WHITE, revealAll = true))
        assertEquals("h6", blackMove.displayNotationFor(PieceColor.BLACK, revealAll = false))
    }

    @Test
    fun castlingMovesRookAndKingProperly() {
        val cells = MutableList<Piece?>(64) { null }
        cells[Square.fromAlgebraic("e1").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.KING)
        cells[Square.fromAlgebraic("h1").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.ROOK)
        cells[Square.fromAlgebraic("e8").let { it.row * 8 + it.col }] = Piece(PieceColor.BLACK, PieceType.KING)
        val board = BoardSnapshot(
            cells = cells,
            sideToMove = PieceColor.WHITE,
            castling = CastlingRights(whiteKingSide = true, whiteQueenSide = false, blackKingSide = false, blackQueenSide = false),
        )
        val castle = ChessEngine.legalMovesFrom(board, Square.fromAlgebraic("e1"), strictDarkRules = true)
            .firstOrNull { it.isCastleKingSide }
        assertNotNull(castle)
        val after = ChessEngine.applyMoveInternal(board, castle!!)
        assertEquals(PieceType.KING, after[Square.fromAlgebraic("g1")]?.type)
        assertEquals(PieceType.ROOK, after[Square.fromAlgebraic("f1")]?.type)
    }

    @Test
    fun fogAi_alwaysReturnsLegalMoveAndCapturesVisibleKing() {
        val cells = MutableList<Piece?>(64) { null }
        cells[Square.fromAlgebraic("e1").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.KING)
        cells[Square.fromAlgebraic("e8").let { it.row * 8 + it.col }] = Piece(PieceColor.BLACK, PieceType.KING)
        cells[Square.fromAlgebraic("d7").let { it.row * 8 + it.col }] = Piece(PieceColor.BLACK, PieceType.QUEEN)
        val board = BoardSnapshot(cells = cells, sideToMove = PieceColor.BLACK)

        val normalMove = FogAiEngine.chooseMove(board, AiDifficulty.SCOUT, strictDarkRules = true)
        assertNotNull(normalMove)

        // Move white king directly in front of black queen
        val exposedCells = cells.toMutableList()
        exposedCells[Square.fromAlgebraic("e1").let { it.row * 8 + it.col }] = null
        exposedCells[Square.fromAlgebraic("d2").let { it.row * 8 + it.col }] = Piece(PieceColor.WHITE, PieceType.KING)
        val exposedBoard = BoardSnapshot(cells = exposedCells, sideToMove = PieceColor.BLACK)
        val killShot = FogAiEngine.chooseMove(exposedBoard, AiDifficulty.TACTICIAN, strictDarkRules = true)
        assertNotNull(killShot)
        assertEquals(Square.fromAlgebraic("d2"), killShot!!.to)
    }
}
