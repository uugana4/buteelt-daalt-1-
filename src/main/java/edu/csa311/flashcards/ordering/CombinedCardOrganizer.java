package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import edu.csa311.flashcards.cards.CardStatus;

/**
 * Composite organizer that applies several {@link CardOrganizer} strategies in
 * sequence. The output of one organizer becomes the input of the next.
 *
 * <p>This is the mechanism used to combine, e.g., a prioritization strategy with a
 * repetition strategy.</p>
 */
public final class CombinedCardOrganizer implements CardOrganizer {

    private final List<CardOrganizer> organizers;

    /**
     * Creates a composite organizer that applies the given strategies in order.
     *
     * @param organizers the organizers to apply, in the order they should run
     */
    public CombinedCardOrganizer(List<CardOrganizer> organizers) {
        Objects.requireNonNull(organizers, "organizers");
        this.organizers = List.copyOf(organizers);
    }

    @Override
    public List<CardStatus> reorganize(List<CardStatus> cards) {
        List<CardStatus> current = new ArrayList<>(cards);
        for (CardOrganizer organizer : organizers) {
            current = organizer.reorganize(current);
        }
        return current;
    }
}
