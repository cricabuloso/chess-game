package controller.ai;

/**
 * Factory class for creating different AI difficulty implementations.
 * Follows the Factory pattern to encapsulate AI creation logic.
 */
public class AIFactory {

    public enum DifficultyLevel {
        EASY("Fácil"),
        HARD("Difícil");

        private final String displayName;

        DifficultyLevel(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Creates an AI instance based on the specified difficulty level.
     * 
     * @param difficulty The desired difficulty level
     * @return ChessAI implementation for the specified difficulty
     * @throws IllegalArgumentException if difficulty is null
     */
    public static ChessAI createAI(DifficultyLevel difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty level cannot be null");
        }

        return switch (difficulty) {
            case EASY -> new EasyAI();
            case HARD -> new HardAI();
        };
    }

    /**
     * Creates an AI instance based on the display name.
     * 
     * @param difficultyName The display name of the difficulty
     * @return ChessAI implementation for the specified difficulty
     * @throws IllegalArgumentException if no matching difficulty is found
     */
    public static ChessAI createAI(String difficultyName) {
        for (DifficultyLevel level : DifficultyLevel.values()) {
            if (level.getDisplayName().equals(difficultyName)) {
                return createAI(level);
            }
        }
        throw new IllegalArgumentException("Unknown difficulty: " + difficultyName);
    }

    /**
     * Returns all available difficulty levels.
     */
    public static DifficultyLevel[] getAllDifficulties() {
        return DifficultyLevel.values();
    }
}
