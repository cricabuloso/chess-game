package controller.ai;

import controller.Game;
import model.board.Position;
import model.pieces.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/**
 * Easy AI implementation that makes simple tactical decisions.
 * Focuses on captures and basic positional play without deep calculation.
 */
public class EasyAI implements ChessAI {

    private static final int MAX_THINKING_TIME_MS = 500;
    private final Random random = new Random();

    // Piece values for material evaluation
    private static final int PAWN_VALUE = 100;
    private static final int KNIGHT_VALUE = 320;
    private static final int BISHOP_VALUE = 330;
    private static final int ROOK_VALUE = 500;
    private static final int QUEEN_VALUE = 900;
    private static final int KING_VALUE = 20000;

    @Override
    public AIMove calculateBestMove(Game game, boolean isWhite) {
        List<AIMove> allMoves = generateAllPossibleMoves(game, isWhite);
        if (allMoves.isEmpty()) {
            return null;
        }

        // Simple evaluation: prioritize captures, then central control
        int bestScore = Integer.MIN_VALUE;
        List<AIMove> bestMoves = new ArrayList<>();

        for (AIMove move : allMoves) {
            int score = evaluateMove(game, move, isWhite);

            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        // Add some randomness to avoid predictable play
        return bestMoves.get(random.nextInt(bestMoves.size()));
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
                            promotion = 'Q'; // Always promote to queen for simplicity
                        }

                        moves.add(new AIMove(from, to, promotion, 0));
                    }
                }
            }
        }

        return moves;
    }

    private int evaluateMove(Game game, AIMove move, boolean isWhite) {
        int score = 0;

        // Check if this move captures something
        Piece targetPiece = game.board().get(move.getTo());
        if (targetPiece != null) {
            score += getPieceValue(targetPiece);
        }

        // Bonus for moving to center squares
        score += getCenterBonus(move.getTo());

        // Small bonus for developing pieces (moving from back rank)
        Piece movingPiece = game.board().get(move.getFrom());
        if (movingPiece != null) {
            if (isWhite && move.getFrom().getRow() == 7 && move.getTo().getRow() < 7) {
                score += 10; // Development bonus for white
            } else if (!isWhite && move.getFrom().getRow() == 0 && move.getTo().getRow() > 0) {
                score += 10; // Development bonus for black
            }
        }

        // Penalty for moving the king early (unless castling)
        if (movingPiece instanceof King) {
            int colDiff = Math.abs(move.getTo().getColumn() - move.getFrom().getColumn());
            if (colDiff != 2) { // Not castling
                score -= 20;
            } else {
                score += 50; // Castling bonus
            }
        }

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

    private int getCenterBonus(Position position) {
        int row = position.getRow();
        int col = position.getColumn();

        // Central squares (e4, e5, d4, d5) get highest bonus
        if ((row == 3 || row == 4) && (col == 3 || col == 4)) {
            return 20;
        }

        // Extended center gets smaller bonus
        if (row >= 2 && row <= 5 && col >= 2 && col <= 5) {
            return 10;
        }

        return 0;
    }

    @Override
    public String getDifficultyName() {
        return "Fácil";
    }

    @Override
    public long getMaxThinkingTime() {
        return MAX_THINKING_TIME_MS;
    }
}
