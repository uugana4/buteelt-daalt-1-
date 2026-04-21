package edu.csa311.flashcards.achievement;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Accumulates per-round statistics and evaluates the rules that award
 * {@link AchievementType achievements}.
 *
 * <p>Lifecycle:</p>
 * <ol>
 *   <li>Call {@link #startRound()} at the beginning of a round.</li>
 *   <li>Call {@link #recordAttempt(boolean, long)} after each answer, passing the
 *       correctness flag and elapsed time in nanoseconds.</li>
 *   <li>Call {@link #endRound(List)} at the end of the round to obtain the set
 *       of achievements earned by the state created during the round.</li>
 * </ol>
 *
 * <p>The tracker keeps the set of achievements that have already been awarded
 * so that each one fires at most once per study session.</p>
 */
public final class AchievementTracker {

    /** Threshold used by {@link AchievementType#SPEED}, expressed in nanoseconds. */
    static final long SPEED_THRESHOLD_NANOS = 5L * 1_000_000_000L;

    /** Threshold used by {@link AchievementType#REPEAT}. */
    static final int REPEAT_THRESHOLD = 5;

    /** Threshold used by {@link AchievementType#CONFIDENT}. */
    static final int CONFIDENT_THRESHOLD = 3;

    private final Set<AchievementType> earned = EnumSet.noneOf(AchievementType.class);

    private int roundAttempts;
    private int roundCorrect;
    private long roundTotalNanos;

    /** Creates a tracker with no recorded attempts or earned achievements. */
    public AchievementTracker() {
    }

    /**
     * Resets the per-round counters. Should be called once before each round.
     */
    public void startRound() {
        roundAttempts = 0;
        roundCorrect = 0;
        roundTotalNanos = 0L;
    }

    /**
     * Records a single answer during the current round.
     *
     * @param correct      whether the answer was correct
     * @param elapsedNanos how long the learner took to answer, in nanoseconds
     */
    public void recordAttempt(boolean correct, long elapsedNanos) {
        if (elapsedNanos < 0) {
            throw new IllegalArgumentException("elapsedNanos must be non-negative");
        }
        roundAttempts++;
        if (correct) {
            roundCorrect++;
        }
        roundTotalNanos += elapsedNanos;
    }

    /**
     * Evaluates all achievement rules given the state at the end of the round and
     * returns those that were freshly earned in <em>this</em> round.
     *
     * @param allStatuses the full list of card statuses at the end of the round
     * @return the subset of achievements newly earned during this round
     */
    public Set<AchievementType> endRound(List<CardStatus> allStatuses) {
        Objects.requireNonNull(allStatuses, "allStatuses");
        Set<AchievementType> newlyEarned = EnumSet.noneOf(AchievementType.class);

        if (roundAttempts > 0 && isSpeedEarned()) {
            maybeAward(AchievementType.SPEED, newlyEarned);
        }
        if (roundAttempts > 0 && roundCorrect == roundAttempts) {
            maybeAward(AchievementType.CORRECT, newlyEarned);
        }
        if (anyCardAttemptedMoreThan(allStatuses, REPEAT_THRESHOLD)) {
            maybeAward(AchievementType.REPEAT, newlyEarned);
        }
        if (anyCardCorrectAtLeast(allStatuses, CONFIDENT_THRESHOLD)) {
            maybeAward(AchievementType.CONFIDENT, newlyEarned);
        }
        return newlyEarned;
    }

    /**
     * Reports every achievement earned so far across all rounds.
     *
     * @return an unmodifiable view of every achievement earned so far in the
     *         session
     */
    public Set<AchievementType> getEarned() {
        return EnumSet.copyOf(earned.isEmpty() ? EnumSet.noneOf(AchievementType.class) : earned);
    }

    private boolean isSpeedEarned() {
        long avg = roundTotalNanos / roundAttempts;
        return avg < SPEED_THRESHOLD_NANOS;
    }

    private void maybeAward(AchievementType type, Set<AchievementType> newlyEarned) {
        if (earned.add(type)) {
            newlyEarned.add(type);
        }
    }

    private static boolean anyCardAttemptedMoreThan(List<CardStatus> statuses, int threshold) {
        for (CardStatus s : statuses) {
            if (s.getTotalAttempts() > threshold) {
                return true;
            }
        }
        return false;
    }

    private static boolean anyCardCorrectAtLeast(List<CardStatus> statuses, int threshold) {
        for (CardStatus s : statuses) {
            if (s.getCorrectCount() >= threshold) {
                return true;
            }
        }
        return false;
    }
}
