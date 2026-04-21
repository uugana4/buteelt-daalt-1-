package edu.csa311.flashcards.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import edu.csa311.flashcards.cards.Card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardFileLoaderTest {

    @Test
    void loadsSimpleCards(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("deck.csv");
        Files.writeString(file,
            "# A tiny deck\n"
            + "\n"
            + "Question 1, Answer 1\n"
            + "Question 2, Answer 2\n");

        List<Card> cards = CardFileLoader.load(file);

        assertEquals(List.of(
            new Card("Question 1", "Answer 1"),
            new Card("Question 2", "Answer 2")
        ), cards);
    }

    @Test
    void supportsEscapedCommas(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("deck.csv");
        Files.writeString(file, "Hello\\, world, A greeting\n");

        List<Card> cards = CardFileLoader.load(file);

        assertEquals(new Card("Hello, world", "A greeting"), cards.get(0));
    }

    @Test
    void rejectsEmptyFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("deck.csv");
        Files.writeString(file, "# only comments\n\n");

        assertThrows(IllegalArgumentException.class, () -> CardFileLoader.load(file));
    }

    @Test
    void rejectsLineWithoutSeparator(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("deck.csv");
        Files.writeString(file, "no comma here\n");

        assertThrows(IllegalArgumentException.class, () -> CardFileLoader.load(file));
    }
}
