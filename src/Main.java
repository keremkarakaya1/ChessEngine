import logic.MoveGenerator;
import logic.RuleChecker;
import model.Board;
import model.Move;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class Main {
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

    public static void main(String[] args) throws InterruptedException {

        SafariDriver driver = new SafariDriver();
        driver.get("https://www.chess.com/register?returnUrl=https://www.chess.com/");
        System.out.println(driver.getTitle());
        driver.findElement(By.className("security-login-button")).click();
        //driver.findElement(By.id("")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("onetrust-accept-btn-handler"))
        );

        button.click();
        System.out.println(driver.findElements(By.id("onetrust-accept-btn-handler")).size());
        driver.quit();



//driver.quit();

        //driver.findElement(By.className("piece")).click();




        Board board = new Board();
        Scanner scanner = new Scanner(System.in);
        /*
        System.out.println(perft(board, 5, 1));
        long time = System.nanoTime();
        System.out.println(perft(board, 6, 1));
        System.out.println((System.nanoTime() - time) / 1_000_000);
        System.out.println(perft(board, 7, 1));
         */

/*
        while (true) {
            Move engineMove = Engine.play(board, 4, 1);

            int[] from = engineMove.getPosBefore();
            int[] to = engineMove.getPosAfter();

            String t = "" + (char) ('a' + from[1]) + (char) ('1' + from[0])
                       + (char) ('a' + to[1]) + (char) ('1' + to[0]);

            System.out.println(t);



            board.applyMove(engineMove);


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


        }

 */
    }
}