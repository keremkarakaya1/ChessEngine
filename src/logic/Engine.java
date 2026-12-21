package logic;

import model.Board;
import model.Move;
import model.Piece;

import java.util.List;

public final class Engine {
    private Engine() {}


    public static Move play(Board board, int depth, int color) {
        long time = System.nanoTime();
        List<Move> moves = MoveGenerator.generateMoves(board, color);
        Move best = null;
        int evaluation = -100_000_000;

        for (int i = moves.size() - 1; i >= 0; i--) {
            if (!RuleChecker.isLegalMove(moves.get(i), board, color)) {
                moves.remove(i);
            }
        }

        if (moves.isEmpty()) {
            if (RuleChecker.kingIsInCheck(board, color)) {
                System.out.println("CHECKMATE");
            } else {
                System.out.println("STALEMATE");
            }
        }

        for (int i = 0; i < moves.size(); i++) {
            board.applyMove(moves.get(i));
            int eval = -search(board, depth - 1, 2, -100_000_000, -evaluation, color == 1 ? -1 : 1);

            if (evaluation < eval) {
                evaluation = eval;
                best = moves.get(i);

            }

            board.undoMove(moves.get(i));
        }

        System.out.println(evaluation);
        System.out.println((System.nanoTime() - time) / 1_000_000);

        return best;
    }

    private static int search(Board board, int depth, int extensionsLeft, int alfa, int beta, int color) {
        if (board.countPositionSeen(board.getLastHash()) >= 2) {
            return 0;
        }

        if (depth == 0) {
            return quiesce(board, alfa, beta, color);
        }

        List<Move> moves = MoveGenerator.generateMoves(board, color);

        for (int i = moves.size() - 1; i >= 0; i--) {
            if (!RuleChecker.isLegalMove(moves.get(i), board, color)) {
                moves.remove(i);
            }
        }

        if (moves.isEmpty()) {
            if (RuleChecker.kingIsInCheck(board, color)) {
                return -10_000_000 - depth * 1000;
            } else {
                return 0;
            }
        }

        if (moves.size() <= 7 && extensionsLeft > 0) {
            depth++;
            extensionsLeft--;
        }

        int total = -100_000_000;

        for (int i = 0; i < moves.size(); i++) {
            board.applyMove(moves.get(i));

            int eval = -search(board, depth - 1, extensionsLeft, -beta, -alfa, color == 1 ? -1 : 1);

            if (total < eval) {
                total = eval;
            }

            alfa = Math.max(alfa, total);
            board.undoMove(moves.get(i));

            if (alfa >= beta) {
                return total;
            }

        }

        return total;
    }

    private static int quiesce(Board board, int alfa, int beta, int color) {
        int standPat = Evaluator.evaluate(board) * color;

        if (standPat >= beta) {
            return standPat;
        }

        if (standPat > alfa) {
            alfa = standPat;
        }

        int best = standPat;

        List<Move> moves = MoveGenerator.generateMoves(board, color);

        for (int i = moves.size() - 1; i >= 0; i--) {
            Move move = moves.get(i);

            if (move.getCapturedPiece() == null && move.getPromotionPiece() == null) {
                moves.remove(i);
            }
        }

        moves.sort((a, b) -> captureScore(b) - captureScore(a));

        for (int i = 0; i < moves.size(); i++) {
            Move move = moves.get(i);

            if (!RuleChecker.isLegalMove(move, board, color)) {
                continue;
            }

            board.applyMove(move);
            int eval = -quiesce(board, -beta, -alfa, color == 1 ? -1 : 1);
            board.undoMove(move);

            if (eval > best) {
                best = eval;
            }

            if (best > alfa) {
                alfa = best;
            }

            if (alfa >= beta) {
                break;
            }
        }

        return best;
    }

    private static int captureScore(Move move) {
        Piece captured = move.getCapturedPiece();
        int score = 0;

        if (captured != null) {
            score += captured.getType().getValue() * 10 - move.getPiece().getType().getValue();
        }

        if (move.getPromotionPiece() != null) {
            score += 100;
        }

        return score;
    }

}
