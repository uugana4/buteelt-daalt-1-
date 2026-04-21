package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.List;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Orders cards so that those answered incorrectly in the <em>last round</em>
 * appear first.
 *
 * <p>The reordering is <strong>stable</strong>: it does not change the relative
 * order of any pair of cards that are either both in the &quot;recent mistake&quot;
 * bucket or both not. If no card was answered incorrectly in the last round, the
 * input order is preserved as-is.</p>
 *
 * <p>A card is considered to have a &quot;recent mistake&quot; iff its most recent
 * attempt exists and was incorrect. A card that has never been attempted is
 * treated as <em>not</em> having a recent mistake.</p>
 *
 * <p>Corresponds to the {@code --order recent-mistakes-first} command-line
 * option.</p>
 */
public final class RecentMistakesFirstSorter implements CardOrganizer {

    /** Creates a sorter with no configurable state. */
    public RecentMistakesFirstSorter() {
    }

    @Override
    public List<CardStatus> reorganize(List<CardStatus> cards) {
        List<CardStatus> mistakes = new ArrayList<>();
        List<CardStatus> others = new ArrayList<>();
        for (CardStatus status : cards) {
            if (hasRecentMistake(status)) {
                mistakes.add(status);
            } else {
                others.add(status);
            }
        }
        List<CardStatus> result = new ArrayList<>(cards.size());
        result.addAll(mistakes);
        result.addAll(others);
        return result;
    }

    private static boolean hasRecentMistake(CardStatus status) {
        List<CardStatus.Attempt> attempts = status.getAttempts();
        if (attempts.isEmpty()) {
            return false;
        }
        return !attempts.get(attempts.size() - 1).correct();
    }
}
