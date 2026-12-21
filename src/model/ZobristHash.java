package model;

import java.util.Random;

public class ZobristHash {
    private final Random random;
    private final long[][][][] pieces;
    private final long[] castling;
    private  final long[] enPassantTable;
    private final long colorBlack;

    public ZobristHash(long seed) {
        random = new Random(seed);
        pieces = new long[2][6][8][8];
        castling = new long[4];
        enPassantTable = new long[8];
        colorBlack = random.nextLong();

        setTables();
    }

    public long hash(Board board) {
        long hash = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPieceAt(i, j);

                if (piece != null) {
                    hash ^= pieces[piece.getColor() == 1 ? 0 : 1]
                            [piece.getType().ordinal()]
                            [i]
                            [j];
                }
            }
        }

        Move lastMove = board.getLastMove();

        if (lastMove != null && lastMove.getPiece().getColor() == 1) {
            hash ^= colorBlack;
        }

        for (int i = 0; i < 4; i++) {
            if (board.canCastle(i < 2 ? 1 : -1, i % 2 == 0)) {
                hash ^= castling[i];
            }
        }



        if (lastMove != null) {
            if (lastMove.getPiece().getType() == PieceType.PAWN) {
                if (enPassantPossible(board, 1) || enPassantPossible(board, -1)) {
                    hash ^= enPassantTable[lastMove.getPosBefore()[1]];
                }
            }
        }


        return hash;
    }

    private boolean enPassantPossible(Board board, int offset) {
        Move lastMove = board.getLastMove();

        int[] posAfter = lastMove.getPosAfter();
        int[] posBefore = lastMove.getPosBefore();

        if (Math.abs(posAfter[0] - posBefore[0]) == 2) {
            if (posBefore[1] != (offset == 1 ? 0 : 7)) {
                Piece pieceOnLeft = board.getPieceAt(posAfter[0], posAfter[1] - offset);

                return pieceOnLeft != null &&
                       pieceOnLeft.getType() == PieceType.PAWN &&
                       pieceOnLeft.getColor() != lastMove.getPiece().getColor();
            }
        }

        return false;
    }

    private void setTables() {
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < pieces[k].length; i++) {
                for (int j = 0; j < 8; j++) {
                    for (int l = 0; l < 8; l++) {
                        pieces[k][i][j][l] = random.nextLong();
                    }
                }
            }
        }

        for (int i = 0; i < castling.length; i++) {
            castling[i] = random.nextLong();
        }

        for (int i = 0; i < enPassantTable.length; i++) {
            enPassantTable[i] = random.nextLong();
        }
    }

}
