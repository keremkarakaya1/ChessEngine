package model;

public final class PieceRewardTable {
    private PieceRewardTable() {}

    private static final int[][] pawnTable = {
            {0,   0,   0,   0,   0,   0,   0,   0},
            {5,  10,  10, -20, -20,  10,  10,   5},
            {5,  -5, -10,   0,   0, -10,  -5,   5},
            {0,   0,   0,  20,  20,   0,   0,   0},
            {5,   5,  10,  25,  25,  10,   5,   5},
            {10,  10,  20,  30,  30,  20,  10,  10},
            {50,  50,  50,  50,  50,  50,  50,  50},
            {0,   0,   0,   0,   0,   0,   0,   0}
    };

    private static final int[][] knightTable = {
            {-50, -40, -30, -30, -30, -30, -40, -50},
            {-40, -20,   0,   5,   5,   0, -20, -40},
            {-30,   5,  10,  15,  15,  10,   5, -30},
            {-30,   0,  15,  20,  20,  15,   0, -30},
            {-30,   5,  15,  20,  20,  15,   5, -30},
            {-30,   0,  10,  15,  15,  10,   0, -30},
            {-40, -20,   0,   0,   0,   0, -20, -40},
            {-50, -40, -30, -30, -30, -30, -40, -50}
    };

    private static final int[][] bishopTable = {
            {-20, -10, -10, -10, -10, -10, -10, -20},
            {-10,   5,   0,   0,   0,   0,   5, -10},
            {-10,  10,  10,  10,  10,  10,  10, -10},
            {-10,   0,  10,  10,  10,  10,   0, -10},
            {-10,   5,   5,  10,  10,   5,   5, -10},
            {-10,   0,   5,  10,  10,   5,   0, -10},
            {-10,   0,   0,   0,   0,   0,   0, -10},
            {-20, -10, -10, -10, -10, -10, -10, -20}
    };

    private static final int[][] rookTable = {
            {  0,   0,   0,   5,   5,   0,   0,   0},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            {  5,  10,  10,  10,  10,  10,  10,   5},
            {  0,   0,   0,   0,   0,   0,   0,   0}
    };

    private static final int[][] queenTable = {
            {-20, -10, -10,  -5,  -5, -10, -10, -20},
            {-10,   0,   5,   0,   0,   0,   0, -10},
            {-10,   5,   5,   5,   5,   5,   0, -10},
            {  0,   0,   5,   5,   5,   5,   0,  -5},
            { -5,   0,   5,   5,   5,   5,   0,  -5},
            {-10,   0,   5,   5,   5,   5,   0, -10},
            {-10,   0,   0,   0,   0,   0,   0, -10},
            {-20, -10, -10,  -5,  -5, -10, -10, -20}
    };

    private static final int[][] kingTable = {
            { 20,  30,  10,   0,   0,  10,  30,  20},
            { 20,  20,   0,   0,   0,   0,  20,  20},
            {-10, -20, -20, -20, -20, -20, -20, -10},
            {-20, -30, -30, -40, -40, -30, -30, -20},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30}
    };


    public static int getPositionScore(PieceType pieceType, int row, int col, int color) {
        return getTableOfPiece(pieceType)[color == 1 ? row : 7 - row][col] * color;
    }

    private static int[][] getTableOfPiece(PieceType type) {
        switch (type) {
            case KING -> {
                return kingTable;
            }

            case PAWN -> {
                return pawnTable;
            }

            case ROOK -> {
                return rookTable;
            }

            case KNIGHT -> {
                return knightTable;
            }

            case QUEEN -> {
                return queenTable;
            }

            case BISHOP -> {
                return bishopTable;
            }

            default -> throw new RuntimeException("NULL REWARD TABLE");
        }


    }


}
