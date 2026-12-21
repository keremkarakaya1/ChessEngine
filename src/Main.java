import logic.Engine;
import logic.MoveGenerator;
import logic.MoveIO;
import logic.RuleChecker;
import model.Board;
import model.Move;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;
import java.util.Scanner;

//TODO PRUNING

public class Main {
    public static void start(Board board, int engineColor, int depth, String port) {
        System.out.println("NO UNDERPROMOTIONS, BOT DOES NOT STOP AT CHECKMATE OR STALEMATE");
        System.out.println("IF THERE IS NO RESPONSE WITHIN 3m20s, game returns");

        int turn = 1;

        if (engineColor != 1 && engineColor != -1) {
            System.out.println("INVALID COLOR");
            return;
        }

        MoveIO moveIO = new MoveIO(engineColor, port);

        while (true) {
            if (engineColor == turn) {
                Move move = Engine.play(board, depth, engineColor);

                if (move == null) {
                    System.out.println("ENGINE OUT OF MOVES");
                    return;
                }

                board.applyMove(move);
                moveIO.inputMove(move);
            } else {
                boolean played = false;
                int retryCount = 0;
                int cap = 250;

                List<Move> possibleMoves = MoveGenerator.generateMoves(board, engineColor == 1 ? -1 : 1);

                for (int i = possibleMoves.size() - 1; i >= 0; i--) {
                    if (!RuleChecker.isLegalMove(possibleMoves.get(i), board, engineColor == 1 ? -1 : 1)) {
                        possibleMoves.remove(i);
                    }
                }

                if (possibleMoves.isEmpty()) {
                    System.out.println("YOU ARE OUT OF MOVES");

                    if (RuleChecker.kingIsInCheck(board, engineColor == 1 ? -1 : 1)) {
                        System.out.println("CHECKMATE");
                    } else {
                        System.out.println("STALEMATE");
                    }

                    return;
                }

                while (!played) {
                    try {
                        Thread.sleep(800);
                    } catch (Exception e) {}

                    played = moveIO.readMovePlayed(board);
                    retryCount++;

                    if (retryCount == cap) {
                        System.out.println("ERROR OPPONENT NO MOVE?");
                        return;
                    }
                }
            }

            turn = turn == 1 ? -1 : 1;
        }
    }

    public static long perft(Board board, int depth, int color) {
        if (depth == 0) {
            return 1;
        }

        List<Move> moves = MoveGenerator.generateMoves(board, color);

        for (int i = moves.size() - 1; i >= 0; i--) {
            if (!RuleChecker.isLegalMove(moves.get(i), board, color)) {
                moves.remove(i);
            }
        }

        long total = 0;

        for (int i = 0; i < moves.size(); i++) {
            board.applyMove(moves.get(i));
            total += perft(board, depth - 1, color == 1 ? -1 : 1);
            board.undoMove(moves.get(i));
        }

        return total;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("enter port");
        String port = scanner.nextLine();

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("debuggerAddress", "localhost:" + port);

        Board board = new Board(true);
        int depth = 4;

        System.out.println("ENTER ENGINE COLOR: 1 -> white, -1 -> black");
        start(board, scanner.nextInt(), depth, port);

        /*
        System.out.println(perft(board, 5, 1));
        long time = System.nanoTime();
        System.out.println(perft(board, 6, 1));
        System.out.println((System.nanoTime() - time) / 1_000_000);
        System.out.println(perft(board, 7, 1));
         */

/*
        while (true) {
            String text = scanner.nextLine();

            int[] pre = {text.charAt(1) - '1', text.charAt(0) - 'a'};
            int[] aft = {text.charAt(3) - '1', text.charAt(2) - 'a'};

            if (text.length() == 4) {
                text += "00";
            }

            int promotion = text.charAt(4) - '0';
            boolean en = text.charAt(5) - '0' == 1;

            board.applyMove(new Move(pre,
                    aft,
                    board.getPieceAt(pre[0], pre[1]),
                    board.getPieceAt(aft[0], aft[1]),
                    promotion == 1 ? Piece.QUEEN_WHITE : null,
                    en));


            Move engineMove = Engine.play(board, 4, -1);

            int[] from = engineMove.getPosBefore();
            int[] to = engineMove.getPosAfter();

            String t = "" + (char) ('a' + from[1]) + (char) ('1' + from[0])
                       + (char) ('a' + to[1]) + (char) ('1' + to[0]);

            System.out.println(t);



            board.applyMove(engineMove);

        }

 */
    }
}