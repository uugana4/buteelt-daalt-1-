package edu.csa311.flashcards.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import edu.csa311.flashcards.cards.Card;

/**
 * Loads {@link Card} instances from a plain-text CSV file.
 *
 * <p>File format: one card per line, with the question and the answer separated by
 * a single comma. Leading/trailing whitespace around the question and answer is
 * trimmed. Lines that are blank or start with {@code #} are treated as comments and
 * ignored.</p>
 *
 * <p>Commas inside a field can be escaped with a backslash ({@code \,}).</p>
 *
 * <p>Example:</p>
 * <pre>
 * # A tiny design patterns deck
 * What does SRP stand for?, Single Responsibility Principle
 * What pattern encapsulates an algorithm?, Strategy
 * </pre>
 */
public final class CardFileLoader {

    private CardFileLoader() {
    }

    /**
     * Reads all cards from the given file.
     *
     * @param path the path to the card file
     * @return the parsed cards, in file order
     * @throws IOException           if the file cannot be read
     * @throws IllegalArgumentException if a line does not contain exactly one separator
     */
    public static List<Card> load(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        List<Card> cards = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                cards.add(parseLine(trimmed, lineNumber));
            }
        }
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("Card file '" + path + "' contains no cards");
        }
        return cards;
    }

    private static Card parseLine(String line, int lineNumber) {
        StringBuilder current = new StringBuilder();
        String question = null;
        boolean escape = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escape) {
                current.append(ch);
                escape = false;
                continue;
            }
            if (ch == '\\') {
                escape = true;
                continue;
            }
            if (ch == ',' && question == null) {
                question = current.toString().trim();
                current.setLength(0);
                continue;
            }
            current.append(ch);
        }
        String answer = current.toString().trim();
        if (question == null || question.isEmpty() || answer.isEmpty()) {
            throw new IllegalArgumentException(
                "Invalid card on line " + lineNumber + ": expected '<question>, <answer>'");
        }
        return new Card(question, answer);
    }
}
