package logic;

import model.Board;
import model.Move;
import model.Piece;
import model.PieceType;

public final class RuleChecker {
    private RuleChecker() {}

    public static boolean isLegalMove(Move move, Board board, int color) {
        if (kingLeftInCheck(move, board, color)) {
            return false;
        }

        return true;
    }

    private static boolean kingLeftInCheck(Move move, Board board, int color) {
        board.applyMove(move);

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece == null) {
                    continue;
                }

                if (piece.getType() == PieceType.KING && piece.getColor() == color) {
                    if (kingCheckHelper(board, i, j, color)) {
                        board.undoMove(move);
                        return true;
                    }
                }
            }
        }

        board.undoMove(move);

        return false;
    }

    public static boolean kingIsInCheck(Board board, int color) {
        int[] coords = findKing(board, color);
        return kingCheckHelper(board, coords[0], coords[1], color);
    }


    private static boolean kingCheckHelper(Board board, int row, int col, int color) {
        int[][] rookOffsets = PieceType.ROOK.getOffset();
        int[][] bishopOffsets = PieceType.BISHOP.getOffset();
        int[][] knightOffsets = PieceType.KNIGHT.getOffset();
        int[][] kingOffsets = PieceType.KING.getOffset();
        int[][] pawnOffsets = PieceType.PAWN.getOffset();

        if (moveKingCheckSliding(board, PieceType.ROOK, PieceType.QUEEN, rookOffsets, row, col, color)) {
            return true;
        }

        if (moveKingCheckSliding(board, PieceType.BISHOP, PieceType.QUEEN, bishopOffsets, row, col, color)) {
            return true;
        }

        if (moveKingCheckNonSliding(board, PieceType.KNIGHT, knightOffsets, row, col, color)) {
            return true;
        }

        if (moveKingCheckNonSliding(board, PieceType.KING, kingOffsets, row, col, color)) {
            return true;
        }

        if (moveKingCheckNonSliding(board, PieceType.PAWN, pawnOffsets, row, col, color)) {
            return true;
        }

        return false;
    }

    private static boolean moveKingCheckNonSliding(Board board,
                                                   PieceType attacker,
                                                   int[][] offsets,
                                                   int row,
                                                   int col,
                                                   int color) {


        if (attacker == PieceType.PAWN) {
            for (int[] dir : offsets) {
                if (dir[1] == 0) {
                    continue;
                }

                int tempRow = row + dir[0] * color;
                int tempCol = col + dir[1] * color;

                boolean inBound = (tempRow >= 0 && tempRow < 8) && (tempCol >= 0 && tempCol < 8);
                Piece piece = inBound ? board.getPieceAt(tempRow, tempCol) : null;

                if (inBound && piece != null && piece.getType() == attacker && piece.getColor() != color) {
                    return true;
                }
            }

            return false;
        }

        for (int[] dir : offsets) {
            int tempRow = row + dir[0];
            int tempCol = col + dir[1];

            boolean inBound = (tempRow >= 0 && tempRow < 8) && (tempCol >= 0 && tempCol < 8);
            Piece piece = inBound ? board.getPieceAt(tempRow, tempCol) : null;

            if (piece != null && piece.getType() == attacker && piece.getColor() != color) {
                return true;
            }
        }

        return false;
    }

    private static int[] findKing(Board board, int color) {
        int[] kingPos = {-1, -1};

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == color) {
                    kingPos[0] = i;
                    kingPos[1] = j;
                    return kingPos;
                }
            }
        }

        throw new RuntimeException("KING NOT FOUND");
    }

    private static boolean moveKingCheckSliding(Board board,
                                         PieceType attackerOne,
                                         PieceType  attackerTwo,
                                         int[][] offsets,
                                         int row,
                                         int col,
                                         int colorEngine) {

        for (int[] dir : offsets) {
            int tempRow = row;
            int tempCol = col;

            tempRow += dir[0];
            tempCol += dir[1];

            while ((tempRow >= 0 && tempRow < 8) && (tempCol >= 0 && tempCol < 8)) {
                Piece piece = board.getPieceAt(tempRow, tempCol);

                if (piece != null) {
                    if (piece.getColor() != colorEngine &&
                        (piece.getType() == attackerOne || piece.getType() == attackerTwo)) {
                        return true;
                    }

                    break;
                }

                tempRow += dir[0];
                tempCol += dir[1];
            }
        }

        return false;
    }
}
