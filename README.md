# Flashcards CLI — CSA311 HW1

A tiny, well-tested flashcard learning system with a command-line interface,
built for CSA311 (Программ хангамжийн бүтээлт) Homework 1.

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

## What it does

Given a text file of cards, the program drills you on them round by round:
prints a question, waits for your answer, tells you whether you were right, and
loops until you have satisfied the configured repetition requirement. The
ordering strategy, repetition count, and question/answer direction are all
controlled from the command line.

```
$ java -jar target/flashcards-1.0.0-all.jar cards/sample.csv --order recent-mistakes-first --repetitions 2

Welcome to Flashcards!
Type your answer and press Enter. Submit an empty line to quit.

--- Round 1 ---

What does SRP stand for? -> Single Responsibility Principle
 ** Correct! **
...
```

## Build & run

Prerequisites: Java 17+ and Maven 3.9+.

```bash
mvn clean package                                              # compile, test, build a fat jar
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv     # run
mvn site                                                       # produce the HTML site with Checkstyle reports
```

## Command-line interface

```
flashcard <cards-file> [options]

Options:
  --help                 Show this help and exit
  --order <order>        Ordering strategy (default: "random")
                         [choices: "random", "worst-first", "recent-mistakes-first"]
  --repetitions <num>    How many times each card must be answered correctly
                         (positive integer; if omitted, each card is shown exactly
                         once regardless of correctness)
  --invertCards          Flip question and answer on each card. Default: false
```

Invalid options or arguments (unknown `--order`, non-numeric or negative
`--repetitions`, missing cards file, …) are rejected with a clear error message
and a non-zero exit code. Passing `--help` together with any other flag prints
the help and exits successfully, as required.

## Cards file format

A plain UTF-8 text file, one card per line, with the question and answer
separated by a comma. Lines starting with `#` and blank lines are comments.
A literal comma inside a field is written as `\,`.

```text
# A tiny design-patterns deck
What does SRP stand for?, Single Responsibility Principle
Which principle says "program to an interface\, not an implementation"?, Dependency inversion
```

## Architecture

```
edu.csa311.flashcards
├── Main                       # Command-line entry point (Apache Commons CLI)
├── cards
│   ├── Card                   # Immutable question/answer pair
│   ├── CardStatus             # Per-card attempt history
│   └── CardDeck               # Round-based iteration over cards
├── data
│   └── CardFileLoader         # CSV parser for the cards file
├── ordering
│   ├── CardOrganizer          # Strategy interface
│   ├── CardShuffler           # "random"
│   ├── MostMistakesFirstSorter# "worst-first"
│   ├── RecentMistakesFirstSorter   # "recent-mistakes-first" (Task 1)
│   ├── CardRepeater           # Filter backing --repetitions
│   └── CombinedCardOrganizer  # Composite that pipes organizers together
├── achievement
│   ├── AchievementType        # SPEED, CORRECT, REPEAT, CONFIDENT
│   └── AchievementTracker     # Evaluates rules after every round
└── ui
    └── TextUI                 # Interactive question/answer loop
```

Design notes:

* The ordering logic is fully encapsulated behind `CardOrganizer`. `Main.java`
  wires the selected strategies into a `CombinedCardOrganizer` (repetition
  filter first, prioritization second), so the UI layer does not know anything
  about ordering policies.
* `CardStatus` exposes only the derived counters (`getMistakeCount`,
  `getCorrectCount`, …) that organizers need; the raw attempt list is shared
  as an unmodifiable view to prevent accidental mutation.
* `AchievementTracker` keeps the set of already-awarded achievements so that
  each one fires at most once per session.
* `Main.run(String[])` returns an exit code instead of calling `System.exit`,
  which makes the CLI directly unit-testable.

## Task mapping

| PDF task | Where it lives |
|---|---|
| Task 1 — `RecentMistakesFirstSorter` implementing `CardOrganizer` | [`ordering/RecentMistakesFirstSorter.java`](src/main/java/edu/csa311/flashcards/ordering/RecentMistakesFirstSorter.java) |
| Task 2 — CLI with `--help`, `--order`, `--repetitions`, `--invertCards` | [`Main.java`](src/main/java/edu/csa311/flashcards/Main.java) (Apache Commons CLI via Maven) |
| Task 3 — Achievements `CORRECT`, `REPEAT`, `CONFIDENT` plus existing `SPEED` | [`achievement/AchievementType.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementType.java) & [`AchievementTracker.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementTracker.java) |
| Infrastructure — Maven, Checkstyle, GitHub Actions, `mvn site` | [`pom.xml`](pom.xml), [`checkstyle.xml`](checkstyle.xml), [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |

## Testing

```bash
mvn test
```

Covered: `RecentMistakesFirstSorter` stability and bucket ordering, the four
achievement rules, `CardFileLoader` edge cases (comments, escaped commas,
empty file), and the CLI argument parser (`--help`, invalid `--order`,
negative `--repetitions`, missing file, happy path).
