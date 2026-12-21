package logic;

import model.Board;
import model.Move;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;

import java.time.Duration;
import java.util.List;

public class MoveIO {
    private final WebDriver driver;
    private final int engineColor;

    public MoveIO(int engineColor, String port) {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("debuggerAddress", "localhost:" + port);

        this.engineColor = engineColor;
        driver = new ChromeDriver(options);
    }


    public boolean readMovePlayed(Board board) {
        List<Move> legalMoves = MoveGenerator.generateMoves(board, engineColor == 1 ? -1 : 1);
        List<WebElement> newPosition = getPositions();

        Board pageBoard = new Board(false);
        pageBoard.createPosition(newPosition);

        if (pageBoard.samePosition(board)) {
            return false;
        }

        for (int i = 0; i < legalMoves.size(); i++) {
            board.applyMove(legalMoves.get(i));

            if (board.samePosition(pageBoard)) {
                return true;
            }

            board.undoMove(legalMoves.get(i));
        }

        return false;
    }

    public void inputMove(Move move) {
        WebElement chessboard = driver.findElement(By.className("board"));
        int sideLen = chessboard.getRect().getWidth();
        double squareSideLen = (double) sideLen / 8;

        Actions actions = new Actions(driver);

        int[] prev = move.getPosBefore();
        int[] aft = move.getPosAfter();

        int distanceFromLeft = getDistanceFromLeft(prev);
        int distanceFromTop = getDistanceFromTop(prev);

        int distanceFromLeftPixels = convertToPixels(distanceFromLeft, squareSideLen, sideLen);
        int distanceFromTopPixels = convertToPixels(distanceFromTop, squareSideLen, sideLen);

        distanceFromLeft = getDistanceFromLeft(aft);
        distanceFromTop = getDistanceFromTop(aft);

        int distanceFromLeftAftPixels = convertToPixels(distanceFromLeft, squareSideLen, sideLen);
        int distanceFromTopAftPixels = convertToPixels(distanceFromTop, squareSideLen, sideLen);

        actions.moveToElement(chessboard, distanceFromLeftPixels, distanceFromTopPixels).click().pause(Duration.ofMillis(200)).moveToElement(chessboard, distanceFromLeftAftPixels, distanceFromTopAftPixels).click().perform();

        if (move.getPromotionPiece() != null) {
            actions.pause(Duration.ofMillis(300)).click().perform();
        }
    }

    private int convertToPixels(int value, double squareSideLen, int sideLen) {
        return  (int) ((value * squareSideLen + squareSideLen / 2) - ((double) sideLen / 2));
    }

    private int getDistanceFromLeft(int[] pos) {
        return engineColor == 1 ? pos[1] : 7 - pos[1];
    }

    private int getDistanceFromTop(int[] pos) {
        return engineColor == 1 ? 7 - pos[0] : pos[0];
    }

    public List<WebElement> getPositions() {
        return driver.findElements(By.className("piece"));
    }
}
