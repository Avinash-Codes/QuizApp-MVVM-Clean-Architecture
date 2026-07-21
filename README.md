# MCQ Quiz App

An Android MCQ quiz application built with **Jetpack Compose**, following **MVVM + Clean Architecture**, designed as a scalable, production-grade app.

The app features a **multi-module quiz system** — modules are fetched from a remote API, each with its own set of questions hosted at a dynamic URL. Questions are cached locally with Room for offline support and played through an animated quiz flow with streak tracking, answer reveal, skip gestures, and a results summary.

---

## Demo Flow

1. **Splash** (AndroidX SplashScreen API) → modules load from network (Room cache fallback when offline).
2. **Module List screen** — browse available quiz modules (Android Basics, Jetpack Compose, Networking, etc.):
   - Each card shows the module title, description, and question count (once fetched).
   - **Completed modules** display the score and a "Review" button.
   - **New modules** show a "Start" button.
3. **Quiz screen** — one question at a time with four options:
   - Tapping an option reveals the correct answer + your selection, then auto-advances after **2 seconds**.
   - **Skip** button or **swipe left** advances immediately (recorded as skipped).
   - **Streak badge** lights up with a flame + pulse animation at **3 consecutive correct answers**.
   - Any wrong answer resets the streak to 0.
   - **Back button is blocked** during an active quiz — the user must finish all questions before navigating away.
4. **Results screen** — animated score ring, Correct/Wrong/Skipped breakdown, longest streak achieved, per-question review list, **Restart Quiz**, and **Back to Modules**.

---

## Architecture

**MVVM + Clean Architecture** with strict layer separation and dependency rule (dependencies point inward — domain knows nothing about Android, network, or DB):

```
presentation/          UI layer (Compose)
├── modules/           ModuleListScreen, ModuleListViewModel, ModuleListUiState (sealed)
├── quiz/              QuizScreen, QuizViewModel, QuizUiState (sealed)
├── results/           ResultsScreen
├── navigation/        Navigation Compose graph (QuizNavHost, Routes)
└── theme/             Material 3 theme (colors, typography)

domain/                Pure Kotlin — zero Android dependencies
├── model/             Question, Module, ModuleStatus (domain models)
├── repository/        QuestionRepository (interface — the abstraction)
└── usecase/           GetQuestionsUseCase, GetModulesUseCase (business rules + validation)

data/                  Implementation details
├── remote/            Retrofit QuizApi + QuestionDto, ModuleDto (Moshi codegen)
├── local/             Room: QuestionEntity, ModuleEntity, QuestionDao, ModuleDao, QuizDatabase
├── mapper/            DTO ↔ Entity ↔ Domain mappers
└── repository/        QuestionRepositoryImpl (cache-first, network fallback)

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

StateFlow<UiState>  ←  ViewModel  ←  Resource<List<T>>
```

- The UI only **sends events** (`onOptionSelected`, `onSkip`, `restart`, `onModuleClick`) and **renders state**. It never mutates state directly.
- `QuizUiState` is a **sealed interface** (`Loading` / `LoadFailed` / `InProgress` / `Finished`) so impossible state combinations cannot be represented.
- `ModuleListUiState` is a **sealed interface** (`Loading` / `LoadFailed` / `Success`) for the module list screen.

---

## Key Design Decisions

| Decision | Why |
|---|---|
| **Multi-module architecture** | Each quiz module has its own dynamic question URL. Modules are fetched from a master API, and questions are loaded on-demand per module. This scales to any number of modules without code changes. |
| **Cache-first strategy** | The database is checked first. Network calls only happen when the cache is empty. This avoids redundant API calls on every screen visit, saves bandwidth, and makes the app feel instant on repeat opens. |
| **`OnConflictStrategy.IGNORE` for modules** | When modules are re-fetched from the API, existing rows (with user progress) are preserved. Only genuinely new modules are inserted. This prevents accidental progress wipes. |
| **Back button blocking during quiz** | `BackHandler` intercepts the system back gesture while the quiz is `InProgress`, ensuring the user completes all questions before navigating away. |
| **Inline Results rendering** | The Results screen is rendered *inside* the Quiz destination (not as a separate nav destination). This keeps the `QuizViewModel` naturally scoped and avoids the `IllegalArgumentException` crash from cross-destination `getBackStackEntry` lookups. |
| **Moshi over Gson** | Moshi with **KSP codegen** (`generateAdapter = true`) generates adapters at compile time — no runtime reflection. Faster parsing, smaller memory footprint, R8/ProGuard-safe, and fails at compile time (not runtime) for schema errors. |
| **Repository pattern + interface in domain** | The ViewModel/UseCase depend on the `QuestionRepository` **abstraction**, not the implementation (Dependency Inversion). Swapping the data source (or faking it in tests) requires zero changes above the data layer. |
| **Use case layer** | `GetQuestionsUseCase` owns domain validation (filters malformed questions — out-of-bounds correct index, blank text, <2 options) so the UI never defends against bad data (Single Responsibility). |
| **Sealed `QuizUiState`** | Exhaustive `when` rendering; the compiler forces every state to be handled. |
| **Typed `AppError`** | Data layer returns semantic errors (`Network`, `EmptyData`, `Unknown`); the UI maps them to user-facing copy. No error strings leak from the data layer. |
| **Hilt DI** | Compile-time verified dependency graph; constructor injection everywhere makes every class trivially testable. |
| **`Resource<T>` wrapper** | Explicit success/error modelling instead of exceptions crossing layer boundaries. |
| **Version catalog (`libs.versions.toml`)** | Single source of truth for dependency versions. |
| **`BuildConfig` base URL** | The API base URL is a build-level config, so it can vary per build type/flavor (dev/staging/prod) without code changes. |
| **Default `correctOptionIndex = -1`** | Gracefully handles malformed API responses where the key name varies (e.g., `correctOption` vs `correctOptionIndex`). The use case filters these out instead of crashing. |

### SOLID in practice

- **S**ingle Responsibility — every class has one job: `QuizApi` talks HTTP, `QuestionDao` talks SQL, `ModuleDao` manages module persistence, mappers map, the use case validates, the ViewModel orchestrates session state, composables render.
- **O**pen/Closed — new data sources, modules, or question rules extend via new implementations/use cases, not modifications.
- **L**iskov Substitution — `FakeRepository` in unit tests substitutes `QuestionRepositoryImpl` transparently.
- **I**nterface Segregation — small, focused interfaces (`QuizApi`, `QuestionDao`, `ModuleDao`, `QuestionRepository`).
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
| Local cache | Room (cache-first strategy) |
| Async | Kotlin Coroutines + StateFlow |
| Navigation | Navigation Compose (type-safe routes) |
| Splash | AndroidX Core SplashScreen |
| Back handling | `BackHandler` (Compose Activity) |
| Tests | JUnit4 + kotlinx-coroutines-test |

---

## Features Checklist

- [x] Multi-module quiz system with dynamic question URLs
- [x] Module List screen with status tracking (Not Started / Completed)
- [x] Score persistence per module (survives app restarts)
- [x] Parse gist JSON into `List<Question>` on demand
- [x] Splash / loading indicator while preparing data
- [x] Question screen: text + four options
- [x] Tap option → reveal correct + selected answer → auto-advance after 2s
- [x] Skip advances immediately
- [x] Streak counter for consecutive correct answers
- [x] Streak badge lights up (flame + pulse + label animation) at streak = 3
- [x] Wrong answer resets streak to 0
- [x] Back button blocked during active quiz
- [x] Results screen: Correct/Total, Skipped count, longest streak
- [x] Per-question review list on results
- [x] Restart Quiz resets all counters back to question 1
- [x] Back to Modules button on results screen
- [x] Animations: question slide transitions, animated progress bar, score ring, reveal colors
- [x] Gestures: swipe left to skip to next question
- [x] Clear separation of UI, state, and data layers
- [x] Material components + accessibility (content descriptions, semantic roles, contrast-safe tokens)
- [x] Offline support via Room cache-first strategy
- [x] Unit tests: streak logic, navigation, skip, restart, summary, domain validation
- [x] Graceful handling of malformed API responses (default values + filtering)

---

## Testing

Unit tests live in `app/src/test/`:

- **`QuizViewModelTest`** — load success/failure, answer reveal + input locking, 2s auto-advance (virtual time), streak activation at 3, streak reset on wrong answer, longest-streak retention, skip behavior, end-of-quiz summary counts, restart. Uses `SavedStateHandle` to simulate Navigation arguments.
- **`GetQuestionsUseCaseTest`** — malformed-question filtering (including `correctOptionIndex = -1` from API typos), empty-data error, error propagation. Uses multi-module `QuestionRepository` interface.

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

- **Single Activity** (`MainActivity`) hosting a Navigation Compose graph with two destinations: Module List and Quiz (Results rendered inline).
- **`ModuleListViewModel`** fetches and displays available quiz modules with their completion status.
- **`QuizViewModel`** survives configuration changes; quiz session state is never lost on rotation. Receives `moduleId` and `questionsUrl` from `SavedStateHandle`.
- **Input locking during reveal** — taps are ignored while the 2s reveal is on screen, preventing double-answer race conditions.
- **Lifecycle-aware module refresh** — `DisposableEffect` + `LifecycleEventObserver` reloads module data on resume so updated scores appear immediately after completing a quiz.
- **R8/ProGuard enabled** for release builds with rules for Retrofit/Moshi/Room.
