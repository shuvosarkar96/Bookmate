# Test Plan — Bookmate

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-11 | Project team | First version, 61 test cases |
| 1.1 | 2026-11 | Project team | Aligned with SRS 1.1: loan test cases removed, TC-62 to TC-74 added for FR-48 to FR-60, automated tests added |
| 1.2 | 2026-12-06 | Project team | TC-80 added for FR-65 (Member cancels own subscription); rules tests 75 to 82 |

## 1. Purpose and Scope
This plan describes how the team checks that Bookmate meets the SRS. It defines test levels, environment, data, roles, rules for bugs, and one test case for every requirement (TC-01 to TC-80, as reserved in the RTM). Test cases of removed requirements stay as marked rows so that the IDs do not change.

**In scope:** all functional requirements (FR-01 to FR-60, except the 10 removed in 1.1) and non-functional requirements (NFR-01 to NFR-14) on Android.

**Out of scope:** iOS, load testing with many users, penetration testing, a full accessibility audit, and automatic scoring of AI answer quality (AI answers are checked by sampling, section 8).

## 2. Test Levels

| Level | What is tested | Tool | Owner |
|---|---|---|---|
| Unit (U) | Use cases, ViewModels, TextSelector, PromptBuilder, recommendation checks, subscription rules (active status, end date, renew), redeem code format, AI access rule | JUnit and a mocking library | Shuvo, each developer for own code (224 automated tests) |
| Emulator (E) | Firestore security rules, including the Premium text lock and the subscription write limits, redeem codes and code requests (75 automated tests) | Firebase Local Emulator Suite, Node test runner | Sudipta |
| UI (UI) | Key flows: login, search, subscribe, Reader AI sheet | Compose UI tests (optional, if time allows) | Shuvo |
| Manual (M) | All screens and flows on a real phone and the emulator | Test cases in section 9 | Nafis, all members |
| Review (R) | Code, repository, and documents against the Project Standards | Checklist | Nafis, Shuvo |
| Acceptance | One full demo scenario before submission | Section 7 | Whole team |

Each developer also tests their own work before opening a pull request (Project Standards, section 6).

## 3. Test Environment
- At least one real Android phone with Android 8.0 or higher, and the Android emulator with Google Play services (needed for the barcode scanner).
- A test Firebase setup (emulator or a separate test project), never the real data.
- AI calls in tests use the real AI service in small numbers, to save the free tier (risk R-02). Unit tests use a fake `AiService`.
- Bugs and test progress are tracked in GitHub Issues.

## 4. Test Data

**Accounts**
| Account | Purpose |
|---|---|
| Admin | Admin tests, plan price, Member subscriptions |
| Member A (new, no subscription) | Registration, onboarding, Free books, locked Premium books, first subscription |
| Member B (active subscription) | Premium reading, renew, Profile status |
| Member C (expired subscription, end date in the past) | Premium locks again, progress and saved books stay |

**Books**
| Book | Purpose |
|---|---|
| 2 or more public-domain books with full text and checked stored summaries | Reader, summaries, recap |
| 1 book with full text and no stored summary | Live summary path |
| 2 books added by an Admin in the app (no full text; the seed has none) | Description-based summary (FR-29) |
| 1 Free book and 1 Premium book with full text | Free access and Premium lock (FR-48 to FR-51) |
| 1 Premium book added by an Admin in the app (no full text) | Locked book shows the book information only; the summary shows the Premium message (FR-51, FR-64) |

## 5. Roles

| Person | Responsibility |
|---|---|
| Sadik Md Nafis | Owns this plan, runs manual and system tests, writes bug reports, updates the RTM results |
| Karmaker Sudipta | Emulator tests for the security rules (75 rules tests), test data and seed script |
| Sarkar Shuvo | Unit tests for logic and AI parts, fixes critical bugs, approves the release |

## 6. Process Rules

**Bug report (GitHub Issue):** title, requirement ID and test case ID, steps, expected result, actual result, device and Android version, screenshot.

**Severity**
| Level | Meaning | Example |
|---|---|---|
| Critical | Crash, data loss, security problem, or AI sends spoiler text | App crashes on login; a Member without a subscription can read Premium chapter text |
| Major | A requirement does not work | Subscribing does not unlock Premium books |
| Minor | Small visual or text problem | Label cut off |

**Test rounds**
| Round | Content | When |
|---|---|---|
| Round 1 | All **Must** test cases | After the core features are merged |
| Round 2 | All **Should** test cases and the non-functional cases marked Should | After the Reader and AI features are merged |
| Round 3 | All **Could** test cases, then a full regression run of Round 1 | Last weeks before submission |

**Feature freeze:** one week before submission no new features are added; only bug fixes and tests.

**Entry criteria for a test:** the feature is merged into `main`, the app builds, and the test data is loaded.

**Exit criteria (ready to submit):** all Must test cases pass, there is no open Critical or Major bug, and every failed Should or Could test case has a written reason or a Minor bug.

## 7. Acceptance Scenario (final demo)
1. Register a new Member and pick genres.
2. Search for a book, open a Free book, and read it.
3. Open a full-text book in the Reader and use the AI button for a recap.
4. Ask the AI a question and see the AI notice.
5. Ask for a recommendation.
6. Open a Premium book, see the lock card, subscribe with a redeem code (Demo payment screen), and read the book. Without a subscription the AI shows the Premium message.
7. Log in as Admin, open the Member list, and extend or end a subscription.

## 8. AI Test Method
- For each demo book, choose three reading positions (start, middle, near the end).
- Run each AI task at each position **three times** and compare with the book text.
- **Pass** only if all three answers: stay grounded in the text, contain no event after the position, and show the AI notice. A different wording each time is acceptable.
- Record the result per book and position in the test report.

## 9. Test Cases

Type: **U** unit, **E** emulator, **UI** UI test, **M** manual, **R** review. Priority follows the requirement (Must, Should, Could).

### 9.1 Functional

| ID | Req | Priority | Test | Expected result | Type |
|---|---|---|---|---|---|
| TC-01 | FR-01 | Must | Register with a valid name, email, and password; then try an email already used and a short password. | Account created and Onboarding opens; the errors show a clear message. | M, E |
| TC-02 | FR-02 | Must | Log in with correct data; log in with a wrong password; log out. | Home opens; wrong password shows an error; after logout the Login screen shows. | M, UI |
| TC-03 | FR-03 | Should | Change name and favorite genres in the profile and restart the app. | New values are saved and shown. | M |
| TC-04 | FR-04 | Could | Use "Forgot password" with a registered and an unknown email. | A reset email is sent for the registered one; a clear message for the unknown one. | M |
| TC-05 | FR-05 | Must | Log in as Member, then as Admin. | Member sees no Admin screens; Admin sees Admin screens. | M, E |
| TC-06 | FR-06 | Must | Search by title, by author, and by ISBN. | Matching books are shown for each search. | M, U |
| TC-07 | FR-07 | Should | Filter by genre, and by access type (Free or Premium). | Only matching books are listed. | M, U |
| TC-08 | FR-08 | Should | Open Home. | New and popular books are shown. | M |
| TC-09 | FR-09 | Must | Open a book. | Cover or placeholder, title, author, genre, description, and the Free or Premium label are shown. | M |
| TC-10 | FR-10 | Must | Search for text that matches nothing. | A clear "no result" message; no crash. | M, U |
| TC-11 | FR-11 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-12 | FR-12 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-13 | FR-13 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-14 | FR-14 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-15 | FR-15 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-16 | FR-16 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-17 | FR-17 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-18 | FR-18 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-19 | FR-19 | Could | Scan the barcode of a real book. | The ISBN is read. | M |
| TC-20 | FR-20 | Could | Scan an ISBN in the catalog; one only online; one unknown. | Book Detail opens; external information shows; "Book not found" shows. | M |
| TC-21 | FR-21 | Should | Open Home as a Member with favorite genres. | Recommended books match those genres. | M, U |
| TC-22 | FR-22 | Should | Ask for "a short mystery book". | Recommendations come only from the catalog. | M, U |
| TC-23 | FR-23 | Could | Check each recommendation. | Each has a short reason and opens its Book Detail. | M |
| TC-24 | FR-24 | Must | Ask for a summary of a full-text book. | A summary is shown with the AI notice. | M |
| TC-25 | FR-25 | Should | Choose a chapter for the summary. | The chapter summary is shown. | M |
| TC-26 | FR-26 | Could | Choose a page range. | The summary matches only that range. | M, U |
| TC-27 | FR-27 | Should | Ask a follow-up question; ask one whose answer is only in a later chapter. | The first is answered from the text; the second gets "I cannot find this in the part you have read." | M |
| TC-28 | FR-28 | Must | Use summary, recap, explain, question, and recommendation. | Every AI answer shows "AI-generated, may be inaccurate". | M |
| TC-29 | FR-29 | Must | Ask for a summary of a book without full text (a book added by an Admin; the seed has none). | The summary starts with the description-only notice; chapter and page options are hidden. | M |
| TC-30 | FR-30 | Must | Watch an AI request; then turn the internet off and ask again. | A loading state shows; then a clear error message; the app stays usable. | M, U |
| TC-31 | FR-31 | Must | As Admin add a complete book; add one without a title; add a duplicate ISBN. | The first is added; the others show an error and are not saved. | M, E |
| TC-32 | FR-32 | Must | Edit a book, then remove another. | Members see the change. | M, E |
| TC-33 | FR-33 | - | Removed in 1.1. | Loans and reservations are not part of the app. | - |
| TC-34 | FR-34 | - | Removed in 1.1. | Replaced by TC-73 (FR-59). | - |
| TC-35 | FR-35 | Could | Fill book data by ISBN; try an unknown ISBN. | Fields are filled; a message for the unknown ISBN. | M |
| TC-36 | FR-36 | Should | Open the Reader for a full-text book; change chapters. | Chapter text is shown and chapters can be changed. | M |
| TC-37 | FR-37 | Should | Read to chapter 3, close the app, open it again. | Reading continues at the saved position. | M, U |
| TC-38 | FR-38 | Should | Open the Reader for a full-text book; check a book without full text. | The floating AI button is visible; for the other book the Reader and button are not offered. | M |
| TC-39 | FR-39 | Should | Tap the AI button and use each option. | The four options show and each works. | M |
| TC-40 | FR-40 | Should | Ask the same question at two different positions. | The text sent matches each position (unit test) and the answers differ accordingly. | U, M |
| TC-41 | FR-41 | Could | Ask for "Recap so far" at three positions (AI test method, section 8). | No event after the position is mentioned; the unit test shows no later paragraph in the prompt. | U, M |
| TC-42 | FR-42 | Could | Open the profile after reading and finishing books. | Current book and finished count are correct. | M |
| TC-43 | FR-43 | Should | Register a new Member; also try Skip. | Onboarding shows; chosen genres are saved; Skip works. | M |
| TC-44 | FR-44 | Should | Save a book, then remove it from Saved. | It appears and disappears in the Saved list. | M |
| TC-45 | FR-45 | Could | Mark a book finished. | It appears in Finished and the count updates. | M |
| TC-46 | FR-46 | Should | In Settings change text size, switch reminders, open "How Bookmate AI works", log out. | Reader text size changes; the other actions work. | M |
| TC-47 | FR-47 | Could | Open Notifications after a subscription reminder (ending and ended). | Both appear and can be marked read. | M |
| TC-62 | FR-48 | Must | Open a Free book and a Premium book as Member A, then as Member B. | Book Detail shows whether the Member can read the book: Read for Free books and for Member B; the lock state for Premium books as Member A. | M |
| TC-63 | FR-49 | Must | As Member A (no subscription) open a Free book and read it; then try the AI options. | The Reader opens and the book can be read at no cost; the AI options show the Premium message (FR-64). | M |
| TC-64 | FR-50 | Must | As Member A open a Premium book; then try to read its chapter text through the rules. | A lock card and a Subscribe button replace Read; the rules test shows the chapter text is refused. | M, E |
| TC-65 | FR-51 | Should | As Member A (no subscription) open a locked Premium book and tap the summary. | Only book information is shown; the summary shows the Premium message (FR-64); no chapter text is used. | M |
| TC-66 | FR-52 | Must | Open the Subscription screen as Member A and as Member B. | The plan, price, 30-day period, and what it unlocks are shown; Member B also sees the status and end date. | M |
| TC-67 | FR-53 | Must | As Member A subscribe through the checkout. | The screen is labelled "Demo payment" and has no card fields; after entering a valid redeem code and confirming, the status is active, the end date is 30 days later, and Premium books open. | M, E |
| TC-68 | FR-54 | Must | Open a Premium book as Member C (end date in the past). | Premium books are locked again; reading progress and saved books are still there. | M, U, E |
| TC-69 | FR-55 | Should | As Member B subscribe again before the end date. | The new 30 days are added after the current end date. | M, U |
| TC-70 | FR-56 | Should | Open the Profile as Member A, B, and C. | The subscription status shows: none, active with end date, ended. | M |
| TC-71 | FR-57 | Could | Open the app with a subscription that ends soon (test dates). | A reminder is shown in Notifications. | M |
| TC-72 | FR-58 | Should | As Admin change the plan price; then open the Subscription screen as a Member; try the same change as a Member. | The new price is shown; the Member change is refused. | M, E |
| TC-73 | FR-59 | Should | As Admin open the Member list with subscription status. | Members are listed with their status. | M |
| TC-74 | FR-60 | Should | As Admin activate, extend, and end the subscription of a Member. | Status and end date change, and the Member Premium access changes with them. | M, E |
| TC-75 | FR-61 | Must | As Member A (not subscribed) open the checkout, enter a wrong code and confirm; then enter the code issued for Member A and confirm. | The wrong code shows "This code is not valid for your account." and nothing changes; the right code makes the subscription active for 30 days, the code becomes used, and Premium books open. | M, U, E |
| TC-76 | FR-61 | Must | Try to redeem a code that is already used, expired, or issued for another Member; try to write a subscription without a code (rules tests). | All are refused by the rules; the screen shows the matching message (not valid, already used, or expired). | E, U |
| TC-77 | FR-62 | Should | As Member A tap "Request a code", then tap it again. | The first tap shows that the request was sent and creates `codeRequests/{uid}` with status pending; the second shows that a request is already waiting. | M, E |
| TC-78 | FR-63 | Should | As an owner run `seed.py --only codes` with `--email`, with `--all-members`, and with no flag (pending requests). | A unique 12-character code per Member is printed; pending requests become done; each code expires 14 days after it is issued. | R |
| TC-79 | FR-64 | Must | As a Member without an active subscription use AI from the Reader sheet, from the Book Detail summary, and from the AI tab. | A Premium message with a Subscribe button is shown and no AI request is sent; after subscribing the AI answers. | M, U |
| TC-80 | FR-65 | Should | As Member A (active Premium) open Profile, tap Manage subscription, tap Cancel subscription, then Keep Premium; cancel again and confirm; then open a Premium book and the AI tab; then redeem a new code. As another Member try to change Member A's subscription (rules tests). | Keep Premium changes nothing; after the confirm a notice is shown, the status reads "Ended on <today>", Premium books and AI help are locked; a new code starts Premium again; the rules refuse a cancel of another account, a later end date, other fields, and a switch back to active without a code. | M, U, E |

### 9.2 Non-Functional

| ID | Req | Priority | Test | Expected result | Type |
|---|---|---|---|---|---|
| TC-48 | NFR-01 | Should | Let three people who did not build the app search for a book, open a Free book, and ask the AI (with a subscribed test account), without help. Note where they get stuck. | All three finish; problems are listed as Minor or Major bugs. | M |
| TC-49 | NFR-02 | Should | Run a search five times on a normal connection. | Results appear within 3 seconds (target). | M |
| TC-50 | NFR-03 | Should | Send five AI requests. | The loading state shows at once; a typical answer arrives within 15 seconds (target). | M |
| TC-51 | NFR-04 | Must | Go through every screen with the internet off, with an empty result, and with a failed request. | No crash; a clear message each time. | M |
| TC-52 | NFR-05 | Must | Check the Firestore data and the app logs. | No password in plain text. | R |
| TC-53 | NFR-06 | Must | Search the repository and the code for keys; check `.gitignore`. | No AI or API key in the repository; `local.properties` and `google-services.json` are ignored. | R |
| TC-54 | NFR-07 | Must | Run the rules tests (npm test in implementation\firebase): a Member tries Admin actions, reads the data of another user, reads Premium chapter text without an active subscription, and writes a subscription (their own without a valid redeem code, or another user's). | All are denied; all 75 tests pass. | E |
| TC-55 | NFR-08 | Should | Compare stored fields with the Database Design; check that AI chat is not stored. | Only the listed fields exist; no chat is stored; test accounts use sample data. | R |
| TC-56 | NFR-09 | Must | Review the code and use every AI feature. | All AI answers use the one shared answer component with the notice. | R, M |
| TC-57 | NFR-10 | Must | Compare the books with full text to the list of public-domain books. | Every full-text book is public domain and shows its source. | R |
| TC-58 | NFR-11 | Should | Install and run on Android 8.0 and on the newest version. | The app runs on both. | M |
| TC-59 | NFR-12 | Should | Review the code with the Project Standards checklist. | Packages, naming, formatting, and the single AI access point (`AiService`) follow the rules. | R |
| TC-60 | NFR-13 | Should | Block the AI and book APIs; then use Home, My Books, and the Reader. | Those parts still work. | M |
| TC-61 | NFR-14 | Should | Check the RTM before submission. | Every requirement has a test case with a result. | R |

### 9.3 Automated tests

| Suite | Count | Location and command | Covers |
|---|---|---|---|
| Unit tests | 224 | `implementation\Bookmate`, Gradle unit tests (see README for the Java setup) | App logic: use cases, ViewModels, AI helper classes |
| Rules tests | 82 | `implementation\firebase`, `npm test` | Firestore security rules: Premium text lock, subscription writes, redeem codes, code requests, roles, user data |

These suites support TC-54, TC-64, TC-67, TC-68, TC-72, TC-74, TC-75, TC-76, TC-79, and TC-80. Both run without real data.

## 10. Reporting
- Each result (Pass or Fail) is written in the **Result** column of the RTM, and the code reference in the **Code** column.
- A Test Report in the Implementation phase lists rounds, results, open bugs, and the AI sampling table.

## 11. Risks to Testing

| Risk | Handling |
|---|---|
| AI answers differ each time | Run each AI test three times and use the pass rule in section 8. |
| Free AI limit is used up by testing | Fake `AiService` in unit tests; few live runs; stored summaries. |
| Few real devices | Use the emulator with Play services, and test on at least one real phone. |
| Late testing (R-16) | Rounds start after the core features, and each developer tests before each pull request. |
