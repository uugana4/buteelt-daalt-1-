# Flashcards CLI — CSA311 Бие даалт №1

CSA311 (Программ хангамжийн бүтээлт) хичээлийн **Бие даалт №1**-ийн хүрээнд
Java дээр хэрэгжүүлсэн командын мөрийн flashcard сургах систем. Төсөл нь
бүрэн тесттэй, Maven дээр угсарч, GitHub Actions-д автоматаар шалгагдана.

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

## Програмын товч танилцуулга

Текст файлд бичигдсэн картуудыг ачаалж, хэрэглэгчээс асуулт тус бүрд хариулт
авч, зөв/буруу эсэхийг мэдэгдэн, заасан давталтын шаардлага хангагдтал
давтах интерактив сургалтын сесс явуулна. Картын дараалал (random /
worst-first / recent-mistakes-first), давталтын тоо болон асуулт–хариултыг
сольж үзүүлэх боломжийг командын мөрийн сонголтуудаар удирдана.

```
$ java -jar target/flashcards-1.0.0-all.jar cards/sample.csv --order recent-mistakes-first --repetitions 2

Welcome to Flashcards!
Type your answer and press Enter. Submit an empty line to quit.

--- Round 1 ---

2 + 2 -> 4
 ** Correct! **

Capital of Mongolia -> Ulan Bator
 __ Wrong! The answer was: Ulaanbaatar __
...
```

## Угсрах ба ажиллуулах

**Шаардлага:** Java 17+ ба Maven 3.9+.

```bash
mvn clean package                                              # компайл хийх, тест ажиллуулах, fat jar үүсгэх
java -jar target/flashcards-1.0.0-all.jar cards/sample.csv     # ажиллуулах
mvn site                                                       # Checkstyle тайлантай HTML site гаргах
```

## Командын мөрийн интерфейс

```
flashcard <cards-file> [options]

Options:
  --help                 Тусламжийн мэдээлэл харуулж гарна
  --order <order>        Зохион байгуулалтын төрөл (default: "random")
                         [сонголт: "random", "worst-first", "recent-mistakes-first"]
  --repetitions <num>    Нэг картыг зөв хэдэн удаа хариулах шаардлага (эерэг бүхэл тоо).
                         Тодорхойлохгүй бол карт бүр зөвхөн нэг удаа асуугдана.
  --invertCards          Картын асуулт ба хариултыг сольж харуулна. Default: false
```

Буруу сонголт эсвэл аргумент (тодорхойгүй `--order` утга, сөрөг эсвэл тоон
биш `--repetitions`, байхгүй cards-file г.м.) өгсөн тохиолдолд тодорхой
алдааны мэдэгдэл хэвлэж, 0-ээс ялгаатай exit code буцаана. `--help`-ийг
бусад сонголттой хослуулан өгсөн ч зөвхөн тусламжийн мэдээллийг харуулж
амжилттай гарна — PDF-ийн заасны дагуу.

## Cards-file-ын формат

Нэг мөрөнд нэг карт бичигдсэн UTF-8 текст файл, асуулт болон хариулт нь
таслалаар тусгаарлагдана. `#`-ээр эхэлсэн мөр болон хоосон мөрийг comment
гэж үзэж алгасана. Талбар доторх жинхэнэ таслалыг `\,`-ээр escape хийж
бичнэ.

```text
# Жишээ сангийн нэг хэсэг
2 + 2, 4
Монгол улсын нийслэл, Улаанбаатар
Нэг долоо хоногт хэдэн өдөр байдаг вэ?, 7
"Interface\, implementation биш" гэсэн зарчим, Dependency inversion
```

## Архитектур

```
edu.csa311.flashcards
├── Main                         # CLI entry point (Apache Commons CLI)
├── cards
│   ├── Card                     # Immutable асуулт/хариулт хос
│   ├── CardStatus               # Нэг картын хариултын түүх
│   └── CardDeck                 # Тойрог бүрээр карт гаргадаг iterator
├── data
│   └── CardFileLoader           # Cards-file-ын CSV parser
├── ordering
│   ├── CardOrganizer            # Strategy interface (Даалгавар 2)
│   ├── CardShuffler             # "random"
│   ├── MostMistakesFirstSorter  # "worst-first"
│   ├── RecentMistakesFirstSorter# "recent-mistakes-first" (Даалгавар 1)
│   ├── CardRepeater             # --repetitions-ийг шалгадаг filter
│   └── CombinedCardOrganizer    # Composite — organizer-уудыг pipeline болгоно
├── achievement
│   ├── AchievementType          # SPEED, CORRECT, REPEAT, CONFIDENT (Даалгавар 3)
│   └── AchievementTracker       # Тойрог бүрийн дараа дүрмүүдийг шалгана
└── ui
    └── TextUI                   # Асуулт–хариултын интерактив давталт
```

### Дизайны тэмдэглэл

* Зохион байгуулалтын логик бүхэлдээ `CardOrganizer` interface-ийн ард
  нуугдсан. `Main.java` нь сонгогдсон стратегиудыг `CombinedCardOrganizer`-
  д оруулж (эхлээд `CardRepeater` filter, дараа нь prioritization) угсрах
  тул UI давхарга дараалал яаж хийгдэж байгааг мэдэхгүй.
* `CardStatus` зөвхөн organizer-уудад хэрэгтэй deriv counter-уудыг
  (`getMistakeCount`, `getCorrectCount`, ...) нээлттэй болгоно. Хариултын
  raw жагсаалтыг unmodifiable view-гаар л өгч, санамсаргүй mutation-оос
  хамгаална.
* `AchievementTracker` нэгэнт олгосон achievement-уудын багцыг хадгалж,
  тэдгээр нь нэг сессийн турш зөвхөн нэг удаа л гарахыг баталгаажуулна.
* `Main.run(String[])` нь `System.exit` дуудахын оронд exit code-ийг
  буцаадаг тул CLI-г JUnit тестээр шууд шалгах боломжтой.

## PDF-ийн даалгавар ↔ кодын харгалзаа

| PDF даалгавар | Хэрэгжүүлсэн файл |
|---|---|
| **Даалгавар 1** — `RecentMistakesFirstSorter` нь `CardOrganizer`-ийг хэрэгжүүлнэ, өмнөх тойрогт буруу хариулсан картууд эхэнд, stable | [`ordering/RecentMistakesFirstSorter.java`](src/main/java/edu/csa311/flashcards/ordering/RecentMistakesFirstSorter.java) |
| **Даалгавар 2** — CLI `--help`, `--order`, `--repetitions`, `--invertCards` | [`Main.java`](src/main/java/edu/csa311/flashcards/Main.java) (Apache Commons CLI-г Maven-р нэмсэн) |
| **Даалгавар 3** — `CORRECT`, `REPEAT`, `CONFIDENT` achievement-ууд + одоогийн `SPEED` | [`achievement/AchievementType.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementType.java), [`AchievementTracker.java`](src/main/java/edu/csa311/flashcards/achievement/AchievementTracker.java) |
| **Инфраструктур** — Maven, Checkstyle, GitHub Actions, `mvn site` | [`pom.xml`](pom.xml), [`checkstyle.xml`](checkstyle.xml), [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |

## Тестлэлт

```bash
mvn test
```

Нийт **26 JUnit 5 тест**, дараах зүйлсийг хамарсан:

* `RecentMistakesFirstSorter` — stability ба bucket ordering (5 тест)
* `AchievementTracker` — 4 achievement дүрэм, босго, нэг удаа унах семантик (9 тест)
* `CardFileLoader` — comment мөр, escape хийгдсэн таслал, хоосон файл, formatгүй мөр (4 тест)
* `Main` — `--help` priority, байхгүй файл, буруу `--order`, сөрөг эсвэл
  тоон биш `--repetitions`, happy path (8 тест)

## Илгээлт

Canvas-ын даалгавар илгээх хэсэгт оруулах эцсийн commit-ийн холбоос нь
`https://github.com/<username>/<reponame>/commit/<commitid>` хэлбэртэй.
