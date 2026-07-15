# MCQ Quiz App

An Android MCQ quiz application built with **Jetpack Compose**, following **MVVM + Clean Architecture**, designed as a scalable, production-grade app.

Questions are fetched from the provided gist API, cached locally with Room for offline support, and played through an animated quiz flow with streak tracking, answer reveal, skip gestures, and a results summary.

---

## Demo Flow

1. **Splash** (AndroidX SplashScreen API) → questions load from network (Room cache fallback when offline).
2. **Quiz screen** — one question at a time with four options:
   - Tapping an option reveals the correct answer + your selection, then auto-advances after **2 seconds**.
   - **Skip** button or **swipe left** advances immediately (recorded as skipped).
   - **Streak badge** lights up with a flame + pulse animation at **3 consecutive correct answers**.
   - Any wrong answer resets the streak to 0.
3. **Results screen** — animated score ring, Correct/Wrong/Skipped breakdown, longest streak achieved, per-question review list, and **Restart Quiz**.

---

## Architecture

**MVVM + Clean Architecture** with strict layer separation and dependency rule (dependencies point inward — domain knows nothing about Android, network, or DB):

```
presentation/          UI layer (Compose)
├── quiz/              QuizScreen, QuizViewModel, QuizUiState (sealed)
├── results/           ResultsScreen
├── navigation/        Navigation Compose graph
└── theme/             Material 3 theme (colors, typography)

domain/                Pure Kotlin — zero Android dependencies
├── model/             Question (domain model)
├── repository/        QuestionRepository (interface — the abstraction)
└── usecase/           GetQuestionsUseCase (business rules + validation)

data/                  Implementation details
├── remote/            Retrofit QuizApi + QuestionDto (Moshi codegen)
├── local/             Room: QuestionEntity, QuestionDao, QuizDatabase
├── mapper/            DTO ↔ Entity ↔ Domain mappers
└── repository/        QuestionRepositoryImpl (network-first, cache fallback)

di/                    Hilt modules (Network, Database, Repository, Dispatchers)
core/                  Resource<T> result wrapper + typed AppError
```

### Data flow (Unidirectional Data Flow)

```
UI event  →  ViewModel  →  UseCase  →  Repository (interface)
                                          │
                              ┌───────────┴───────────┐
                          Retrofit + Moshi          Room DAO
                          (network)                 (offline cache)

StateFlow<QuizUiState>  ←  ViewModel  ←  Resource<List<Question>>
```

- The UI only **sends events** (`onOptionSelected`, `onSkip`, `restart`) and **renders state**. It never mutates state directly.
- `QuizUiState` is a **sealed interface** (`Loading` / `LoadFailed` / `InProgress` / `Finished`) so impossible state combinations cannot be represented.

---

## Key Design Decisions

| Decision | Why |
|---|---|
| **Moshi over Gson** | Moshi with **KSP codegen** (`generateAdapter = true`) generates adapters at compile time — no runtime reflection. Faster parsing, smaller memory footprint, R8/ProGuard-safe, and fails at compile time (not runtime) for schema errors. |
| **Repository pattern + interface in domain** | The ViewModel/UseCase depend on the `QuestionRepository` **abstraction**, not the implementation (Dependency Inversion). Swapping the data source (or faking it in tests) requires zero changes above the data layer. |
| **Network-first with Room fallback** | Fresh questions when online; a previously cached set keeps the app fully functional offline. Room is the single local source of truth. |
| **Use case layer** | `GetQuestionsUseCase` owns domain validation (filters malformed questions — out-of-bounds correct index, blank text, <2 options) so the UI never defends against bad data (Single Responsibility). |
| **Sealed `QuizUiState`** | Exhaustive `when` rendering; the compiler forces every state to be handled. |
| **Typed `AppError`** | Data layer returns semantic errors (`Network`, `EmptyData`, `Unknown`); the UI maps them to user-facing copy. No error strings leak from the data layer. |
| **Hilt DI** | Compile-time verified dependency graph; constructor injection everywhere makes every class trivially testable. |
| **`Resource<T>` wrapper** | Explicit success/error modelling instead of exceptions crossing layer boundaries. |
| **Version catalog (`libs.versions.toml`)** | Single source of truth for dependency versions. |
| **`BuildConfig` base URL** | The API base URL is a build-level config, so it can vary per build type/flavor (dev/staging/prod) without code changes. |

### SOLID in practice

- **S**ingle Responsibility — every class has one job: `QuizApi` talks HTTP, `QuestionDao` talks SQL, mappers map, the use case validates, the ViewModel orchestrates session state, composables render.
- **O**pen/Closed — new data sources or question rules extend via new implementations/use cases, not modifications.
- **L**iskov Substitution — `FakeRepository` in unit tests substitutes `QuestionRepositoryImpl` transparently.
- **I**nterface Segregation — small, focused interfaces (`QuizApi`, `QuestionDao`, `QuestionRepository`).
- **D**ependency Inversion — high-level policy (domain) depends on abstractions; Hilt binds implementations at the edge.

---

## Tech Stack

| Category | Choice |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture, UDF |
| DI | Hilt |
| Networking | Retrofit + OkHttp |
| JSON | **Moshi** (KSP codegen — reflection-free) |
| Local cache | Room |
| Async | Kotlin Coroutines + StateFlow |
| Navigation | Navigation Compose |
| Splash | AndroidX Core SplashScreen |
| Tests | JUnit4 + kotlinx-coroutines-test |

---

## Features Checklist (vs. assignment)

- [x] Parse gist JSON into `List<Question>` on launch
- [x] Splash / loading indicator while preparing data
- [x] Question screen: text + four options
- [x] Tap option → reveal correct + selected answer → auto-advance after 2s
- [x] Skip advances immediately
- [x] Streak counter for consecutive correct answers
- [x] Streak badge lights up (flame + pulse + label animation) at streak = 3
- [x] Wrong answer resets streak to 0
- [x] Results screen: Correct/Total, Skipped count, longest streak
- [x] Per-question review list on results (extra)
- [x] Restart Quiz resets all counters back to question 1
- [x] Animations: question slide transitions, animated progress bar, score ring, reveal colors
- [x] Gestures: swipe left to skip to next question
- [x] Clear separation of UI, state, and data layers
- [x] Material components + accessibility (content descriptions, semantic roles, contrast-safe tokens)
- [x] Offline support via Room cache (extra)
- [x] Unit tests: streak logic, navigation, skip, restart, summary, domain validation (extra)

---

## Testing

Unit tests live in `app/src/test/`:

- **`QuizViewModelTest`** — load success/failure, answer reveal + input locking, 2s auto-advance (virtual time), streak activation at 3, streak reset on wrong answer, longest-streak retention, skip behavior, end-of-quiz summary counts, restart.
- **`GetQuestionsUseCaseTest`** — malformed-question filtering, empty-data error, error propagation.

```bash
./gradlew test
```

No mocking library is needed — the repository interface is faked directly (a benefit of depending on abstractions).

---

## Getting Started

1. Clone the repo and open in **Android Studio** (Ladybug or newer).
2. Let Gradle sync (JDK 17 required).
3. Run the `app` configuration on a device/emulator (minSdk 26).

```bash
./gradlew assembleDebug     # build
./gradlew test              # unit tests
```

---

## Project Structure Highlights

- **Single Activity** (`MainActivity`) hosting a Navigation Compose graph.
- **`QuizViewModel`** survives configuration changes; quiz session state is never lost on rotation.
- **Input locking during reveal** — taps are ignored while the 2s reveal is on screen, preventing double-answer race conditions.
- **R8/ProGuard enabled** for release builds with rules for Retrofit/Moshi/Room.
