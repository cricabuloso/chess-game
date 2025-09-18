package controller.ai;

import controller.Game;
import java.util.ArrayList;
import java.util.List;
import model.board.Position;
import model.pieces.*;

/**
 * Hard AI implementation using Minimax algorithm with Alpha-Beta pruning.
 * Provides strong tactical and positional play with deeper calculation.
 */
public class HardAI implements ChessAI {

    private static final int MAX_THINKING_TIME_MS = 3000;
    private static final int DEFAULT_DEPTH = 4;
    private static final int MAX_DEPTH = 6;

    // Piece values for material evaluation
    private static final int PAWN_VALUE = 100;
    private static final int KNIGHT_VALUE = 320;
    private static final int BISHOP_VALUE = 330;
    private static final int ROOK_VALUE = 500;
    private static final int QUEEN_VALUE = 900;
    private static final int KING_VALUE = 20000;

    // Positional piece-square tables (simplified)
    private static final int[][] PAWN_TABLE = {
            { 0, 0, 0, 0, 0, 0, 0, 0 },
            { 50, 50, 50, 50, 50, 50, 50, 50 },
            { 10, 10, 20, 30, 30, 20, 10, 10 },
            { 5, 5, 10, 25, 25, 10, 5, 5 },
            { 0, 0, 0, 20, 20, 0, 0, 0 },
            { 5, -5, -10, 0, 0, -10, -5, 5 },
            { 5, 10, 10, -20, -20, 10, 10, 5 },
            { 0, 0, 0, 0, 0, 0, 0, 0 }
    };

    private static final int[][] KNIGHT_TABLE = {
            { -50, -40, -30, -30, -30, -30, -40, -50 },
            { -40, -20, 0, 0, 0, 0, -20, -40 },
            { -30, 0, 10, 15, 15, 10, 0, -30 },
            { -30, 5, 15, 20, 20, 15, 5, -30 },
            { -30, 0, 15, 20, 20, 15, 0, -30 },
            { -30, 5, 10, 15, 15, 10, 5, -30 },
            { -40, -20, 0, 5, 5, 0, -20, -40 },
            { -50, -40, -30, -30, -30, -30, -40, -50 }
    };

    private long startTime;
    private boolean timeUp;

    @Override
    public AIMove calculateBestMove(Game game, boolean isWhite) {
        startTime = System.currentTimeMillis();
        timeUp = false;

        AIMove bestMove = null;
        int bestScore = isWhite ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        // Iterative deepening for better time management
        for (int depth = 1; depth <= DEFAULT_DEPTH && !timeUp; depth++) {
            AIMove currentBest = findBestMoveAtDepth(game, isWhite, depth);
            if (currentBest != null && !timeUp) {
                bestMove = currentBest;
                bestScore = currentBest.getEvaluationScore();
            }
        }

        return bestMove;
    }

    private AIMove findBestMoveAtDepth(Game game, boolean isWhite, int depth) {
        List<AIMove> allMoves = generateAllPossibleMoves(game, isWhite);
        if (allMoves.isEmpty()) {
            return null;
        }

        AIMove bestMove = null;
        int bestScore = isWhite ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (AIMove move : allMoves) {
            if (timeUp)
                break;

            // Create a copy of the game to simulate the move
            Game gameCopy = createGameCopy(game);
            gameCopy.move(move.getFrom(), move.getTo(), move.getPromotion());

            int score = minimax(gameCopy, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, !isWhite);

            if (isWhite) {
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new AIMove(move.getFrom(), move.getTo(), move.getPromotion(), score);
                }
            } else {
                if (score < bestScore) {
                    bestScore = score;
                    bestMove = new AIMove(move.getFrom(), move.getTo(), move.getPromotion(), score);
                }
            }
        }

        return bestMove;
    }

    private int minimax(Game game, int depth, int alpha, int beta, boolean maximizingPlayer) {
        // Check time limit
        if (System.currentTimeMillis() - startTime > MAX_THINKING_TIME_MS) {
            timeUp = true;
            return evaluatePosition(game);
        }

        // Base case: leaf node
        if (depth == 0 || game.isGameOver()) {
            return evaluatePosition(game);
        }

        List<AIMove> moves = generateAllPossibleMoves(game, maximizingPlayer);
        if (moves.isEmpty()) {
            // No legal moves - checkmate or stalemate
            if (game.inCheck(maximizingPlayer)) {
                return maximizingPlayer ? -KING_VALUE - depth : KING_VALUE + depth;
            } else {
                return 0; // Stalemate
            }
        }

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (AIMove move : moves) {
                if (timeUp)
                    break;

                Game gameCopy = createGameCopy(game);
                gameCopy.move(move.getFrom(), move.getTo(), move.getPromotion());

                int eval = minimax(gameCopy, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);

                if (beta <= alpha) {
                    break; // Alpha-beta pruning
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (AIMove move : moves) {
                if (timeUp)
                    break;

                Game gameCopy = createGameCopy(game);
                gameCopy.move(move.getFrom(), move.getTo(), move.getPromotion());

                int eval = minimax(gameCopy, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                if (beta <= alpha) {
                    break; // Alpha-beta pruning
                }
            }
            return minEval;
        }
    }

    private int evaluatePosition(Game game) {
        if (game.isGameOver()) {
            if (game.inCheck(true)) {
                return -KING_VALUE; // White is checkmated
            } else if (game.inCheck(false)) {
                return KING_VALUE; // Black is checkmated
            } else {
                return 0; // Stalemate
            }
        }

        int score = 0;

        // Material and positional evaluation
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = game.board().get(pos);

                if (piece != null) {
                    int pieceValue = getPieceValue(piece);
                    int positionalValue = getPositionalValue(piece, pos);

                    if (piece.isWhite()) {
                        score += pieceValue + positionalValue;
                    } else {
                        score -= pieceValue + positionalValue;
                    }
                }
            }
        }

        // King safety evaluation
        score += evaluateKingSafety(game, true) - evaluateKingSafety(game, false);

        return score;
    }

    private int getPieceValue(Piece piece) {
        return switch (piece.getSymbol()) {
            case "P" -> PAWN_VALUE;
            case "N" -> KNIGHT_VALUE;
            case "B" -> BISHOP_VALUE;
            case "R" -> ROOK_VALUE;
            case "Q" -> QUEEN_VALUE;
            case "K" -> KING_VALUE;
            default -> 0;
        };
    }

    private int getPositionalValue(Piece piece, Position pos) {
        int row = pos.getRow();
        int col = pos.getColumn();

        // Flip row for black pieces (they use inverted table)
        if (!piece.isWhite()) {
            row = 7 - row;
        }

        return switch (piece.getSymbol()) {
            case "P" -> PAWN_TABLE[row][col];
            case "N" -> KNIGHT_TABLE[row][col];
            case "B" -> getBishopPositionalValue(row, col);
            case "R" -> getRookPositionalValue(row, col);
            case "Q" -> getQueenPositionalValue(row, col);
            case "K" -> getKingPositionalValue(row, col);
            default -> 0;
        };
    }

    private int getBishopPositionalValue(int row, int col) {
        // Bishops prefer long diagonals and central squares
        if ((row == 3 || row == 4) && (col == 3 || col == 4))
            return 10;
        if (row >= 2 && row <= 5 && col >= 2 && col <= 5)
            return 5;
        return 0;
    }

    private int getRookPositionalValue(int row, int col) {
        // Rooks prefer open files and 7th rank
        int score = 0;
        if (row == 1)
            score += 10; // 7th rank for white (2nd rank for black after flip)
        return score;
    }

    private int getQueenPositionalValue(int row, int col) {
        // Queen development penalty in opening
        if (row == 0)
            return -10; // Back rank
        return 0;
    }

    private int getKingPositionalValue(int row, int col) {
        // King safety - prefer castled position
        if (row == 7 && (col == 1 || col == 2 || col == 6))
            return 20;
        if (row == 7)
            return 10;
        return -Math.abs(4 - col) * 2; // Penalty for king in center
    }

    private int evaluateKingSafety(Game game, boolean isWhite) {
        Position kingPos = findKing(game, isWhite);
        if (kingPos == null)
            return -1000; // King captured

        int safety = 0;

        // Penalty for exposed king
        if (game.inCheck(isWhite)) {
            safety -= 50;
        }

        // Bonus for castling
        if (isKingCastled(kingPos, isWhite)) {
            safety += 30;
        }

        return safety;
    }

    private Position findKing(Game game, boolean isWhite) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = game.board().get(pos);
                if (piece instanceof King && piece.isWhite() == isWhite) {
                    return pos;
                }
            }
        }
        return null;
    }

    private boolean isKingCastled(Position kingPos, boolean isWhite) {
        int expectedRow = isWhite ? 7 : 0;
        return kingPos.getRow() == expectedRow &&
                (kingPos.getColumn() == 2 || kingPos.getColumn() == 6);
    }

    private List<AIMove> generateAllPossibleMoves(Game game, boolean isWhite) {
        List<AIMove> moves = new ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position from = new Position(row, col);
                Piece piece = game.board().get(from);

                if (piece != null && piece.isWhite() == isWhite) {
                    List<Position> legalMoves = game.legalMovesFrom(from);

                    for (Position to : legalMoves) {
                        Character promotion = null;
                        if (piece instanceof Pawn && game.isPromotion(from, to)) {
                            promotion = 'Q'; // Always promote to queen
                        }

                        moves.add(new AIMove(from, to, promotion, 0));
                    }
                }
            }
        }

        return moves;
    }

    private Game createGameCopy(Game original) {
        return original.createCopy();
    }

    @Override
    public String getDifficultyName() {
        return "Difícil";
    }

    @Override
    public long getMaxThinkingTime() {
        return MAX_THINKING_TIME_MS;
    }
}
