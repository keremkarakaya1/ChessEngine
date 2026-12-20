package model;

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
