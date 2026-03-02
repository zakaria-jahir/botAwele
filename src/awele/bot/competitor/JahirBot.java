package awele.bot.competitor;

import awele.bot.CompetitorBot;
import awele.core.Board;
import awele.core.InvalidBotException;

import java.util.ArrayList;
import java.util.List;
/**
 * @author jahir zakaria
 *  Classe abstraite représentant un joueur artificiel pour l'Awele
 *  jahirBot
 */

public class JahirBot extends CompetitorBot {

    private static final int MAX_DEPTH = 8;

    public JahirBot() throws InvalidBotException {
        this.setBotName("jahirBot");
        this.addAuthor("Jahir Zakaria");
    }

    @Override
    public void initialize() {

    }

    @Override
    public void learn() {
    }

    @Override
    public double[] getDecision(Board board) {
        double[] decision = new double[Board.NB_HOLES];
        int currentPlayer = board.getCurrentPlayer();


        boolean[] validMoves = board.validMoves(currentPlayer);
        List<Integer> possibleMoves = new ArrayList<>();
        for (int i = 0; i < Board.NB_HOLES; i++) {
            if (validMoves[i]) {
                possibleMoves.add(i);
            }
        }

        if (possibleMoves.isEmpty()) {
            return decision;
        }

        double bestValue = Double.NEGATIVE_INFINITY;
        int bestMove = -1;

        for (int move : possibleMoves) {
            Board boardAfterMove = (Board) board.clone();
            try {
                double[] simulatedDecision = new double[Board.NB_HOLES];
                for (int i = 0; i < Board.NB_HOLES; i++) {
                    if (i == move) {
                        simulatedDecision[i] = 1.0;
                    } else {
                        simulatedDecision[i] = 0.0;
                    }
                }

                boardAfterMove = boardAfterMove.playMoveSimulationBoard(currentPlayer, simulatedDecision);

                double value = minimax(boardAfterMove, MAX_DEPTH, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, false, currentPlayer);

                if (value > bestValue) {
                    bestValue = value;
                    bestMove = move;
                }
            } catch (InvalidBotException e) {
                e.printStackTrace();
            }
        }

        if (bestMove != -1) {
            decision[bestMove] = 1.0;
        }

        return decision;
    }

    private double minimax(Board board, int depth, double alpha, double beta, boolean maximizingPlayer, int originalPlayer) {
        if (depth == 0 || isGameOver(board)) {
            return Heuristic.evaluate(board, originalPlayer);
        }

        int currentPlayer = maximizingPlayer ? originalPlayer : Board.otherPlayer(originalPlayer);
        boolean[] validMoves = board.validMoves(currentPlayer);
        List<Integer> possibleMoves = new ArrayList<>();
        for (int i = 0; i < Board.NB_HOLES; i++) {
            if (validMoves[i]) {
                possibleMoves.add(i);
            }
        }
        if (possibleMoves.isEmpty()) {
            return Heuristic.evaluate(board, originalPlayer);
        }
        if (maximizingPlayer) {
            double maxEval = Double.NEGATIVE_INFINITY;
            for (int move : possibleMoves) {
                Board childBoard = (Board) board.clone();
                try {
                    double[] simulatedDecision = new double[Board.NB_HOLES];
                    for (int i = 0; i < Board.NB_HOLES; i++) {
                        if (i == move) {
                            simulatedDecision[i] = 1.0;
                        } else {
                            simulatedDecision[i] = 0.0;
                        }
                    }
                    childBoard = childBoard.playMoveSimulationBoard(currentPlayer, simulatedDecision);
                    maxEval = Math.max(maxEval, minimax(childBoard, depth - 1, alpha, beta, false, originalPlayer));
                    alpha = Math.max(alpha, maxEval);
                    if (beta <= alpha) {
                        break;
                    }
                } catch (InvalidBotException e) {
                    e.printStackTrace();
                }
            }
            return maxEval;
        } else {
            double minEval = Double.POSITIVE_INFINITY;
            for (int move : possibleMoves) {
                Board childBoard = (Board) board.clone();
                try {
                    double[] simulatedDecision = new double[Board.NB_HOLES];
                    for (int i = 0; i < Board.NB_HOLES; i++) {
                        if (i == move) {
                            simulatedDecision[i] = 1.0;
                        } else {
                            simulatedDecision[i] = 0.0;
                        }
                    }
                    childBoard = childBoard.playMoveSimulationBoard(currentPlayer, simulatedDecision);
                    minEval = Math.min(minEval, minimax(childBoard, depth - 1, alpha, beta, true, originalPlayer));
                    beta = Math.min(beta, minEval);
                    if (beta <= alpha) {
                        break;
                    }
                } catch (InvalidBotException e) {
                    e.printStackTrace();
                }
            }
            return minEval;
        }
    }

    private boolean isGameOver(Board board) {

        return board.getPlayerSeeds() == 0 || board.getOpponentSeeds() == 0 || board.getNbSeeds() < 6;
    }

    @Override
    public void finish() {
    }
}
