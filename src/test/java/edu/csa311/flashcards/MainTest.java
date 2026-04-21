package edu.csa311.flashcards;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    private ByteArrayOutputStream outBuf;
    private ByteArrayOutputStream errBuf;

    @BeforeEach
    void redirect() {
        outBuf = new ByteArrayOutputStream();
        errBuf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outBuf, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(errBuf, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restore() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    private Path writeDeck(Path dir) throws IOException {
        Path file = dir.resolve("deck.csv");
        Files.writeString(file, "2+2, 4\n");
        return file;
    }

    @Test
    void helpFlagShowsUsageAndExitsZero() {
        int rc = Main.run(new String[]{"--help"});
        assertEquals(0, rc);
        assertTrue(outBuf.toString(StandardCharsets.UTF_8).contains("flashcard <cards-file>"));
    }

    @Test
    void helpTakesPriorityOverInvalidOptions() {
        int rc = Main.run(new String[]{"--help", "--order", "nonsense"});
        assertEquals(0, rc);
    }

    @Test
    void rejectsMissingCardsFileArgument() {
        int rc = Main.run(new String[0]);
        assertEquals(Main.EXIT_USAGE, rc);
    }

    @Test
    void rejectsNonexistentCardsFile() {
        int rc = Main.run(new String[]{"/nonexistent/deck.csv"});
        assertEquals(Main.EXIT_USAGE, rc);
    }

    @Test
    void rejectsInvalidOrder(@TempDir Path dir) throws IOException {
        Path deck = writeDeck(dir);
        int rc = Main.run(new String[]{deck.toString(), "--order", "bogus"});
        assertEquals(Main.EXIT_USAGE, rc);
        assertTrue(errBuf.toString(StandardCharsets.UTF_8).contains("invalid --order"));
    }

    @Test
    void rejectsNegativeRepetitions(@TempDir Path dir) throws IOException {
        Path deck = writeDeck(dir);
        int rc = Main.run(new String[]{deck.toString(), "--repetitions", "-3"});
        assertEquals(Main.EXIT_USAGE, rc);
    }

    @Test
    void rejectsNonNumericRepetitions(@TempDir Path dir) throws IOException {
        Path deck = writeDeck(dir);
        int rc = Main.run(new String[]{deck.toString(), "--repetitions", "abc"});
        assertEquals(Main.EXIT_USAGE, rc);
    }

    @Test
    void runsToCompletionOnEmptyInput(@TempDir Path dir) throws IOException {
        Path deck = writeDeck(dir);
        System.setIn(new ByteArrayInputStream("\n".getBytes(StandardCharsets.UTF_8)));
        int rc = Main.run(new String[]{deck.toString()});
        assertEquals(0, rc);
    }
}
