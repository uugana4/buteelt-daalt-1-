package edu.csa311.flashcards.ordering;

import java.util.List;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Strategy interface that orders, and potentially filters, the cards presented in
 * the next round of a study session.
 *
 * <p>Implementations should be pure functions: they must not mutate the input
 * list or any of its elements, and should return a new list each time.</p>
 */
@FunctionalInterface
public interface CardOrganizer {

    /**
     * Orders / filters the provided cards for the next round.
     *
     * @param cards the card statuses to organize (never {@code null})
     * @return a new list containing the cards to present next, in study order;
     *         implementations may return a subset, possibly empty, of the input
     */
    List<CardStatus> reorganize(List<CardStatus> cards);
}
