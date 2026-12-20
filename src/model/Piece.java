package model;

import java.util.*;

public class Piece {
    public static final Piece PAWN_WHITE = new Piece(PieceType.PAWN, 1);
    public static final Piece PAWN_BLACK = new Piece(PieceType.PAWN, -1);

    public static final Piece ROOK_WHITE = new Piece(PieceType.ROOK, 1);
    public static final Piece ROOK_BLACK = new Piece(PieceType.ROOK, - 1);

    public static final Piece KNIGHT_WHITE = new Piece(PieceType.KNIGHT, 1);
    public static final Piece KNIGHT_BLACK = new Piece(PieceType.KNIGHT, -1);

    public static final Piece BISHOP_WHITE = new Piece(PieceType.BISHOP, 1);
    public static final Piece BISHOP_BLACK = new Piece(PieceType.BISHOP, -1);

    public static final Piece QUEEN_WHITE = new Piece(PieceType.QUEEN, 1);
    public static final Piece QUEEN_BLACK = new Piece(PieceType.QUEEN, -1);

    public static final Piece KING_WHITE = new Piece(PieceType.KING, 1);
    public static final Piece KING_BLACK = new Piece(PieceType.KING, -1);

    public static final Map<Integer, List<Piece>> map = Map.of(
            1, new ArrayList<>(Arrays.asList(PAWN_WHITE, BISHOP_WHITE, KNIGHT_WHITE, ROOK_WHITE, QUEEN_WHITE, KING_WHITE)),
            -1, new ArrayList<>(Arrays.asList(PAWN_BLACK, BISHOP_BLACK, KNIGHT_BLACK, ROOK_BLACK, QUEEN_BLACK, KING_BLACK))
    );

    private final PieceType type;
    private final int color;

    public Piece(PieceType type, int color) {
        this.type = type;
        this.color = color;
    }

    public PieceType getType() {
        return type;
    }

    public int getColor() {
        return color;
    }
}
