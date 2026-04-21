package edu.csa311.flashcards.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;

import edu.csa311.flashcards.achievement.AchievementTracker;
import edu.csa311.flashcards.achievement.AchievementType;
import edu.csa311.flashcards.cards.Card;
import edu.csa311.flashcards.cards.CardDeck;
import edu.csa311.flashcards.cards.CardStatus;

/**
 * Text-based study UI. Drives the deck to completion by asking questions,
 * accepting answers from the user, and reporting correctness and achievements.
 *
 * <p>This class is intentionally I/O-oriented; it does not own any domain logic
 * beyond deciding when to call into {@link CardDeck} and
 * {@link AchievementTracker}.</p>
 */
public final class TextUI {

    private final BufferedReader in;
    private final PrintStream out;
    private final boolean invertCards;

    /**
     * Creates a UI bound to explicit streams. Useful for testing.
     *
     * @param in          source of answers, one per line
     * @param out         destination for questions and feedback
     * @param invertCards whether to swap each card's question and answer
     */
    public TextUI(BufferedReader in, PrintStream out, boolean invertCards) {
        this.in = Objects.requireNonNull(in, "in");
        this.out = Objects.requireNonNull(out, "out");
        this.invertCards = invertCards;
    }

    /**
     * Convenience constructor that binds the UI to {@code System.in} /
     * {@code System.out}.
     *
     * @param invertCards whether to swap each card's question and answer
     */
    public TextUI(boolean invertCards) {
        this(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
             System.out,
             invertCards);
    }

    /**
     * Runs the study loop until the deck is finished or the user exits by
     * submitting an empty answer or end-of-input.
     *
     * @param deck    the deck to study
     * @param tracker the achievement tracker that records per-round stats
     */
    public void studyCards(CardDeck deck, AchievementTracker tracker) {
        Objects.requireNonNull(deck, "deck");
        Objects.requireNonNull(tracker, "tracker");

        out.println("Welcome to Flashcards!");
        out.println("Type your answer and press Enter. Submit an empty line to quit.");

        int lastRound = 0;
        tracker.startRound();
        while (deck.hasNext()) {
            if (deck.getRoundNumber() != lastRound) {
                if (lastRound != 0) {
                    announceAchievements(tracker.endRound(deck.getAllStatuses()));
                    tracker.startRound();
                }
                lastRound = deck.getRoundNumber();
                out.println();
                out.println("--- Round " + lastRound + " ---");
            }

            CardStatus status = deck.next();
            boolean keepGoing = askOne(status, tracker);
            if (!keepGoing) {
                out.println();
                out.println("See you soon!");
                return;
            }
        }

        announceAchievements(tracker.endRound(deck.getAllStatuses()));
        out.println();
        out.println("All done. Great work!");
    }

    private boolean askOne(CardStatus status, AchievementTracker tracker) {
        Card card = invertCards ? status.getCard().inverted() : status.getCard();
        out.println();
        out.print(card.getQuestion() + " -> ");
        out.flush();

        long start = System.nanoTime();
        String answer;
        try {
            answer = in.readLine();
        } catch (IOException e) {
            out.println();
            out.println("I/O error: " + e.getMessage());
            return false;
        }
        long elapsed = System.nanoTime() - start;

        if (answer == null || answer.isEmpty()) {
            return false;
        }

        boolean correct = answer.trim().equalsIgnoreCase(card.getAnswer().trim());
        status.recordAttempt(correct, System.nanoTime());
        tracker.recordAttempt(correct, elapsed);

        if (correct) {
            out.println(" ** Correct! **");
        } else {
            out.println(" __ Wrong! The answer was: " + card.getAnswer() + " __");
        }
        return true;
    }

    private void announceAchievements(Set<AchievementType> newlyEarned) {
        for (AchievementType type : newlyEarned) {
            out.println();
            out.println("*** Achievement unlocked: " + type.getDisplayName()
                + " - " + type.getDescription() + " ***");
        }
    }
}
