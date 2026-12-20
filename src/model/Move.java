package model;

import java.util.Arrays;

public class Move {
    private final int[] posBefore;
    private final int[] posAfter;
    private final Piece piece;
    private final Piece capturedPiece;
    private final Piece promotionPiece;
    private final boolean enPassant;

    public Move(int[] posBefore,
                int[] posAfter,
                Piece piece,
                Piece capturedPiece,
                Piece promotionPiece,
                boolean enPassant) {
        this.posBefore = posBefore;
        this.posAfter = posAfter;
        this.piece = piece;
        this.capturedPiece = capturedPiece;
        this.promotionPiece = promotionPiece;
        this.enPassant = enPassant;
    }

    public Piece getPiece() {
        return piece;
    }


    public int[] getPosBefore() {
        return posBefore;
    }

    public int[] getPosAfter() {
        return posAfter;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }

    public Piece getPromotionPiece() {
        return promotionPiece;
    }

    public boolean isEnPassant() {
        return enPassant;
    }

    @Override
    public String toString() {
        return Arrays.toString(posBefore) + " " + Arrays.toString(posAfter);
    }
}
