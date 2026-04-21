package edu.csa311.flashcards.cards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import edu.csa311.flashcards.ordering.CardOrganizer;

/**
 * A round-based deck of cards. Each round the deck consults the provided
 * {@link CardOrganizer} to decide which cards should be asked (and in what order)
 * for the <em>next</em> round.
 *
 * <p>The deck is <em>finished</em> when the organizer returns an empty list for
 * the upcoming round.</p>
 */
public final class CardDeck {

    private final CardOrganizer organizer;
    private final List<CardStatus> statuses;
    private List<CardStatus> currentRound;
    private int indexInRound;
    private int roundNumber;

    /**
     * Creates a deck from the supplied cards, organized by the given organizer.
     *
     * @param cards     the cards to study
     * @param organizer the ordering / filtering strategy
     */
    public CardDeck(List<Card> cards, CardOrganizer organizer) {
        Objects.requireNonNull(cards, "cards");
        this.organizer = Objects.requireNonNull(organizer, "organizer");
        this.statuses = new ArrayList<>(cards.size());
        for (Card c : cards) {
            this.statuses.add(new CardStatus(c));
        }
        this.currentRound = Collections.emptyList();
        this.indexInRound = 0;
        this.roundNumber = 0;
        prepareNextRound();
    }

    /**
     * Tests whether at least one more card remains to be asked.
     *
     * @return {@code true} if there is at least one more card to ask
     */
    public boolean hasNext() {
        if (indexInRound < currentRound.size()) {
            return true;
        }
        prepareNextRound();
        return indexInRound < currentRound.size();
    }

    /**
     * Returns the next card's status and advances the internal cursor.
     *
     * @return the next card's status
     * @throws IllegalStateException if there are no more cards
     */
    public CardStatus next() {
        if (!hasNext()) {
            throw new IllegalStateException("No more cards in deck");
        }
        return currentRound.get(indexInRound++);
    }

    /**
     * Exposes every card's status, in the original insertion order.
     *
     * @return all card statuses, including those already fully learned
     */
    public List<CardStatus> getAllStatuses() {
        return Collections.unmodifiableList(statuses);
    }

    /**
     * Reports which round is currently being asked.
     *
     * @return the 1-based index of the currently-active round
     */
    public int getRoundNumber() {
        return roundNumber;
    }

    private void prepareNextRound() {
        List<CardStatus> next = organizer.reorganize(statuses);
        if (next == null) {
            next = Collections.emptyList();
        }
        this.currentRound = next;
        this.indexInRound = 0;
        if (!next.isEmpty()) {
            this.roundNumber++;
        }
    }
}
