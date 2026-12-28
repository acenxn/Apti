# Apti

Offline Android math practice. The dashboard shows the daily warm-up,
streak, accuracy, average answer time, and all seven syllabus topics. Tap a topic to
inspect its lessons and play timed questions. The app follows the system theme.

The dashboard reads existing Room records. Empty metrics use a dash until attempts
exist. The app saves lesson steps, timed checks, practice attempts and streaks locally.
Speed Math and Percentages include interactive content. Five additional topics
currently show their syllabus only.

## Play

Select **Start warm-up** for ten distinct speed math problems with a shared
two-minute countdown. Every drill covers squares, cubes, fast multiplication
and converting fractions to percentages. Enter the correct digits to advance
automatically or submit the current answer. Tap any result to compare solutions.
Only the first completed warm-up each local day adds streak credit.

Select **Unlimited practice** in a Speed Math subtopic to generate a question.
Use **Next question** for a different problem or **Try again** to repeat it.
Each retry is scored separately. Generated questions include both methods.

Open **Speed Math** or **Percentages**. Select **Learn trick** and follow the
highlighted steps, then start the one-question timed check. Use **Choose practice**
to launch a question by its engine and time limit.

- Keypad sprint submits as soon as the exact digits match. Use backspace to correct input.
- Match the pair accepts taps in either column first. Matched cards stay marked.
- Step builder asks for each shortcut choice in order. Incorrect choices can be retried.
- Speed duel accepts taps or horizontal swipes toward the larger expression.
  Tap **Equal** or swipe up to call a tie.

The timer keeps running in the background. A timeout, completion or **Show solution**
opens the comparison sheet. Switch between **Shortcut** and **Traditional**, then
retry with a fresh timer or return to the topic. A corrected pair or step counts
as a missed first attempt.

## Screenshots

[Start](docs/screenshots/start.png) · [Warm-up](docs/screenshots/drill.png) · [Results](docs/screenshots/summary.png)

[Dashboard](docs/screenshots/home.png) · [Compact dark mode](docs/screenshots/dark.png) · [Speed Math](docs/screenshots/topic.png)

[Learn](docs/screenshots/lesson.png) · [Keypad](docs/screenshots/keypad.png) · [Match](docs/screenshots/match.png) · [Step builder](docs/screenshots/steps.png) · [Duel](docs/screenshots/duel.png)

## Build

Use a full JDK 21, Android SDK Platform 37.1 and Build Tools 36.0.0.
Set ANDROID_HOME or provide sdk.dir in local.properties, then run

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The wrapper checks the Gradle distribution SHA-256. Build dependencies and Robolectric's
API 35 test runtime require network access on first use. The app has no Internet permission
and stores all content and progress locally. The debug APK is in app/build/outputs/apk/debug/.

## Project layout

```text
gradle/
  libs.versions.toml                   Version catalog
  wrapper/                             Gradle distribution and checksum
docs/
  content-schema.json                  JSON Schema Draft 2020-12
  content-authoring.md                 Authoring and scoring conventions
app/
  schemas/                             Room version history
  src/main/
    AndroidManifest.xml
    assets/content/sample_bank.json    Seven topics, two lessons and ten questions
    res/values/                        App resources
    java/com/acenxn/apti/
      AptiApplication.kt               Lazy application container
      MainActivity.kt                  Edge-to-edge Compose entry point
      data/
        content/                       Asset decoding, validation and bank DTO
        local/                         Database, entities, DAOs and date converter
        mapper/                        Validated bank to domain
      ui/
        theme/                         Light and dark Material 3 colors and typography
        navigation/                    Typed dashboard and topic routes
        components/                    Topic marks, timer illustration and metrics
        home/                          Warm-up, stats and adaptive topic grid
        topic/                         Syllabus, lessons and practice selection
        learn/                         Interactive trick steps and check handoff
        practice/                      Timed rounds, engines and solution comparison
      domain/
        model/                         Immutable lesson, question and progress types
        repository/                    Content and progress contracts
  src/test/java/com/acenxn/apti/       Kotlin content and Robolectric tests
```

Home accuracy and average time are weighted by attempts. Topic details show the
corresponding topic's records. RoomProgress combines Room flows with the local date.
AptiViewModel exposes dashboard and content state, and queues saves across navigation.
WarmUpViewModel retains the question seed, monotonic deadline and answers in saved state.
Keep exported Room schemas in source control. Increment the database version and provide
a migration when changing stored fields.

## Progress semantics

RoomProgress.save writes each result transactionally. Practice and lesson checks
use single-question sessions. Each warm-up saves new attempts as they happen and
closes on completion, timeout or exit. Positions start at zero. A repeated question
in a later slot is a new attempt. Each slot can be recorded once. For pairs and blanks, record
CORRECT only when every choice was correct on the first try. Record TIMEOUT at the time limit,
and omit untouched slots on abandonment. Use elapsed milliseconds for the whole question,
excluding solution review. Statistics aggregate recorded slots across modes, ordered slowest
first. Missing rows mean no data.

Only COMPLETED ten-question warm-ups within 120000 ms earn credit. The first completion
on a local date counts regardless of score. Repeat completions and earlier dates cannot
increase the streak. Use streakOn(today) to display a stale streak as zero after a missed day.
