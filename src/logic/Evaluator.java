package logic;

import model.Board;
import model.Piece;
import model.PieceRewardTable;
import model.PieceType;

public final class Evaluator {
    private Evaluator() {}

    private final static int BAD_PAWN_PENALTY = -10;

    public static int evaluate(Board board) {
        int materialDifference = evaluateMaterial(board);
        int pawnDifference = evaluatePawnStructure(board);
        int positionalDifference = evaluatePiecePositions(board);

        return materialDifference + pawnDifference + positionalDifference;
    }

    private static int evaluatePawnStructure(Board board) {
        int total = 0;
        int[] blackPawns = new int[8];
        int[] whitePawns = new int[8];

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(j, i);

                if (piece != null && piece.getType() == PieceType.PAWN) {
                    if (piece.getColor() == 1) {
                        whitePawns[i]++;
                    } else {
                        blackPawns[i]++;
                    }
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            int whiteCountLeft = i == 0 ? 0 : whitePawns[i - 1];
            int whiteCountRight = i == 7 ? 0 : whitePawns[i + 1];

            int blackCountLeft = i == 0 ? 0 : blackPawns[i - 1];
            int blackCountRight = i == 7 ? 0 : blackPawns[i + 1];

            if (whitePawns[i] >= 1) {
                total += BAD_PAWN_PENALTY * (whitePawns[i] - 1);

                if (whiteCountLeft == 0 && whiteCountRight == 0) {
                    total += BAD_PAWN_PENALTY;
                }
            }



            if (blackPawns[i] >= 1) {
                total -= BAD_PAWN_PENALTY * (blackPawns[i] - 1);

                if (blackCountLeft == 0 && blackCountRight == 0) {
                    total -= BAD_PAWN_PENALTY;
                }
            }


        }

        return total;
    }

    private static int evaluatePiecePositions(Board board) {
        int total = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece != null) {
                    total += PieceRewardTable.
                            getPositionScore(piece.getType(), i, j, piece.getColor());
                }
            }
        }

        return total;
    }


    private static int evaluateMaterial(Board board) {
        int total = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece != null) {
                    total += piece.getType().getValue() * piece.getColor() * 100;
                }
            }
        }

        return total;
    }
}
