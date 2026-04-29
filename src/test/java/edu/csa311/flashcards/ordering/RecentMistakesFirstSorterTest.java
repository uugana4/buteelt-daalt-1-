package edu.csa311.flashcards.ordering;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import edu.csa311.flashcards.cards.Card;
import edu.csa311.flashcards.cards.CardStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class RecentMistakesFirstSorterTest {

    private static CardStatus status(String q, boolean... attempts) {
        CardStatus s = new CardStatus(new Card(q, q + "-ans"));
        long t = 0L;
        for (boolean correct : attempts) {
            s.recordAttempt(correct, ++t);
        }
        return s;
    }

    private static List<String> questions(List<CardStatus> list) {
        List<String> out = new ArrayList<>();
        for (CardStatus s : list) {
            out.add(s.getCard().getQuestion());
        }
        return out;
    }

    @Test
    void cardsWithRecentMistakesComeFirst() {
        CardStatus a = status("A", true);
        CardStatus b = status("B", false);
        CardStatus c = status("C", true, false);
        CardStatus d = status("D");

        List<CardStatus> result = new RecentMistakesFirstSorter()
            .reorganize(List.of(a, b, c, d));

        assertEquals(List.of("C", "B", "A", "D"), questions(result));
    }

    @Test
    void mostRecentWrongAnswerComesFirstWithinMistakeBucket() {
        CardStatus a = new CardStatus(new Card("A", "A-ans"));
        CardStatus b = status("B", true);
        CardStatus c = new CardStatus(new Card("C", "C-ans"));
        CardStatus d = status("D", true);

        a.recordAttempt(false, 10L);
        c.recordAttempt(false, 50L);

        List<CardStatus> result = new RecentMistakesFirstSorter()
            .reorganize(List.of(a, b, c, d));

        assertEquals(List.of("C", "A", "B", "D"), questions(result));
    }

    @Test
    void orderingIsStableWhenRecentMistakeTimestampsAreEqual() {
        CardStatus a = new CardStatus(new Card("A", "A-ans"));
        CardStatus b = status("B", true);
        CardStatus c = new CardStatus(new Card("C", "C-ans"));
        CardStatus d = status("D", true);

        a.recordAttempt(false, 10L);
        c.recordAttempt(false, 10L);

        List<CardStatus> result = new RecentMistakesFirstSorter()
            .reorganize(List.of(a, b, c, d));

        assertEquals(List.of("A", "C", "B", "D"), questions(result));
    }

    @Test
    void unchangedWhenNoRecentMistakes() {
        CardStatus a = status("A", true);
        CardStatus b = status("B");
        CardStatus c = status("C", true, true);

        List<CardStatus> input = List.of(a, b, c);
        List<CardStatus> result = new RecentMistakesFirstSorter().reorganize(input);

        assertEquals(List.of("A", "B", "C"), questions(result));
    }

    @Test
    void returnsNewListAndDoesNotMutateInput() {
        CardStatus a = status("A", false);
        CardStatus b = status("B", true);
        List<CardStatus> input = new ArrayList<>(List.of(a, b));

        List<CardStatus> result = new RecentMistakesFirstSorter().reorganize(input);

        assertNotSame(input, result);
        assertEquals(List.of("A", "B"), questions(input));
    }

    @Test
    void lastAttemptIsWhatMatters() {
        CardStatus a = status("A", false, true);
        CardStatus b = status("B", true, false);

        List<CardStatus> result = new RecentMistakesFirstSorter()
            .reorganize(List.of(a, b));

        assertEquals(List.of("B", "A"), questions(result));
    }
}
