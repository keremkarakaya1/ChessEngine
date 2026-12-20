package model;

import java.util.Map;

public enum PieceType {
    PAWN(new int[][] {{1, 0}, {2, 0}, {1, 1}, {1, -1}}, 1, false),
    BISHOP(new int[][] {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}, 3, true),
    KNIGHT(new int[][] {{2, 1}, {2, -1}, {-2, 1}, {-2, -1},
            {1, 2}, {1, -2}, {-1, 2}, {-1, -2}}, 3, false),
    ROOK(new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}, 5, true),
    QUEEN(new int[][] {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}, 9, true),
    KING(new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}, 10, false);

    private final int value;
    private final boolean sliding;
    private final int[][] offset;

    public static final Map<Character, PieceType> notationToType = Map.of(
            'p',PAWN,
            'b',BISHOP,
            'n', KNIGHT,
            'r', ROOK,
            'q', QUEEN,
            'k', KING
    );

     PieceType(int[][] offset, int value, boolean sliding) {
        this.value = value;
        this.offset = offset;
        this.sliding = sliding;
    }

    public int getValue() {
        return value;
    }

    public int[][] getOffset() {
        return offset;
    }

    public boolean canSlide() {
        return sliding;
    }
}
