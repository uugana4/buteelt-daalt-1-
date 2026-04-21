package edu.csa311.flashcards.achievement;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import edu.csa311.flashcards.cards.Card;
import edu.csa311.flashcards.cards.CardStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AchievementTrackerTest {

    private static final long ONE_SECOND = 1_000_000_000L;
    private static final long SIX_SECONDS = 6 * ONE_SECOND;

    private static CardStatus status(String q, int correct, int incorrect) {
        CardStatus s = new CardStatus(new Card(q, q + "-ans"));
        long t = 0L;
        for (int i = 0; i < correct; i++) {
            s.recordAttempt(true, ++t);
        }
        for (int i = 0; i < incorrect; i++) {
            s.recordAttempt(false, ++t);
        }
        return s;
    }

    @Test
    void speedEarnedWhenAverageIsUnderFiveSeconds() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        t.recordAttempt(false, 2 * ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of());
        assertTrue(earned.contains(AchievementType.SPEED));
    }

    @Test
    void speedNotEarnedWhenAverageIsAtLeastFiveSeconds() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, SIX_SECONDS);
        Set<AchievementType> earned = t.endRound(List.of());
        assertFalse(earned.contains(AchievementType.SPEED));
    }

    @Test
    void correctEarnedWhenAllRoundAttemptsAreCorrect() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        t.recordAttempt(true, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of());
        assertTrue(earned.contains(AchievementType.CORRECT));
    }

    @Test
    void correctNotEarnedIfAnyAnswerWasWrong() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        t.recordAttempt(false, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of());
        assertFalse(earned.contains(AchievementType.CORRECT));
    }

    @Test
    void repeatEarnedWhenCardAnsweredMoreThanFiveTimes() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(false, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of(status("A", 2, 4)));
        assertTrue(earned.contains(AchievementType.REPEAT));
    }

    @Test
    void repeatNotEarnedAtExactlyFiveAttempts() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(false, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of(status("A", 2, 3)));
        assertFalse(earned.contains(AchievementType.REPEAT));
    }

    @Test
    void confidentEarnedAtThreeCorrectAnswers() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of(status("A", 3, 0)));
        assertTrue(earned.contains(AchievementType.CONFIDENT));
    }

    @Test
    void confidentNotEarnedBelowThreshold() {
        AchievementTracker t = new AchievementTracker();
        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        Set<AchievementType> earned = t.endRound(List.of(status("A", 2, 0)));
        assertFalse(earned.contains(AchievementType.CONFIDENT));
    }

    @Test
    void achievementsOnlyFireOncePerSession() {
        AchievementTracker t = new AchievementTracker();

        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        t.recordAttempt(true, ONE_SECOND);
        Set<AchievementType> first = t.endRound(List.of());
        assertTrue(first.contains(AchievementType.CORRECT));
        assertTrue(first.contains(AchievementType.SPEED));

        t.startRound();
        t.recordAttempt(true, ONE_SECOND);
        Set<AchievementType> second = t.endRound(List.of());
        assertEquals(Set.of(), second);
    }
}
