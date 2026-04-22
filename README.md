# Flashcards — CSA311 Бие даалт №1

Flashcard сургалтын командын мөрийн систем. Java 17 + Maven дээр бичсэн.

## Бэлтгэл

Java 17+ ба Maven 3.9+ суусан байх ёстой.

macOS-д Homebrew-ээр OpenJDK суурилуулж, `JAVA_HOME`-г тохируулах:

```bash
brew install openjdk maven
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
```

Шалгалт:

```bash
java -version
mvn -v
```

## Угсрах

```bash
cd flashcards-java
mvn clean package
```

Амжилттай гүйцэтгэсний дараа `target/flashcards-1.0.0-all.jar` (fat JAR) үүснэ.

## Ажиллуулах

```bash
# үндсэн ажиллагаа (--order default нь random, --repetitions default нь 1)
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv

# Task 1 — recent-mistakes-first sorter, 2 удаа зөв хариулахыг шаардана
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv --order recent-mistakes-first --repetitions 2

# илүү олон удаа буруу хариулсан картуудыг эхэнд тавина
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv --order worst-first

# асуулт, хариултыг сольж харуулна
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv --invertCards

# тусламж
java -jar target/flashcards-1.0.0-all.jar --help
```

Карт гарч ирэхэд хариултаа бичээд Enter дарна. Гарахдаа асуултын хариуд
хоосон мөр оруулна.

## Тест

```bash
mvn test
```

JUnit 5 дээр бичсэн 26 тест бүгд өнгөрнө.

## `mvn site`

PDF-ийн шаардлагын дагуу ажиллана. Checkstyle болон Javadoc тайлан үүсгэж,
`target/site/index.html`-аас харах боломжтой.

```bash
mvn site
open target/site/index.html     # macOS-д
```

## CLI тохиргоо

```
flashcard <cards-file> [options]

Options:
  --help                 Тусламжийн мэдээлэл
  --order <order>        random | worst-first | recent-mistakes-first (default: random)
  --repetitions <num>    Нэг картыг зөв N удаа хариулахыг шаардана (default: 1)
  --invertCards          Асуулт, хариултыг сольж харуулна (default: false)
```

Буруу утга өгсөн (жишээ нь `--order abc`, `--repetitions -3`, байхгүй файл)
тохиолдолд тодорхой алдааны мэдэгдэл хэвлэж, exit code 2-оор гарна.
`--help` өгсөн бол бусад флагийг үл хайхран тусламжийг л харуулж 0-оор
гарна.

## Cards-file-ын формат

Нэг мөрөнд нэг карт, асуулт болон хариултыг таслалаар тусгаарлана. `#`-ээр
эхэлсэн мөр болон хоосон мөр нь comment. Дотор нь жинхэнэ таслал
оруулахдаа `\,` гэж бичнэ.

```
2 + 2, 4
Монгол улсын нийслэл, Улаанбаатар
```

Жишээ сан `cards/sample.csv` дотор байна.

## Даалгавар ↔ кодын харгалзаа

- **Даалгавар 1** — `CardOrganizer` interface болон `RecentMistakesFirstSorter`:
  - [`ordering/CardOrganizer.java`](src/main/java/edu/csa311/flashcards/ordering/CardOrganizer.java)
  - [`ordering/RecentMistakesFirstSorter.java`](src/main/java/edu/csa311/flashcards/ordering/RecentMistakesFirstSorter.java)
- **Даалгавар 2** — CLI сонголтууд: [`Main.java`](src/main/java/edu/csa311/flashcards/Main.java) (Apache Commons CLI ашигласан)
- **Даалгавар 3** — Achievement-ууд:
  - [`achievement/AchievementType.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementType.java)
  - [`achievement/AchievementTracker.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementTracker.java)
