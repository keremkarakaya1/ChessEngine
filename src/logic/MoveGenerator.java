package logic;

import model.Board;
import model.Move;
import model.Piece;
import model.PieceType;

import java.util.ArrayList;
import java.util.List;

public final class MoveGenerator  {
    private MoveGenerator() {}

    public static List<Move> generateMoves(Board board, int color) {
        List<Move> list = new ArrayList<>();
        generate(board, list, color);
        return list;
    }

    private static void generate(Board board, List<Move> list, int color) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece != null && piece.getColor() == color) {
                    int row = i;
                    int col = j;

                    if (piece.getType() == PieceType.PAWN) {
                        pawnMoveHandler(board, piece, list, row, col, color);
                        continue;
                    }

                    generateMovesOfPiece(board, piece, list, row, col, color);
                }
            }
        }

        generateCastleMoves(board, list, color);
    }

    private static void pawnMoveHandler(Board board, Piece piece, List<Move> list, int row, int col, int color) {
        Piece promotionPiece = color == 1 ? Piece.QUEEN_WHITE : Piece.QUEEN_BLACK;

        if (board.getPieceAt(row + color, col) == null) {
            list.add(new Move(new int[]{row, col},
                    new int[]{row + color, col},
                    piece,
                    null,
                    canPromote(row, color) ? promotionPiece : null,
                    false));


            if (pawnIsOnStartingSquare(row, color) && board.getPieceAt(row + color * 2, col) == null) {
                list.add(new Move(new int[]{row, col},
                        new int[]{row + color * 2, col},
                        piece,
                        null,
                        null,
                        false));
            }
        }



        pawnCaptureMove(board, list, piece, row, col, -1, color);
        pawnCaptureMove(board, list, piece, row, col, +1, color);
    }

    private static boolean canPromote(int row, int color) {
        if (color == 1) {
            return row == 6;
        } else {
            return row == 1;
        }
    }

    private static void generateCastleMoves(Board board, List<Move> list, int color) {
        if (RuleChecker.kingIsInCheck(board, color)) {
            return;
        }

        int indexKing = 4;
        int row = color == 1 ? 0 : 7;

        boolean canCastleKingSide = true;
        boolean canCastleQueenSide = true;

        if (board.canCastle(color, true)) {
            for (int i = indexKing + 1; i < 7; i++) {
                if (board.getPieceAt(row, i) != null) {
                    canCastleKingSide = false;
                    break;
                }
            }

        } else {
            canCastleKingSide = false;
        }

        Move castleMoveKingSide = new Move(
                new int[] {row, indexKing},
                new int[] {row, indexKing + 2},
                board.getPieceAt(row, indexKing),
                null,
                null,
                false);

        if (canCastleKingSide && (!RuleChecker.isLegalMove(new Move(
                new int[] {row, indexKing},
                new int[] {row, indexKing + 1},
                board.getPieceAt(row, indexKing),
                null,
                null,
                false), board, color) ||

                !RuleChecker.isLegalMove(castleMoveKingSide, board, color))) {

            canCastleKingSide = false;

        }


        if (board.canCastle(color, false)) {
            for (int i = indexKing - 1; i >= 1; i--) {
                if (board.getPieceAt(row, i) != null) {
                    canCastleQueenSide = false;
                    break;
                }
            }

        } else {
            canCastleQueenSide = false;
        }


        Move castleMoveQueenSide = new Move(
                new int[] {row, indexKing},
                new int[] {row, indexKing - 2},
                board.getPieceAt(row, indexKing),
                null,
                null,
                false);


        if (canCastleQueenSide && (!RuleChecker.isLegalMove(new Move(
                new int[] {row, indexKing},
                new int[] {row, indexKing - 1},
                board.getPieceAt(row, indexKing),
                null,
                null,
                false), board, color) ||

            !RuleChecker.isLegalMove(castleMoveQueenSide, board, color))) {

            canCastleQueenSide = false;

        }


        if (canCastleKingSide) {
            list.add(castleMoveKingSide);
        }

        if (canCastleQueenSide) {
            list.add(castleMoveQueenSide);
        }
    }

    private static void generateMovesOfPiece(Board board, Piece piece, List<Move> list, int row, int col, int color) {
        int[][] offsets = piece.getType().getOffset();

        if (piece.getType().canSlide()) {
            for (int[] offset : offsets) {
                int tempRow = row;
                int tempCol = col;

                tempRow += offset[0];
                tempCol += offset[1];

                while (positionInBounds(tempRow, tempCol)) {
                    Piece captured = board.getPieceAt(tempRow, tempCol);

                    if (captured != null && captured.getColor() == color) {
                        break;
                    }

                    list.add(new Move(
                            new int[] {row, col},
                            new int[] {tempRow, tempCol},
                            piece,
                            captured,
                            null,
                            false
                    ));

                    if (captured != null) {
                        break;
                    }

                    tempRow += offset[0];
                    tempCol += offset[1];
                }
            }

        } else {
            for (int[] offset : offsets) {
                int tempRow = row + offset[0];
                int tempCol = col + offset[1];

                if (!positionInBounds(tempRow, tempCol)) {
                    continue;
                }

                Piece pieceAtTarget = board.getPieceAt(tempRow, tempCol);

                if (pieceAtTarget == null || pieceAtTarget.getColor() != color) {
                    list.add(new Move(new int[] {row, col},
                                    new int[] {tempRow, tempCol},
                                    piece,
                                    pieceAtTarget,
                                    null,
                            false));
                }
            }
        }
    }

    private static boolean pawnIsOnStartingSquare(int row, int color) {
        if (color == 1) {
            return row == 1;
        } else {
            return row == 6;
        }
    }

    private static boolean positionInBounds(int row, int col) {
        return (row >= 0 && row < 8) && (col >= 0 && col < 8);
    }

    private static void pawnCaptureMove(Board board, List<Move> list, Piece piece, int row, int col, int side, int color) {
        Piece promotionPiece = color == 1 ? Piece.QUEEN_WHITE : Piece.QUEEN_BLACK;
        boolean inBounds = positionInBounds(row + color, col + side);
        Piece pieceAtTarget = inBounds ? board.getPieceAt(row + color, col + side) : null;

        if (inBounds && pieceAtTarget != null && pieceAtTarget.getColor() != color) {
            list.add(new Move(
                    new int[] {row, col},
                    new int[] {row + color, col + side},
                    piece,
                    pieceAtTarget,
                    canPromote(row, color) ? promotionPiece : null,
                    false
            ));
        }

        Move lastMove = board.getLastMove();

        if (lastMove != null && lastMove.getPiece().getType() == PieceType.PAWN) {
            int[] pre = lastMove.getPosBefore();
            int[] after = lastMove.getPosAfter();

            if (lastMove.getPiece().getColor() == color) {
                return;
            }

            if (Math.abs(after[0] - pre[0]) == 2 && row == after[0] && col + side == after[1]) {
                list.add(new Move(new int[] {row, col},
                                new int[] {row + color, after[1]},
                                piece,
                                board.getPieceAt(row, after[1]),
                                null,
                        true));
            }


        }
    }
}
