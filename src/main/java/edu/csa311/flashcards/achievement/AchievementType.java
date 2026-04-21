package edu.csa311.flashcards.achievement;

/**
 * Identifies the different achievements a learner can earn during a study
 * session.
 *
 * <p>The evaluation logic for each achievement lives in
 * {@link AchievementTracker}, which keeps this enum a plain data type.</p>
 */
public enum AchievementType {

    /** Average answer time in the latest round was strictly less than five seconds per card. */
    SPEED("Speedy", "Average answer time under 5 seconds in a round"),

    /** Every question in the latest round was answered correctly. */
    CORRECT("Perfect Round", "All questions answered correctly in the latest round"),

    /** At least one card has been attempted more than five times in total. */
    REPEAT("Repeat Offender", "Answered the same card more than 5 times"),

    /** At least one card has been answered correctly at least three times in total. */
    CONFIDENT("Confident", "Answered the same card correctly at least 3 times");

    private final String displayName;
    private final String description;

    AchievementType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Returns the short human-readable name used when announcing this
     * achievement.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns a one-line description of what the learner did to earn this
     * achievement.
     *
     * @return the description string
     */
    public String getDescription() {
        return description;
    }
}
