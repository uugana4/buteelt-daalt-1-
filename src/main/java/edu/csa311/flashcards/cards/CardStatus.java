package edu.csa311.flashcards.cards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Tracks the history of answers for a single {@link Card} across study rounds.
 *
 * <p>Each recorded attempt captures whether the learner answered correctly and the
 * (relative) time the answer was given, allowing organizers to prioritize cards based
 * on recent mistakes, total mistake counts, and similar criteria.</p>
 */
public final class CardStatus {

    private final Card card;
    private final List<Attempt> attempts;

    /**
     * Creates a new status wrapper for the given card with an empty history.
     *
     * @param card the card being tracked
     */
    public CardStatus(Card card) {
        this.card = Objects.requireNonNull(card, "card");
        this.attempts = new ArrayList<>();
    }

    /**
     * Returns the card whose answer history is being tracked.
     *
     * @return the underlying card
     */
    public Card getCard() {
        return card;
    }

    /**
     * Records a single answer attempt for this card.
     *
     * @param correct       whether the learner answered correctly
     * @param timestampNanos monotonically increasing timestamp of the attempt
     *                       (for example, {@link System#nanoTime()})
     */
    public void recordAttempt(boolean correct, long timestampNanos) {
        attempts.add(new Attempt(correct, timestampNanos));
    }

    /**
     * Returns an unmodifiable view of all recorded attempts, in the order they occurred.
     *
     * @return the attempt history
     */
    public List<Attempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }

    /**
     * Returns how many answer attempts have been recorded in total.
     *
     * @return the total number of recorded attempts, correct or not
     */
    public int getTotalAttempts() {
        return attempts.size();
    }

    /**
     * Counts how many attempts were correct over the whole history.
     *
     * @return total number of correct attempts
     */
    public int getCorrectCount() {
        int count = 0;
        for (Attempt a : attempts) {
            if (a.correct()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts how many attempts were incorrect over the whole history.
     *
     * @return total number of incorrect attempts
     */
    public int getMistakeCount() {
        return attempts.size() - getCorrectCount();
    }

    /**
     * Returns the timestamp of the most recent incorrect answer, or {@code -1}
     * if no incorrect answer has ever been recorded.
     *
     * @return most recent mistake timestamp, or {@code -1}
     */
    public long getLastMistakeTimestamp() {
        for (int i = attempts.size() - 1; i >= 0; i--) {
            if (!attempts.get(i).correct()) {
                return attempts.get(i).timestampNanos();
            }
        }
        return -1L;
    }

    /**
     * A single answer attempt.
     *
     * @param correct        whether the attempt was correct
     * @param timestampNanos monotonic timestamp of the attempt
     */
    public record Attempt(boolean correct, long timestampNanos) { }
}
