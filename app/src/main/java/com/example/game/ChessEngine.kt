package com.example.game

object ChessEngine {

    private val KNIGHT_OFFSETS = listOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1,
    )

    private val BISHOP_DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val ROOK_DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val QUEEN_DIRS = BISHOP_DIRS + ROOK_DIRS

    fun initialSnapshot(): BoardSnapshot {
        val cells = MutableList<Piece?>(64) { null }
        val backRank = listOf(
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK,
        )
        for (c in 0..7) {
            cells[0 * 8 + c] = Piece(PieceColor.BLACK, backRank[c])
            cells[1 * 8 + c] = Piece(PieceColor.BLACK, PieceType.PAWN)
            cells[6 * 8 + c] = Piece(PieceColor.WHITE, PieceType.PAWN)
            cells[7 * 8 + c] = Piece(PieceColor.WHITE, backRank[c])
        }
        return BoardSnapshot(cells = cells, sideToMove = PieceColor.WHITE)
    }

    /**
     * Generates all pseudo-legal moves for [color]. Does not reject moves leaving king in check.
     */
    fun generatePseudoLegalMoves(snapshot: BoardSnapshot, color: PieceColor): List<Move> {
        val moves = ArrayList<Move>(40)
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = snapshot[r, c] ?: continue
                if (piece.color != color) continue
                val from = Square(r, c)
                when (piece.type) {
                    PieceType.PAWN -> addPawnMoves(snapshot, from, color, moves)
                    PieceType.KNIGHT -> addJumpMoves(snapshot, from, color, KNIGHT_OFFSETS, moves)
                    PieceType.BISHOP -> addSlidingMoves(snapshot, from, color, BISHOP_DIRS, moves)
                    PieceType.ROOK -> addSlidingMoves(snapshot, from, color, ROOK_DIRS, moves)
                    PieceType.QUEEN -> addSlidingMoves(snapshot, from, color, QUEEN_DIRS, moves)
                    PieceType.KING -> addKingMoves(snapshot, from, color, moves)
                }
            }
        }
        return moves
    }

    /**
     * Generates legal moves according to [strictDarkRules].
     * - Under Dark Rules (`true`): all pseudo-legal moves are legal (no check warning; king capture wins).
     * - Under Standard Rules (`false`): filters out moves that leave [color]'s king in check, and enforces castling safety.
     */
    fun generateLegalMoves(
        snapshot: BoardSnapshot,
        color: PieceColor = snapshot.sideToMove,
        strictDarkRules: Boolean = true,
    ): List<Move> {
        val pseudo = generatePseudoLegalMoves(snapshot, color)
        if (strictDarkRules) return pseudo

        return pseudo.filter { move ->
            if (move.isCastleKingSide || move.isCastleQueenSide) {
                val kingRow = if (color == PieceColor.WHITE) 7 else 0
                if (isSquareAttacked(snapshot, Square(kingRow, 4), color.opposite())) return@filter false
                val transitCol = if (move.isCastleKingSide) 5 else 3
                if (isSquareAttacked(snapshot, Square(kingRow, transitCol), color.opposite())) return@filter false
            }
            val next = applyMoveInternal(snapshot, move)
            !isInCheck(next, color)
        }
    }

    fun legalMovesFrom(
        snapshot: BoardSnapshot,
        from: Square,
        strictDarkRules: Boolean = true,
    ): List<Move> {
        val piece = snapshot[from] ?: return emptyList()
        if (piece.color != snapshot.sideToMove) return emptyList()
        return generateLegalMoves(snapshot, piece.color, strictDarkRules).filter { it.from == from }
    }

    /**
     * Authentic Fog of War visibility for [viewer]:
     * Every square occupied by [viewer]'s pieces AND every square reachable via pseudo-legal moves
     * (note: pawns only see forward squares if empty and diagonal squares if occupied by an enemy piece
     * or valid en passant target — matching Chess.com Fog of War rules).
     */
    fun computeVisibleSquares(snapshot: BoardSnapshot, viewer: PieceColor): Set<Square> {
        val visible = HashSet<Square>(40)
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = snapshot[r, c] ?: continue
                if (piece.color == viewer) {
                    visible.add(Square(r, c))
                }
            }
        }
        val moves = generatePseudoLegalMoves(snapshot, viewer)
        for (move in moves) {
            visible.add(move.to)
            if (move.isCastleKingSide) {
                visible.add(Square(move.from.row, 5))
                visible.add(Square(move.from.row, 6))
            } else if (move.isCastleQueenSide) {
                visible.add(Square(move.from.row, 3))
                visible.add(Square(move.from.row, 2))
            }
        }
        return visible
    }

    fun isInCheck(snapshot: BoardSnapshot, color: PieceColor): Boolean {
        val kingSq = snapshot.findKing(color) ?: return false
        return isSquareAttacked(snapshot, kingSq, color.opposite())
    }

    fun isSquareAttacked(snapshot: BoardSnapshot, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnDir = if (byColor == PieceColor.WHITE) 1 else -1 // attack comes FROM row + pawnDir
        val pawnRow = target.row + pawnDir
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val pc = target.col + dc
                if (pc in 0..7) {
                    val p = snapshot[pawnRow, pc]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }
        // Knight attacks
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val sq = Square(target.row + dr, target.col + dc)
            if (sq.isValid) {
                val p = snapshot[sq]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }
        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val sq = Square(target.row + dr, target.col + dc)
                if (sq.isValid) {
                    val p = snapshot[sq]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }
        // Sliding attacks: diagonals (B/Q)
        for ((dr, dc) in BISHOP_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = snapshot[r, c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }
        // Sliding attacks: orthogonal (R/Q)
        for ((dr, dc) in ROOK_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = snapshot[r, c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }
        return false
    }

    fun applyMove(
        snapshot: BoardSnapshot,
        move: Move,
        plyIndex: Int,
        strictDarkRules: Boolean = true,
    ): MoveRecord {
        val visibleWhiteBefore = computeVisibleSquares(snapshot, PieceColor.WHITE)
        val visibleBlackBefore = computeVisibleSquares(snapshot, PieceColor.BLACK)
        val movingPiece = snapshot[move.from] ?: error("No piece at ${move.from.algebraic}")
        val capturedPiece = if (move.isEnPassant) {
            snapshot[move.from.row, move.to.col]
        } else {
            snapshot[move.to]
        }

        val nextSnapshot = applyMoveInternal(snapshot, move)
        val san = buildSan(snapshot, nextSnapshot, move, movingPiece, capturedPiece, strictDarkRules)
        val visibleWhiteAfter = computeVisibleSquares(nextSnapshot, PieceColor.WHITE)
        val visibleBlackAfter = computeVisibleSquares(nextSnapshot, PieceColor.BLACK)

        return MoveRecord(
            plyIndex = plyIndex,
            moveNumber = snapshot.fullMoveNumber,
            side = snapshot.sideToMove,
            move = move,
            san = san,
            capturedPiece = capturedPiece,
            snapshotAfter = nextSnapshot,
            visibleToWhiteAfter = visibleWhiteAfter,
            visibleToBlackAfter = visibleBlackAfter,
            wasVisibleToWhiteAtOrigin = move.from in visibleWhiteBefore,
            wasVisibleToBlackAtOrigin = move.from in visibleBlackBefore,
        )
    }

    fun applyMoveInternal(snapshot: BoardSnapshot, move: Move): BoardSnapshot {
        val cells = snapshot.cells.toMutableList()
        val piece = cells[move.from.row * 8 + move.from.col] ?: return snapshot
        val targetBefore = cells[move.to.row * 8 + move.to.col]
        val isCapture = targetBefore != null || move.isEnPassant

        // Clear source
        cells[move.from.row * 8 + move.from.col] = null

        // En passant capture
        if (move.isEnPassant) {
            cells[move.from.row * 8 + move.to.col] = null
        }

        // Place piece (or promoted piece)
        val placedType = move.promotion ?: piece.type
        cells[move.to.row * 8 + move.to.col] = Piece(piece.color, placedType, hasMoved = true)

        // Castling rook move
        if (move.isCastleKingSide) {
            val row = move.from.row
            val rook = cells[row * 8 + 7]
            cells[row * 8 + 7] = null
            if (rook != null) {
                cells[row * 8 + 5] = rook.copy(hasMoved = true)
            }
        } else if (move.isCastleQueenSide) {
            val row = move.from.row
            val rook = cells[row * 8 + 0]
            cells[row * 8 + 0] = null
            if (rook != null) {
                cells[row * 8 + 3] = rook.copy(hasMoved = true)
            }
        }

        // Update castling rights
        var cRights = snapshot.castling
        if (piece.type == PieceType.KING) {
            cRights = if (piece.color == PieceColor.WHITE) {
                cRights.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                cRights.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) cRights = cRights.copy(whiteQueenSide = false)
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) cRights = cRights.copy(whiteKingSide = false)
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) cRights = cRights.copy(blackQueenSide = false)
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) cRights = cRights.copy(blackKingSide = false)

        // Update en passant target
        val newEp = if (piece.type == PieceType.PAWN && kotlin.math.abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val nextHalfClock = if (piece.type == PieceType.PAWN || isCapture) 0 else snapshot.halfMoveClock + 1
        val nextFullMove = if (snapshot.sideToMove == PieceColor.BLACK) snapshot.fullMoveNumber + 1 else snapshot.fullMoveNumber

        return BoardSnapshot(
            cells = cells,
            sideToMove = snapshot.sideToMove.opposite(),
            castling = cRights,
            enPassantTarget = newEp,
            halfMoveClock = nextHalfClock,
            fullMoveNumber = nextFullMove,
            lastMove = move,
        )
    }

    fun evaluateOutcome(snapshot: BoardSnapshot, strictDarkRules: Boolean): GameOutcome {
        val whiteKing = snapshot.findKing(PieceColor.WHITE)
        val blackKing = snapshot.findKing(PieceColor.BLACK)
        if (whiteKing == null) {
            return GameOutcome.Victory(PieceColor.BLACK, "White's King fell in the mist")
        }
        if (blackKing == null) {
            return GameOutcome.Victory(PieceColor.WHITE, "Black's King fell in the mist")
        }
        if (snapshot.halfMoveClock >= 100) {
            return GameOutcome.Draw("50-move fog stalemate")
        }

        val legalMoves = generateLegalMoves(snapshot, snapshot.sideToMove, strictDarkRules)
        if (legalMoves.isEmpty()) {
            return if (!strictDarkRules && isInCheck(snapshot, snapshot.sideToMove)) {
                GameOutcome.Victory(
                    snapshot.sideToMove.opposite(),
                    "Checkmate!",
                )
            } else {
                GameOutcome.Draw("Stalemate")
            }
        }

        // Insufficient material (only two kings)
        val nonKingCount = snapshot.cells.count { it != null && it.type != PieceType.KING }
        if (nonKingCount == 0) {
            return GameOutcome.Draw("Only Kings remain in the fog")
        }

        return GameOutcome.Ongoing
    }

    private fun buildSan(
        before: BoardSnapshot,
        after: BoardSnapshot,
        move: Move,
        piece: Piece,
        captured: Piece?,
        strictDarkRules: Boolean,
    ): String {
        if (move.isCastleKingSide) return "O-O"
        if (move.isCastleQueenSide) return "O-O-O"
        val sb = StringBuilder()
        if (piece.type != PieceType.PAWN) {
            sb.append(piece.type.letter)
            // Disambiguate if another same-type piece can reach move.to
            val rivals = generatePseudoLegalMoves(before, piece.color).filter {
                it.to == move.to && it.from != move.from && before[it.from]?.type == piece.type
            }
            if (rivals.isNotEmpty()) {
                val sameFile = rivals.any { it.from.col == move.from.col }
                val sameRank = rivals.any { it.from.row == move.from.row }
                if (!sameFile) {
                    sb.append(move.from.fileChar)
                } else if (!sameRank) {
                    sb.append(move.from.rankNum)
                } else {
                    sb.append(move.from.algebraic)
                }
            }
        } else if (captured != null) {
            sb.append(move.from.fileChar)
        }
        if (captured != null) sb.append('×')
        sb.append(move.to.algebraic)
        if (move.promotion != null) {
            sb.append('=').append(move.promotion.letter)
        }
        if (captured?.type == PieceType.KING) {
            sb.append('#')
        } else if (!strictDarkRules && isInCheck(after, after.sideToMove)) {
            val nextLegal = generateLegalMoves(after, after.sideToMove, false)
            sb.append(if (nextLegal.isEmpty()) '#' else '+')
        }
        return sb.toString()
    }

    private fun addPawnMoves(
        snapshot: BoardSnapshot,
        from: Square,
        color: PieceColor,
        out: MutableList<Move>,
    ) {
        val dir = if (color == PieceColor.WHITE) -1 else 1
        val startRow = if (color == PieceColor.WHITE) 6 else 1
        val promoteRow = if (color == PieceColor.WHITE) 0 else 7

        // Forward 1
        val one = Square(from.row + dir, from.col)
        if (one.isValid && snapshot[one] == null) {
            addPawnMoveWithPromotion(from, one, promoteRow, out)
            // Forward 2
            val two = Square(from.row + 2 * dir, from.col)
            if (from.row == startRow && two.isValid && snapshot[two] == null) {
                out.add(Move(from, two))
            }
        }
        // Diagonal captures & en passant
        for (dc in listOf(-1, 1)) {
            val target = Square(from.row + dir, from.col + dc)
            if (!target.isValid) continue
            val occupant = snapshot[target]
            if (occupant != null && occupant.color != color) {
                addPawnMoveWithPromotion(from, target, promoteRow, out)
            } else if (snapshot.enPassantTarget == target) {
                out.add(Move(from, target, isEnPassant = true))
            }
        }
    }

    private fun addPawnMoveWithPromotion(
        from: Square,
        to: Square,
        promoteRow: Int,
        out: MutableList<Move>,
    ) {
        if (to.row == promoteRow) {
            for (promo in PieceType.promotionOptions) {
                out.add(Move(from, to, promotion = promo))
            }
        } else {
            out.add(Move(from, to))
        }
    }

    private fun addJumpMoves(
        snapshot: BoardSnapshot,
        from: Square,
        color: PieceColor,
        offsets: List<Pair<Int, Int>>,
        out: MutableList<Move>,
    ) {
        for ((dr, dc) in offsets) {
            val to = Square(from.row + dr, from.col + dc)
            if (!to.isValid) continue
            val occupant = snapshot[to]
            if (occupant == null || occupant.color != color) {
                out.add(Move(from, to))
            }
        }
    }

    private fun addSlidingMoves(
        snapshot: BoardSnapshot,
        from: Square,
        color: PieceColor,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<Move>,
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val occupant = snapshot[r, c]
                if (occupant == null) {
                    out.add(Move(from, Square(r, c)))
                } else {
                    if (occupant.color != color) {
                        out.add(Move(from, Square(r, c)))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    private fun addKingMoves(
        snapshot: BoardSnapshot,
        from: Square,
        color: PieceColor,
        out: MutableList<Move>,
    ) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val to = Square(from.row + dr, from.col + dc)
                if (!to.isValid) continue
                val occupant = snapshot[to]
                if (occupant == null || occupant.color != color) {
                    out.add(Move(from, to))
                }
            }
        }
        // Castling
        val homeRow = if (color == PieceColor.WHITE) 7 else 0
        if (from.row == homeRow && from.col == 4) {
            val canKingSide = if (color == PieceColor.WHITE) snapshot.castling.whiteKingSide else snapshot.castling.blackKingSide
            val canQueenSide = if (color == PieceColor.WHITE) snapshot.castling.whiteQueenSide else snapshot.castling.blackQueenSide
            val ksRook = snapshot[homeRow, 7]
            if (canKingSide &&
                ksRook != null && ksRook.color == color && ksRook.type == PieceType.ROOK &&
                snapshot[homeRow, 5] == null && snapshot[homeRow, 6] == null
            ) {
                out.add(Move(from, Square(homeRow, 6), isCastleKingSide = true))
            }
            val qsRook = snapshot[homeRow, 0]
            if (canQueenSide &&
                qsRook != null && qsRook.color == color && qsRook.type == PieceType.ROOK &&
                snapshot[homeRow, 3] == null && snapshot[homeRow, 2] == null && snapshot[homeRow, 1] == null
            ) {
                out.add(Move(from, Square(homeRow, 2), isCastleQueenSide = true))
            }
        }
    }
}
