# System Architecture — Bookmate

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-11 | Project team | First version |

## 1. Purpose
This document describes how Bookmate is built: the layers, the main components, the technologies, and how data and AI requests flow. It answers the points the SRS left for the Design phase (data storage, authentication, minimum Android version).

## 2. Architecture Overview

Bookmate is a single Android app (one Gradle module, `app`) that follows **MVVM** with three layers. It uses Firebase for accounts and data, and a few public web services for book information.

```mermaid
flowchart TD
  subgraph APP["Android app (Kotlin, Jetpack Compose)"]
    UI["UI layer: Compose screens + ViewModels"]
    DOM["Domain layer: models, use cases, prompt builder"]
    DATA["Data layer: repositories + data sources"]
    UI --> DOM
    DOM --> DATA
  end
  DATA --> AUTH["Firebase Authentication"]
  DATA --> DB["Cloud Firestore"]
  DATA --> AI["AI service (Gemini via Firebase AI Logic)"]
  DATA --> BOOKS["Google Books API / Open Library API"]
  DATA --> SCAN["ML Kit code scanner"]
```

**Layers**

| Layer | Package | Responsibility |
|---|---|---|
| UI | `com.bookmate.app.ui` | Compose screens and ViewModels. Shows state, sends user actions. No business rules, no network calls. |
| Domain | `com.bookmate.app.domain` | Models (Book, Chapter...), use cases (for example GetChapterSummary), and the PromptBuilder. Pure Kotlin. |
| Data | `com.bookmate.app.data` | Repositories and data sources (Firestore, book APIs, AI service, scanner, settings). Hides where data comes from. |
| Util | `com.bookmate.app.util` | Small helpers (date, text, result types). |

The package names follow the Project Standards.

## 3. Architecture Decisions

| ID | Decision | Reason | Alternative not chosen |
|---|---|---|---|
| AD-01 | MVVM with one-way data flow: a ViewModel holds a `UiState` (Loading, Success, Error) exposed as `StateFlow`; screens only show it. | Standard for Compose, easy to test, gives loading and error states for every screen (FR-30, NFR-04). | MVI (more code for a small team) |
| AD-02 | Firebase Authentication (email and password) for accounts. | No own server, passwords handled by a trusted service (NFR-05). | Own login server (time) |
| AD-03 | Cloud Firestore for users, books, subscriptions, the plan, saved books, reading progress, notifications, and chapter text. | Works without a server, free tier is expected to be enough for the demo, simple to seed with data. | Own backend with SQL (time and hosting) |
| AD-04 | No Cloud Functions. Premium access is checked by the Firestore security rules (active subscription and end date). The Member subscription write is accepted by the rules only together with a valid redeem code issued to that Member (own record only, code unused and not expired) and the payment is simulated. | Avoids a paid plan and extra code; a simulated payment needs no server. | Server-side logic |
| AD-05 | AI requests go through **Firebase AI Logic** (Gemini) behind an `AiService` interface. No AI key is stored in the app or the repository. | Meets NFR-06. The interface keeps the provider in one place so it can be swapped (NFR-12, risk R-02). | Direct Gemini API key inside the app (key can be extracted from the APK) |
| AD-06 | Public-domain chapter text is prepared once by the team and stored in Firestore. The app does not call Project Gutenberg at runtime. | No runtime dependency, clean chapters, legal text only (NFR-10). | Download text when the user opens a book |
| AD-07 | Book information for search and ISBN lookup comes from Google Books API and Open Library API through Retrofit. The library catalog in Firestore is the main source; the web APIs fill missing data (FR-20, FR-35). | Two sources reduce missing data (risk R-09). | One source only |
| AD-08 | ML Kit code scanner (Google Play services) for ISBN scan. | Ready-made scanner screen, less code than building a camera screen. | CameraX with custom scanner |
| AD-09 | Hilt for dependency injection. | Common in Compose projects; ViewModels get repositories easily. | Manual injection |
| AD-10 | Jetpack DataStore for settings (text size, reminders on or off). WorkManager for due-date reminders (FR-17). | Small, standard tools. | SharedPreferences, AlarmManager |
| AD-11 | Minimum Android version: **Android 8.0 (API 26)**. Target: the latest stable version when the project is created. | Closes the SRS point NFR-11; all chosen libraries support it. | Lower versions (extra work for little gain) |
| AD-12 | No offline mode (out of scope in the SRS). Only a short in-memory cache of the last results. | Saves time. | Room database cache |

## 4. Technology Stack

| Area | Technology |
|---|---|
| Language and IDE | Kotlin, Android Studio, Gradle (Kotlin DSL, version catalog) |
| UI | Jetpack Compose, Material Design 3, Navigation Compose, Coil (images) |
| State | ViewModel, StateFlow, Kotlin Coroutines |
| Dependency injection | Hilt |
| Accounts and data | Firebase Authentication, Cloud Firestore |
| AI | Gemini through Firebase AI Logic |
| Book web data | Retrofit, OkHttp, Kotlin serialization (Google Books API, Open Library API) |
| Scan | ML Kit code scanner |
| Settings and reminders | DataStore, WorkManager |
| Testing | JUnit and a mocking library for unit tests; Compose UI tests for key flows |

Library versions are chosen when the Android project is created, using the current stable releases.

## 5. Main Components

| Feature | Screens (UI Design) | ViewModel | Repository | Data source |
|---|---|---|---|---|
| Account and profile | SCR-01, 02, 03, 11, 13 | AuthViewModel, ProfileViewModel | AuthRepository, UserRepository | Firebase Authentication, Firestore, DataStore |
| Catalog and search | SCR-04, 05, 06 | HomeViewModel, SearchViewModel, BookDetailViewModel | BookRepository | Firestore, Google Books and Open Library |
| Subscription | SCR-06, SCR-11, new screens | SubscriptionViewModel, CheckoutViewModel | SubscriptionRepository | Firestore |
| Saved and finished | SCR-12 | LibraryListsViewModel | ReadingRepository | Firestore |
| Reader and progress | SCR-07 | ReaderViewModel | ReadingRepository, ChapterRepository | Firestore |
| AI chat and Reader AI | SCR-08, 09 | AiChatViewModel | AiRepository | AiService (Firebase AI Logic) |
| AI recommendation | SCR-04, AI tab | RecommendViewModel | AiRepository, BookRepository | AiService, Firestore |
| ISBN scan | SCR-14 | ScanViewModel | IsbnLookupRepository | ML Kit, book APIs |
| Admin | SCR-15, new screens | AddBookViewModel, ManageBooksViewModel, PlanPriceViewModel, SubscribersViewModel | BookRepository, AdminRepository | Firestore, book APIs |

## 6. Data Flows

**Subscribe (UC-03)**
1. On a locked Premium book, Book Detail shows the lock card and a Subscribe button; Subscribe opens the Subscription screen and then the Demo payment checkout.
2. The Member enters the redeem code received from the owners and confirms the Demo payment (no card data); the checkout sends it to CheckoutViewModel. A Member without a code can tap "Request a code", which creates a pending request for the owners.
3. SubscriptionRepository marks the code used and writes the subscription record in one batched write: start date, end date 30 days later (a renewal is added after the current end date), status active, startedBy code.
4. The ViewModel shows Success (end date) or Error (message). While the subscription is active, the Firestore rules allow the Premium chapter text.

**AI help while reading (UC-10)**
1. The Reader sends the user's choice (for example "Recap so far") and the current position (chapter, position) to AiChatViewModel. AiChatViewModel first reads the subscription (FR-64); without an active subscription it shows the Premium dialog and stops.
2. ChapterRepository loads the chapter text. For "Recap so far", only text up to the position is used (FR-41).
3. PromptBuilder creates the prompt: the task, the text, and the rule "use only the given text".
4. AiRepository calls AiService. The screen shows a loading state meanwhile (FR-30).
5. The answer is shown with the notice "AI-generated, may be inaccurate" (FR-28).
The detailed chunking and prompt design are in the AI Integration Design document.

## 7. Security Design (NFR-05 to NFR-08)
- Passwords are handled only by Firebase Authentication.
- Each user has a role field (`member` or `admin`) in their Firestore user record. Admin accounts are created by the team (SRS assumption A-05).
- **Firestore security rules** enforce the roles and Premium access: a Member can read books and read and write only their own saved books, reading progress, and notifications; the chapter text of a Premium book can be read only with an active subscription (or by an Admin); a Member can write only their own subscription record, and only together with marking their own unused redeem code as used (started by code, active, end date within the code period); only the owners create redeem codes; only an Admin can add, edit, or remove books, manage the subscriptions of other Members, and set the plan price. The rules are defined in the Database Design.
- No AI key is stored in the app (AD-05). The Firebase configuration file (`google-services.json`) is kept out of the public repository and shared inside the team.
- Test data uses sample accounts only.

## 8. How the Architecture Meets the Non-Functional Requirements

| NFR | How |
|---|---|
| NFR-01 Usability | Material 3 components and the UI Design style guide |
| NFR-02 Search speed | Firestore queries with indexes; results shown as they load; short cache of the last results |
| NFR-03 AI speed | Loading state at once; only the needed chapter text is sent, not the whole book |
| NFR-04 Reliability | `UiState` Error for every request; no crash on empty or failed responses |
| NFR-05 to NFR-07 Security | Firebase Authentication, role-based Firestore rules, no keys in the app |
| NFR-08 Privacy | Only name, email, and library data are stored |
| NFR-09 Transparency | AI notice added in one place (the AI answer component) so it cannot be forgotten |
| NFR-10 Legal | Chapter text exists only for public-domain books, seeded by the team |
| NFR-11 Compatibility | Android 8.0 (API 26) or higher |
| NFR-12 Maintainability | Layers, Hilt, and the `AiService` interface; Project Standards for style |
| NFR-13 Availability | A failure of the AI or book APIs affects only those features; the rest of the app works |
| NFR-14 Testability | ViewModels and use cases do not depend on Android classes, so they can be unit tested |

## 9. Checks Before Coding
These points depend on services outside our control and are checked at the start of Implementation (risk R-02):
1. Firebase AI Logic is available and its limits are enough on the plan the team uses.
2. The ML Kit code scanner works on the team's test phones.
3. Firestore free-tier limits are enough for the demo.

If check 1 fails, the AI provider is replaced behind `AiService` without changing the screens.
