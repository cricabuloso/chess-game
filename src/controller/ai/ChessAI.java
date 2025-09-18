package controller.ai;

import controller.Game;

/**
 * Chess AI interface defining the contract for AI difficulty levels.
 * Follows the Strategy pattern to allow different AI implementations.
 */
public interface ChessAI {

    /**
     * Calculate the best move for the given side.
     * 
     * @param game    Current game state
     * @param isWhite true if calculating for white, false for black
     * @return AIMove containing the best move found, or null if no moves available
     */
    AIMove calculateBestMove(Game game, boolean isWhite);

    /**
     * Get the display name of this AI difficulty level.
     */
    String getDifficultyName();

    /**
     * Get the maximum thinking time in milliseconds.
     */
    long getMaxThinkingTime();
}
