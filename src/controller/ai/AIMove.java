package controller.ai;

import model.board.Position;

/**
 * Represents a chess move for AI calculations.
 * Immutable value object containing move information and evaluation score.
 */
public final class AIMove {

    private final Position from;
    private final Position to;
    private final Character promotion;
    private final int evaluationScore;

    public AIMove(Position from, Position to, Character promotion, int evaluationScore) {
        this.from = from;
        this.to = to;
        this.promotion = promotion;
        this.evaluationScore = evaluationScore;
    }

    public AIMove(Position from, Position to, int evaluationScore) {
        this(from, to, null, evaluationScore);
    }

    // Getters
    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Character getPromotion() {
        return promotion;
    }

    public int getEvaluationScore() {
        return evaluationScore;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(from).append(" -> ").append(to);
        if (promotion != null) {
            sb.append("=").append(promotion);
        }
        sb.append(" (score: ").append(evaluationScore).append(")");
        return sb.toString();
    }
}
