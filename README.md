# BOOKMATE

Smart library Android app with AI help. Members read free books, subscribe with a redeem code (simulated payment, and can cancel it) to read Premium books and to ask an AI assistant about the book they are reading. Admins manage the catalog, the plan price and Member subscriptions.

Team: Sarkar Shuvo (lead, Android, AI), Sudipta (backend and data), Sadik Md Nafis (QA and documents).

## Tech stack

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Hilt, Coroutines/StateFlow (MVVM), Coil, Retrofit, ML Kit code scanner, DataStore.
Firebase: Authentication, Cloud Firestore, Firebase AI Logic (Gemini Developer API, model `gemini-3.5-flash-lite` on the free Spark plan), App Check.

## Repository layout

| Folder | Content |
|---|---|
| `implementation/Bookmate` | The Android app (package `com.bookmate.app`) |
| `implementation/firebase` | `firestore.rules`, emulator config and automated rules tests |
| `implementation/tools/seed` | Seed tool for books and chapters (create your own `.venv`; never commit it) |

## Run the app

1. Install Android Studio (its bundled JDK is used by Gradle) and clone the repo.
2. Get `google-services.json` from the team lead and put it in `implementation/Bookmate/app/`. It is git-ignored; never commit it.
3. Open `implementation/Bookmate` in Android Studio, wait for Gradle Sync, and run on an emulator or device (minSdk 26).
4. App Check (needed for AI): on the first run the debug provider writes a debug secret to Logcat (search for `debug secret`). Register it in Firebase console > App Check > Apps > Manage debug tokens. Every developer registers their own token. Never commit or share it. The AI Logic API is currently set to Unenforced in App Check, so AI also works without a registered token; Google plans to enforce App Check for AI Logic on 2027-01-21, after which a registered token (debug) or Play Integrity (release) is needed.
5. Admin account: in the Firebase console, set `role` to `admin` in the `users/{uid}` document of one account.

No AI key exists in the app or the repo. AI calls go through Firebase AI Logic.

## Unit tests (224)

Android Studio: right-click `com.bookmate.app` under `app/src/test` and choose Run Tests.

Command line (PowerShell). Gradle needs the JDK that Android Studio bundles (Java 25), so set it for this window first:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
cd implementation\Bookmate
.\gradlew.bat testDebugUnitTest assembleDebug
```

## Firestore rules tests (75)

The tests run against the local Firestore emulator with the demo project id `demo-bookmate`. They never touch the real Firebase project.

Requirements: Java 21 or newer, Node.js (LTS) and the Firebase CLI (`npm install -g firebase-tools`). On Windows PowerShell, allow local scripts once with `Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned`.

```powershell
cd implementation\firebase
npm install
npm test
```

The first run downloads the emulator (about 140 MB). Expected result: `pass 75`, `fail 0`.

## Issuing redeem codes (owners)

Needs the service-account key `implementation/tools/seed/serviceAccountKey.json` (git-ignored) and the seed tool's Python environment (`implementation/tools/seed/requirements.txt`).

```bash
cd implementation/tools/seed
python seed.py --only codes --email member@example.com   # one code for one account
python seed.py --only codes                              # codes for everyone who tapped "Request a code"
python seed.py --only codes --all-members                # one code for every Member
```

Each code has 12 characters, belongs to one account, works once, can be redeemed for 14 days, and gives 30 days of Premium. The tool prints the code next to the email; send it to the Member yourself.

## Security notes

- `google-services.json`, `local.properties`, App Check debug tokens and service-account files are never committed.
- Premium text is protected by Firestore security rules, not only by the UI (see the rules tests).
- Spoilers are blocked in code: the AI only receives text up to the reader position.

## Known limitations

- Payment is simulated ("Demo payment"). Premium starts only with a redeem code issued by the owners (one code per Member, 30 days, single use, 14 days to redeem). The rules accept a subscription write only together with marking that code used. A real payment backend would replace the codes.
- Subscription reminders (WorkManager) are not built. Expiry notifications are created when the Member opens the Notifications screen.
- AI: Gemini 3.x models ignore the temperature setting. The wait limit is 60 seconds. The free-tier quota is per Firebase project, so many users can exhaust it. The app also limits each device to 30 AI requests per day.
- AI help needs an active subscription. This is checked in the app (`AiChatViewModel.send`), so a modified app could skip it; the Premium chapter text itself is protected by the rules.
- AI answers use only the book text up to the reader's position, in simple English. Questions about the whole book, counting, or other languages are answered with "I cannot find this in the part you have read."
- App Check for Firebase AI Logic is set to Unenforced. Google plans to enforce it on 2027-01-21. Before that date register debug tokens, or use Play Integrity for a release.
- Redeem codes are issued by hand with the seed tool and sent by the owners (for example from the project mailbox). A Member's request creates a pending entry; the owners are not notified automatically.
- Fill by ISBN and ISBN scan send the ISBN to Google Books and Open Library when the book is not in the catalog.
- No Firebase Storage: book covers are URLs.
- The "No internet" message reflects the device connection, not whether Firebase is reachable.
- Books added in the app have no full text (`hasFullText` = false). Stored chapter summaries exist only for Frankenstein chapters 1 and 2 (to be reviewed); other summaries are generated by AI on request.
- Opening the Reader from My Books goes through Book Detail.
- The recommendation history uses only the latest in-progress book. "Recommended for you" on Home is rule-based.
- An access-denied error from Firestore is shown as a generic error message.
- The plan price screen has no "Try again" button when loading the plan fails.
- The documents in `planning\` are kept as history and may still describe the first version (loans and reservations). The documents in `analysis\` and `design\` match the finished app.