package edu.csa311.flashcards.cards;

import java.util.Objects;

/**
 * Immutable flashcard with a question and its corresponding answer.
 */
public final class Card {

    private final String question;
    private final String answer;

    /**
     * Creates a new card.
     *
     * @param question the prompt shown to the learner, must be non-null
     * @param answer   the expected response, must be non-null
     */
    public Card(String question, String answer) {
        this.question = Objects.requireNonNull(question, "question");
        this.answer = Objects.requireNonNull(answer, "answer");
    }

    /**
     * Returns the prompt shown to the learner.
     *
     * @return the prompt string
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Returns the response the learner is expected to provide.
     *
     * @return the answer string
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * Returns a new card with the question and answer swapped.
     * Used for the {@code --invertCards} option.
     *
     * @return a new card with swapped fields
     */
    public Card inverted() {
        return new Card(answer, question);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Card)) {
            return false;
        }
        Card other = (Card) o;
        return question.equals(other.question) && answer.equals(other.answer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(question, answer);
    }

    @Override
    public String toString() {
        return "Card[" + question + " => " + answer + "]";
    }
}
