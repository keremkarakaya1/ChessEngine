package model;

import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Stack;

public class Board {
    private final Piece[][] board;
    private final Stack<Move> moveHistory;
    private final Stack<Long> positionHashHistory;
    private final Stack<Byte> castlingRightsStack;
    private final ZobristHash zobristHash;
    private byte castlingRightsState = 15;

    private static final byte CLEAR_WHITE_RIGHTS_MASK = 3;
    private static final byte CLEAR_BLACK_RIGHTS_MASK = 12;

    public Board(boolean setup) {
        moveHistory = new Stack<>();
        positionHashHistory = new Stack<>();
        castlingRightsStack = new Stack<>();
        zobristHash = new ZobristHash(1);
        board = new Piece[8][8];

        if (setup) {
            setDefaultBoard();
            long hash = zobristHash.hash(this);
            positionHashHistory.push(hash);
        }
    }

    public void createPosition(List<WebElement> list) {
        for (int i = 0; i < list.size(); i++) {
            String[] parts = list.get(i).getAttribute("class").split(" ");
            String pieceAndColor = "";
            String pos = "";

            for (int j = 0; j < parts.length; j++) {
                if (parts[j].length() == 2) {
                    char first = parts[j].charAt(0);

                    if (first == 'w' || first == 'b') {
                        pieceAndColor = parts[j];
                    }
                }

                if (parts[j].startsWith("square")) {
                    pos = parts[j];
                }
            }


            if (pieceAndColor.isEmpty() || pos.isEmpty()) {
                continue;
            }


            char color = pieceAndColor.charAt(0);
            char piece = pieceAndColor.charAt(1);

            int col = pos.charAt(7) - '0' - 1;
            int row = pos.charAt(8) - '0' - 1;

            board[row][col] = Piece.map.get(color == 'w' ? 1 : -1).get(PieceType.notationToType.get(piece).ordinal());

        }

        long hash = zobristHash.hash(this);
        positionHashHistory.push(hash);
    }


    public long getLastHash() {
        return positionHashHistory.peek();
    }


    public int countPositionSeen(long hash) {
        int res = 0;

        for (int i = positionHashHistory.size() - 1; i >= 0; i-=2) {
            if (positionHashHistory.get(i) == hash) {
                res++;
            }
        }

        return res;
    }

    public boolean canCastle(int color, boolean kingSide) {
        if (color == 1) {
            return (castlingRightsState & (kingSide ? 1 << 2 : 1 << 3)) != 0;
        } else {
            return (castlingRightsState & (kingSide ? 1 : 1 << 1)) != 0;
        }
    }

    private void addRights(byte rights) {
        castlingRightsStack.push(rights);
    }

    private byte getRights() {
        return castlingRightsStack.peek();
    }

    private void popRights() {
        castlingRightsStack.pop();
    }

    public int gameLength() {
        return moveHistory.size() / 2;
    }

    public Move getLastMove() {
        return moveHistory.isEmpty() ? null : moveHistory.peek();
    }

    private void removeLastMove() {
        moveHistory.pop();
    }

    private void addMove(Move move) {
        moveHistory.add(move);
    }

    public Piece getPieceAt(int row, int col) {
        return board[row][col];
    }

    public void applyMove(Move move) {
        int[] posBefore = move.getPosBefore();
        int[] posAfter = move.getPosAfter();
        boolean enPassant = move.isEnPassant();

        int color = move.getPiece().getColor();

        addRights(castlingRightsState);

        board[posAfter[0]][posAfter[1]] = board[posBefore[0]][posBefore[1]];
        board[posBefore[0]][posBefore[1]] = null;

        if (move.getPiece().getType() == PieceType.KING) {

            if (Math.abs(posAfter[1] - posBefore[1]) == 2) {
                if (posAfter[1] > posBefore[1]) {
                    board[posAfter[0]][posAfter[1] - 1] = board[color == 1 ? 0 : 7][7];
                    board[color == 1 ? 0 : 7][7] = null;
                } else {
                    board[posAfter[0]][posAfter[1] + 1] = board[color == 1 ? 0 : 7][0];
                    board[color == 1 ? 0 : 7][0] = null;
                }
            }

           modifyRights(color, true, true);
        }

        if (move.getPiece().getType() == PieceType.ROOK &&
            (color == 1 ? posBefore[0] == 0 : posBefore[0] == 7) &&
            (posBefore[1] == 0 || posBefore[1] == 7)) {
            modifyRights(color, posBefore[1] == 0, posBefore[1] == 7);
        }

        if (move.getCapturedPiece() != null &&
            posAfter[0] == (color == 1 ? 7 : 0) &&
            (posAfter[1] == 0 || posAfter[1] == 7) &&
            move.getCapturedPiece().getType() == PieceType.ROOK) {

            modifyRights(color == 1 ? -1 : 1, posAfter[1] == 0, posAfter[1] == 7);
        }

        if (enPassant) {
            int[] posAfterLast = getLastMove().getPosAfter();
            board[posAfterLast[0]][posAfterLast[1]] = null;
        }

        if (move.getPromotionPiece() != null) {
            board[posAfter[0]][posAfter[1]] = move.getPromotionPiece();
        }

        addMove(move);
        long hash = zobristHash.hash(this);
        positionHashHistory.push(hash);
    }

    public void undoMove(Move move) {
        int[] posBefore = move.getPosBefore();
        int[] posAfter = move.getPosAfter();

        removeLastMove();
        positionHashHistory.pop();
        castlingRightsState = getRights();
        popRights();

        board[posBefore[0]][posBefore[1]] = move.getPiece();

        if (move.isEnPassant()) {
            board[posAfter[0]][posAfter[1]] = null;
            board[posBefore[0]][posAfter[1]] = move.getCapturedPiece();
            return;
        }

        if (move.getPiece().getType() == PieceType.KING &&
            Math.abs(posAfter[1] - posBefore[1]) == 2) {

            int row = posBefore[0];

            if (posAfter[1] > posBefore[1]) {
                board[row][7] = board[row][posAfter[1] - 1];
                board[row][posAfter[1] - 1] = null;
            } else {
                board[row][0] = board[row][posAfter[1] + 1];
                board[row][posAfter[1] + 1] = null;
            }
        }

        board[posAfter[0]][posAfter[1]] = move.getCapturedPiece();
    }

    public boolean samePosition(Board another) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (this.getPieceAt(i, j) != another.getPieceAt(i, j)) {
                    return false;
                }
            }
        }

        return true;
    }

    private void setDefaultBoard() {
        for (int i = 0; i < board[0].length; i++) {
            board[6][i] = Piece.PAWN_BLACK;
            board[1][i] = Piece.PAWN_WHITE;
        }

        board[0][0] = board[0][7] = Piece.ROOK_WHITE;
        board[7][0] = board[7][7] = Piece.ROOK_BLACK;

        board[0][1] = board[0][6] = Piece.KNIGHT_WHITE;
        board[7][1] = board[7][6] = Piece.KNIGHT_BLACK;

        board[0][2] = board[0][5] = Piece.BISHOP_WHITE;
        board[7][2] = board[7][5] = Piece.BISHOP_BLACK;

        board[0][3] = Piece.QUEEN_WHITE;
        board[7][3] = Piece.QUEEN_BLACK;

        board[0][4] = Piece.KING_WHITE;
        board[7][4] = Piece.KING_BLACK;
    }

    private void modifyRights(int color, boolean queenSide, boolean kingSide) {
        if (color == 1) {
            if (queenSide && kingSide) {
                castlingRightsState &= CLEAR_WHITE_RIGHTS_MASK;
                return;
            }

            if (queenSide) {
                castlingRightsState &= ~(1 << 3);
            } else {
                castlingRightsState &=  ~(1 << 2);
            }

        } else {
            if (queenSide && kingSide) {
                castlingRightsState &= CLEAR_BLACK_RIGHTS_MASK;
                return;
            }

            if (queenSide) {
                castlingRightsState &= ~(1 << 1);
            } else {
                castlingRightsState &= ~(1);
            }


        }
    }
}
