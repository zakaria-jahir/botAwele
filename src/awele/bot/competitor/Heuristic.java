package awele.bot.competitor;

import awele.core.Board;
/**
 * @author jahir zakaria
 */

public class Heuristic {

    public static double evaluate(Board board, int originalPlayer) {


        int currentPlayer = board.getCurrentPlayer();
        int opponentPlayer = Board.otherPlayer(currentPlayer);

        int currentScore = board.getScore(currentPlayer);
        int opponentScore = board.getScore(opponentPlayer);

        int currentSeedsOnBoard = board.getPlayerSeeds();
        int opponentSeedsOnBoard = board.getOpponentSeeds();

        double scoreDifference = currentScore - opponentScore;
        double seedsDifference = currentSeedsOnBoard - opponentSeedsOnBoard;


        if (originalPlayer != currentPlayer) {
            scoreDifference = -scoreDifference;
            seedsDifference = -seedsDifference;
        }


        return scoreDifference * 1.5 + seedsDifference * 0.5;
    }
}
