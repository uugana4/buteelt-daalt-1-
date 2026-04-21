package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Returns the cards in random order. Corresponds to the {@code --order random}
 * command-line option and is the default study order.
 */
public final class CardShuffler implements CardOrganizer {

    private final Random random;

    /** Creates a shuffler backed by a fresh {@link Random} instance. */
    public CardShuffler() {
        this(new Random());
    }

    /**
     * Deterministic constructor for reproducible tests.
     *
     * @param random the source of randomness
     */
    public CardShuffler(Random random) {
        this.random = random;
    }

    @Override
    public List<CardStatus> reorganize(List<CardStatus> cards) {
        List<CardStatus> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled, random);
        return shuffled;
    }
}
