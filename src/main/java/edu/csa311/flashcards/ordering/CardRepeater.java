package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.List;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Filter that keeps only cards which have not yet been answered correctly the
 * required number of times. Backs the {@code --repetitions} option.
 *
 * <p>When the required count is {@code 1}, each card appears exactly once per
 * deck regardless of correctness (matching the HW specification: &quot;if not
 * provided, every card is presented once, regardless of the correctness of the
 * answer&quot;). This is achieved by returning <em>all</em> cards on the first
 * round and then filtering only those that have had <em>no</em> attempts.</p>
 */
public final class CardRepeater implements CardOrganizer {

    private final int requiredCorrect;

    /**
     * Creates a repeater that requires the given number of correct answers per card.
     *
     * @param requiredCorrect the number of times each card should be answered
     *                        correctly; must be at least {@code 1}
     */
    public CardRepeater(int requiredCorrect) {
        if (requiredCorrect < 1) {
            throw new IllegalArgumentException("requiredCorrect must be >= 1");
        }
        this.requiredCorrect = requiredCorrect;
    }

    @Override
    public List<CardStatus> reorganize(List<CardStatus> cards) {
        List<CardStatus> result = new ArrayList<>();
        for (CardStatus s : cards) {
            if (needsMoreAttempts(s)) {
                result.add(s);
            }
        }
        return result;
    }

    private boolean needsMoreAttempts(CardStatus s) {
        if (requiredCorrect == 1) {
            return s.getTotalAttempts() == 0;
        }
        return s.getCorrectCount() < requiredCorrect;
    }
}
