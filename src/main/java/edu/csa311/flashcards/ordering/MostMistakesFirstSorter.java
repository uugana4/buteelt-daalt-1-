package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.List;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Orders cards so that those with the highest total number of incorrect answers
 * appear first. Corresponds to the {@code --order worst-first} command-line
 * option.
 *
 * <p>The sort is stable: cards with the same mistake count retain their original
 * relative order.</p>
 */
public final class MostMistakesFirstSorter implements CardOrganizer {

    /** Creates a sorter with no configurable state. */
    public MostMistakesFirstSorter() {
    }

    @Override
    public List<CardStatus> reorganize(List<CardStatus> cards) {
        List<CardStatus> result = new ArrayList<>(cards);
        result.sort((a, b) -> Integer.compare(b.getMistakeCount(), a.getMistakeCount()));
        return result;
    }
}
