package edu.csa311.flashcards;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import edu.csa311.flashcards.achievement.AchievementTracker;
import edu.csa311.flashcards.cards.Card;
import edu.csa311.flashcards.cards.CardDeck;
import edu.csa311.flashcards.data.CardFileLoader;
import edu.csa311.flashcards.ordering.CardOrganizer;
import edu.csa311.flashcards.ordering.CardRepeater;
import edu.csa311.flashcards.ordering.CardShuffler;
import edu.csa311.flashcards.ordering.CombinedCardOrganizer;
import edu.csa311.flashcards.ordering.MostMistakesFirstSorter;
import edu.csa311.flashcards.ordering.RecentMistakesFirstSorter;
import edu.csa311.flashcards.ui.TextUI;

/**
 * Command-line entry point for the flashcards application.
 *
 * <p>Usage:</p>
 * <pre>
 * flashcard &lt;cards-file&gt; [options]
 *
 * Options:
 *   --help                Show this help
 *   --order &lt;order&gt;       Ordering strategy (random | worst-first | recent-mistakes-first)
 *   --repetitions &lt;num&gt;   How many times each card must be answered correctly
 *   --invertCards         Swap question and answer on each card
 * </pre>
 */
public final class Main {

    /** Exit code used for any kind of argument or input validation problem. */
    static final int EXIT_USAGE = 2;

    private static final Set<String> VALID_ORDERS = Set.of("random", "worst-first", "recent-mistakes-first");

    private Main() {
    }

    /**
     * JVM entry point. Delegates to {@link #run(String[])} and propagates its
     * return value as the process exit code.
     *
     * @param args raw command-line arguments
     */
    public static void main(String[] args) {
        System.exit(run(args));
    }

    /**
     * Package-private entry point that returns an exit code instead of calling
     * {@link System#exit(int)}. Designed to be unit-testable.
     *
     * @param args raw command-line arguments
     * @return the exit code to hand back to the JVM
     */
    static int run(String[] args) {
        Options options = buildOptions();

        if (helpRequested(args)) {
            printHelp(options);
            return 0;
        }

        CommandLineParser parser = new DefaultParser();
        CommandLine cmd;
        try {
            cmd = parser.parse(options, args);
        } catch (ParseException e) {
            System.err.println("Error: " + e.getMessage());
            printHelp(options);
            return EXIT_USAGE;
        }

        List<String> positional = cmd.getArgList();
        if (positional.size() != 1) {
            System.err.println("Error: exactly one <cards-file> argument is required.");
            printHelp(options);
            return EXIT_USAGE;
        }

        Path cardsFile = Path.of(positional.get(0));
        if (!Files.isRegularFile(cardsFile)) {
            System.err.println("Error: cards file not found: " + cardsFile);
            return EXIT_USAGE;
        }

        String order = cmd.getOptionValue("order", "random");
        if (!VALID_ORDERS.contains(order)) {
            System.err.println("Error: invalid --order value '" + order + "'. "
                + "Choose one of: random, worst-first, recent-mistakes-first.");
            return EXIT_USAGE;
        }

        int repetitions;
        try {
            repetitions = parseRepetitions(cmd.getOptionValue("repetitions"));
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return EXIT_USAGE;
        }

        boolean invertCards = cmd.hasOption("invertCards");

        List<Card> cards;
        try {
            cards = CardFileLoader.load(cardsFile);
        } catch (IOException e) {
            System.err.println("Error: cannot read cards file: " + e.getMessage());
            return EXIT_USAGE;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return EXIT_USAGE;
        }

        CardOrganizer organizer = buildOrganizer(order, repetitions);
        CardDeck deck = new CardDeck(cards, organizer);
        AchievementTracker tracker = new AchievementTracker();

        new TextUI(invertCards).studyCards(deck, tracker);
        return 0;
    }

    private static Options buildOptions() {
        Options options = new Options();
        options.addOption(Option.builder()
            .longOpt("help")
            .desc("Show this help and exit")
            .build());
        options.addOption(Option.builder()
            .longOpt("order")
            .hasArg()
            .argName("order")
            .desc("The type of ordering to use (choices: random, worst-first, recent-mistakes-first). Default: random.")
            .build());
        options.addOption(Option.builder()
            .longOpt("repetitions")
            .hasArg()
            .argName("num")
            .desc("The number of times each card should be answered successfully. "
                + "If omitted, every card is presented exactly once regardless of correctness.")
            .build());
        options.addOption(Option.builder()
            .longOpt("invertCards")
            .desc("Flip question and answer for each card. Default: false.")
            .build());
        return options;
    }

    /**
     * Detects {@code --help} (or {@code -h}) even when combined with invalid
     * arguments. Per the spec, if {@code --help} is present we show the help and
     * exit regardless of other options.
     */
    private static boolean helpRequested(String[] args) {
        for (String a : args) {
            if ("--help".equals(a) || "-h".equals(a)) {
                return true;
            }
        }
        return false;
    }

    private static int parseRepetitions(String raw) {
        if (raw == null) {
            return 1;
        }
        int value;
        try {
            value = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("--repetitions must be a positive integer, got: " + raw);
        }
        if (value < 1) {
            throw new IllegalArgumentException("--repetitions must be at least 1, got: " + value);
        }
        return value;
    }

    private static CardOrganizer buildOrganizer(String order, int repetitions) {
        CardOrganizer prioritization = switch (order) {
            case "random" -> new CardShuffler();
            case "worst-first" -> new MostMistakesFirstSorter();
            case "recent-mistakes-first" -> new RecentMistakesFirstSorter();
            default -> throw new IllegalStateException("unreachable: order=" + order);
        };
        List<CardOrganizer> pipeline = new ArrayList<>();
        pipeline.add(new CardRepeater(repetitions));
        pipeline.add(prioritization);
        return new CombinedCardOrganizer(pipeline);
    }

    private static void printHelp(Options options) {
        HelpFormatter formatter = new HelpFormatter();
        formatter.setWidth(100);
        PrintWriter pw = new PrintWriter(System.out, true);
        pw.println("flashcard <cards-file> [options]");
        pw.println();
        pw.println("A simple flashcard learning system with a command-line interface.");
        pw.println();
        formatter.printOptions(pw, 100, options, 2, 4);
        pw.flush();
    }
}
