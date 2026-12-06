# Database Design — Bookmate

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-11 | Project team | First version |
| 1.1 | 2026-11 | Project team | Aligned with the finished app: loans and reservations removed; subscriptions, plan, access type, and the deployed security rules added |
| 1.2 | 2026-12-06 | Project team | Member cancel (FR-65): new subscriptions update rule and data flow row |

## 1. Purpose
This document defines how Bookmate stores data in Cloud Firestore (see System Architecture, AD-03): collections, fields, relationships, rules, indexes, and the plan for loading book data. It covers all entities of SRS section 3.4.

## 2. Entity Relationships

```mermaid
erDiagram
  USER ||--o| SUBSCRIPTION : has
  USER ||--o{ READING_PROGRESS : has
  USER ||--o{ SAVED_BOOK : saves
  USER ||--o{ NOTIFICATION : receives
  USER ||--o{ REDEEM_CODE : "is issued"
  REDEEM_CODE ||--o| SUBSCRIPTION : "starts or extends"
  USER ||--o| CODE_REQUEST : asks
  BOOK ||--o{ CHAPTER : contains
  BOOK ||--o{ READING_PROGRESS : "is read in"
  BOOK ||--o{ SAVED_BOOK : "is saved in"
```

## 3. Collections

| Firestore path | Entity | Why this place |
|---|---|---|
| `users/{uid}` | User | `uid` is the Firebase Authentication user ID |
| `users/{uid}/readingProgress/{bookId}` | ReadingProgress | Private to the user, easy rules |
| `users/{uid}/savedBooks/{bookId}` | SavedBook | Private to the user |
| `users/{uid}/notifications/{id}` | Notification | Private to the user (FR-47, FR-57) |
| `books/{bookId}` | Book | Shared catalog; `accessType` tells Free from Premium |
| `books/{bookId}/chapters/{chapterNo}` | Chapter | Loaded only when a book is read or summarized; protected for Premium books (FR-50) |
| `books/{bookId}/extras/summary` | Stored whole-book summary | Protected like chapters |
| `subscriptions/{uid}` | Subscription | One document per Member; the Admin can list all of them (FR-59) |
| `config/plan` | Plan | One document with the plan name, price, and period (FR-58) |

## 4. Data Dictionary

### 4.1 `users/{uid}`
| Field | Type | Description |
|---|---|---|
| name | string | Full name |
| email | string | Email |
| role | string | `member` or `admin`. Set to `member` at registration; Admin accounts are changed by the team (SRS A-05) |
| favoriteGenres | array of string | Chosen in onboarding (FR-43) and profile (FR-03) |
| onboardingDone | boolean | True after onboarding |
| createdAt | timestamp | Registration time |

### 4.2 `books/{bookId}`
| Field | Type | Description |
|---|---|---|
| title, author | string | Book title and author |
| isbn | string | ISBN (digits only) |
| genre | string | One main genre |
| description | string | Short description |
| coverUrl | string (optional) | Cover image address; if empty the app shows a color block |
| accessType | string | `free` or `premium` (FR-49, FR-50) |
| hasFullText | boolean | True if chapters exist (public-domain book) |
| chapterCount | number | Number of chapters (0 if no full text) |
| searchKeywords | array of string | Lowercase words of title and author, for search |
| createdAt, updatedAt | timestamp | Record times |

### 4.3 `books/{bookId}/chapters/{chapterNo}`
| Field | Type | Description |
|---|---|---|
| number | number | Chapter number (also the document ID) |
| title | string | Chapter title |
| paragraphs | array of string | Chapter text split into paragraphs |
| summary | string (optional) | Stored AI summary of the chapter, checked by a team member |

### 4.4 `books/{bookId}/extras/summary`
| Field | Type | Description |
|---|---|---|
| text | string | Stored AI summary of the whole book, checked by a team member |

### 4.5 `subscriptions/{uid}`
| Field | Type | Description |
|---|---|---|
| userId | string | The Member (same as the document ID) |
| startDate, endDate | timestamp | Subscription period |
| status | string | `active` or `ended` |
| startedBy | string | `code` (redeemed with a code), `admin` (activated or extended by the Admin), or `member` (old simulated checkout, no longer accepted by the rules) |
| codeId | string | The redeem code that was used (only when `startedBy` is `code`) |
| updatedAt | timestamp | Last change |

A subscription is **active** when `status` is `active` and `endDate` is later than now (FR-54). Premium text is readable only then.

### 4.5a `redeemCodes/{code}`
The document ID is the code: 12 characters from `ABCDEFGHJKMNPQRSTUVWXYZ23456789`, shown as XXXX-XXXX-XXXX. Only the owners create codes.
| Field | Type | Description |
|---|---|---|
| forUid, forEmail | string | The Member the code was issued for. Only this account can read and redeem it |
| status | string | `unused` or `used` |
| periodDays | number | Days of Premium the code gives (30) |
| expiresAt | timestamp | Last moment the code can be redeemed (14 days after it is issued) |
| createdAt, createdBy | timestamp, string | When the code was issued and by what (`seed-tool`) |
| usedBy, usedAt | string, timestamp | Set when the code is redeemed |

### 4.5b `codeRequests/{uid}`
One request per Member. A Member can ask again after the request is `done`.
| Field | Type | Description |
|---|---|---|
| userId | string | The Member (same as the document ID) |
| status | string | `pending` (waiting for the owners) or `done` (a code was issued) |
| createdAt | timestamp | When the Member asked |
| doneAt | timestamp | When the owners issued a code (set by the seed tool) |

### 4.6 `config/plan`
| Field | Type | Description |
|---|---|---|
| name | string | "Bookmate Premium" |
| price | number | Price set by the Admin (FR-58) |
| priceLabel | string | Text shown to the Member |
| periodDays | number | 30 |

### 4.7 `users/{uid}/readingProgress/{bookId}`
| Field | Type | Description |
|---|---|---|
| chapter | number | Current chapter |
| paragraph | number | Index of the paragraph where the reader stopped (it does not change when the text size changes) |
| finished | boolean | Marked as finished (FR-45) |
| finishedAt | timestamp (optional) | Date finished |
| updatedAt | timestamp | Last read time |

### 4.8 `users/{uid}/savedBooks/{bookId}`
| Field | Type | Description |
|---|---|---|
| bookTitle | string | Title for the list |
| savedAt | timestamp | When saved |

### 4.9 `users/{uid}/notifications/{id}`
| Field | Type | Description |
|---|---|---|
| type | string | `subscription_ending` or `subscription_ended` |
| endDate | timestamp | End date of the subscription the notice is about |
| createdAt | timestamp | Time |
| read | boolean | Opened by the user |

The document ID is built from the type and the end date (`ending_<endDate>` or `ended_<endDate>`), so the same notice is created only once. The text shown is made by the app from the type.

AI chat messages are **not stored**. They exist only while the chat screen is open (NFR-08).

## 5. Main Operations

| Operation | Steps |
|---|---|
| Check access (FR-48, FR-50, FR-54) | A book is readable when `accessType` is `free`, or the Member has an active subscription (see 4.5), or the Member is an Admin. The app uses this test to show Read or Subscribe; the security rules apply the same test to the text. |
| Subscribe or renew (FR-52, FR-53, FR-55, FR-61) | The Member enters a redeem code in the checkout. The app reads `redeemCodes/{code}` (readable only by the account it was issued for), then in one batched write marks the code `used` (`usedBy`, `usedAt`) and writes `subscriptions/{uid}` with status `active`, `startedBy` `code` and `codeId`. If the subscription is still active, the new period is added after the current `endDate`; otherwise it starts now. |
| Cancel (FR-65), by the Member | The Member updates only their own `subscriptions/{uid}`: `status` from `active` to `ended`, `endDate` set to now (never later than before), and `updatedAt`. No other field may change. The Member can redeem a new code afterwards. |
| Activate, extend, or end (FR-60), by Admin | The Admin writes the Member's `subscriptions/{uid}` (`startedBy` `admin`). Ending sets `status` to `ended`. |
| Request a code (FR-62) | The Member creates `codeRequests/{uid}` with status `pending`. If a pending request exists, the app shows that it is already waiting; after `done`, the Member can set it to `pending` again. |
| Issue a code (FR-63), by the owners | The seed tool (`seed.py --only codes`) creates `redeemCodes/{code}` for one account, for all Members, or for every pending request, and sets those requests to `done`. The owners send the code to the Member. |
| Set plan price (FR-58), by Admin | The Admin updates `config/plan`. |
| Add, edit, or remove a book (FR-31, FR-32), by Admin | The Admin writes `books/{bookId}` (with its `accessType`). |
| Search (FR-06, FR-07) | The catalog is small, so the app loads the book list and filters on the device (title, author, genre, Free or Premium); ISBN search uses an exact match. `searchKeywords` allows a query-based search if the catalog grows. |
| Save reading position (FR-37) | Write `chapter` and `paragraph` to `readingProgress` when the user leaves the Reader or changes chapter. |
| Mark finished (FR-45) | Set `finished` to true and `finishedAt` in `readingProgress`. |
| Subscription notices (FR-47, FR-57) | When the Member opens the Notifications screen, the app creates the `subscription_ending` or `subscription_ended` notice from the Member's own subscription if it does not exist yet. There is no background job. |

**Design assumptions**
| ID | Assumption |
|---|---|
| DA-01 | Payment is simulated, so the checkout alone cannot start Premium. The rules accept a Member's own subscription write only together with marking an unused, unexpired code issued for that Member as used, with `startedBy` `code`, status `active`, and an end date at most the code period plus 1 day (clock difference) after the current end date (or after now). |
| DA-02 | There is one plan with a 30-day period. The price is set by the Admin in `config/plan`. |
| DA-03 | Subscription notices are created on the device when the Notifications screen is opened. Background reminders (WorkManager) are not built. |
| DA-04 | AI access is checked in the app (`AiChatViewModel.send`), not by the server, because the Gemini call is made from the app. The Premium chapter text is still protected by the rules. |
| DA-05 | Redeem codes are created and handed out only by the owners (seed tool with the service-account key). A Member cannot list, create or change codes, except marking their own unused code as used together with the subscription write. |

## 6. Security Rules
The rules enforce NFR-07 and protect Premium text (FR-50). This is the file `implementation/firebase/firestore.rules` as deployed. It is tested with the Firebase emulator: 75 automated tests, run with `npm test` in `implementation/firebase`.

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function signedIn() { return request.auth != null; }
    function isOwner(uid) { return signedIn() && request.auth.uid == uid; }
    function isAdmin() {
      return signedIn() &&
        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }
    function hasActiveSub() {
      return signedIn()
        && exists(/databases/$(database)/documents/subscriptions/$(request.auth.uid))
        && get(/databases/$(database)/documents/subscriptions/$(request.auth.uid)).data.status == 'active'
        && get(/databases/$(database)/documents/subscriptions/$(request.auth.uid)).data.endDate > request.time;
    }
    function canReadText(bookId) {
      return isAdmin()
        || get(/databases/$(database)/documents/books/$(bookId)).data.accessType == 'free'
        || hasActiveSub();
    }
    function subPath(uid) { return /databases/$(database)/documents/subscriptions/$(uid); }
    // A redemption is one batched write: the code is marked used and the subscription is written.
    // The end date may pass the current end by the code period plus 1 day (clock difference).
    function redeemOk(uid, data) {
      let p = /databases/$(database)/documents/redeemCodes/$(data.codeId);
      return exists(p)
        && get(p).data.status == 'unused'
        && get(p).data.forUid == uid
        && get(p).data.expiresAt > request.time
        && getAfter(p).data.status == 'used'
        && getAfter(p).data.usedBy == uid
        && data.endDate > request.time
        && ((hasActiveSub()
              && data.endDate <= get(subPath(uid)).data.endDate + duration.value(get(p).data.periodDays + 1, 'd'))
            || (!hasActiveSub()
              && data.endDate <= request.time + duration.value(get(p).data.periodDays + 1, 'd')));
    }

    match /users/{uid} {
      allow read: if isOwner(uid) || isAdmin();
      allow create: if isOwner(uid) && request.resource.data.role == 'member';
      allow update: if isOwner(uid) && request.resource.data.diff(resource.data)
        .affectedKeys().hasOnly(['name', 'favoriteGenres', 'onboardingDone']);
      allow delete: if false;
      match /readingProgress/{bookId} { allow read, write: if isOwner(uid); }
      match /savedBooks/{bookId}      { allow read, write: if isOwner(uid); }
      match /notifications/{id} {
        allow read, delete: if isOwner(uid);
        allow create: if isOwner(uid) || isAdmin();
        allow update: if isOwner(uid) && request.resource.data.diff(resource.data)
          .affectedKeys().hasOnly(['read']);
      }
    }
    match /books/{bookId} {
      allow read: if signedIn();
      allow write: if isAdmin();
      match /chapters/{chapterNo} { allow read: if canReadText(bookId); allow write: if isAdmin(); }
      match /extras/{doc}         { allow read: if canReadText(bookId); allow write: if isAdmin(); }
    }
    match /subscriptions/{uid} {
      allow read: if isOwner(uid) || isAdmin();
      allow write: if isAdmin();
      // A Member gets Premium only by redeeming their own unused code (no demo write any more).
      allow create, update: if isOwner(uid)
        && request.resource.data.keys().hasOnly(['userId', 'startDate', 'endDate', 'status', 'startedBy', 'codeId', 'updatedAt'])
        && request.resource.data.userId == uid
        && request.resource.data.startedBy == 'code'
        && request.resource.data.status == 'active'
        && redeemOk(uid, request.resource.data);
      // Cancel: a Member may end their own active subscription. The end date can only get earlier.
      allow update: if isOwner(uid)
        && resource.data.status == 'active'
        && request.resource.data.status == 'ended'
        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['status', 'endDate', 'updatedAt'])
        && request.resource.data.endDate <= resource.data.endDate;
    }
    // The code is the document id. A Member can read only a code bound to their own account.
    match /redeemCodes/{code} {
      allow get: if isAdmin() || (signedIn() && resource.data.forUid == request.auth.uid);
      allow list: if isAdmin();
      allow create, delete: if isAdmin();
      allow update: if isAdmin() || (signedIn()
        && resource.data.forUid == request.auth.uid
        && resource.data.status == 'unused'
        && resource.data.expiresAt > request.time
        && request.resource.data.status == 'used'
        && request.resource.data.usedBy == request.auth.uid
        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['status', 'usedBy', 'usedAt'])
        && existsAfter(subPath(request.auth.uid))
        && getAfter(subPath(request.auth.uid)).data.codeId == code);
    }
    // A Member asks the owners for a code. One document per account. The email is read from the account by the owner tool.
    match /codeRequests/{uid} {
      allow read: if isOwner(uid) || isAdmin();
      allow create: if isAdmin() || (isOwner(uid)
        && request.resource.data.keys().hasOnly(['userId', 'status', 'createdAt'])
        && request.resource.data.userId == uid
        && request.resource.data.status == 'pending');
      allow update: if isAdmin() || (isOwner(uid)
        && resource.data.status == 'done'
        && request.resource.data.status == 'pending'
        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['status', 'createdAt']));
      allow delete: if isAdmin();
    }
    match /config/{doc} { allow read: if signedIn(); allow write: if isAdmin(); }
  }
}
```

**Limits of these rules (known and accepted for the demo)**
- Payment is simulated, so a redeem code replaces the payment check: Premium starts only with a code issued by the owners. The owners hand codes out by hand; there is no automatic mail or push notification to them. A real payment backend would replace the codes.
- The subscription check for AI help runs in the app (DA-04). App Check for AI Logic is set to Unenforced; Google plans to enforce it on 2027-01-21.
- Role changes are blocked for users; only the team changes a role in the Firebase console.
- Free books can be read by any signed-in user; Premium text needs an active subscription or an Admin account.

## 7. Indexes
The repository has no `firestore.indexes.json`, so no composite indexes are defined. The app loads the small catalog and filters on the device. If a query ever needs an index, Firestore shows a link to create it.

## 8. Loading Book Data (seed plan)
- The team prepares the data once with a small script kept in the repository (`Implementation/tools/seed/`). It reads the prepared files and writes them to Firestore.
- **Books with full text:** 5 to 10 public-domain books (SRS A-03). The text is split into chapters and paragraphs (see AI Integration Design). Stored summaries are added after a team member checks them.
- **Catalog-only books:** none are seeded. Every seeded book has full text (9 public-domain books). Books without full text are added by an Admin in the app (they always have `hasFullText` false), which is how FR-29 is tested.
- **Accounts:** one Admin account and two or three Member accounts with sample data for testing.
- No personal data of real people is loaded.

## 9. Size and Cost Notes
- One chapter is one document, far below the Firestore document size limit.
- Reading a chapter reads one document; search reads the small catalog once per session. This keeps usage low for the free tier (to be confirmed, see System Architecture section 9).

## 10. Requirement Coverage

| Requirements | Data used |
|---|---|
| FR-01 to FR-05 | `users` |
| FR-06 to FR-10 | `books` |
| FR-11 to FR-18 | Removed in 1.1 (no loans or reservations) |
| FR-19, FR-20, FR-35 | `books` (and the web book APIs) |
| FR-21 to FR-23 | `users.favoriteGenres`, `readingProgress`, `books` |
| FR-24 to FR-30 | `books`, `chapters`, `extras` (text and stored summaries) |
| FR-31, FR-32 | `books`, `chapters` |
| FR-33, FR-34 | Removed in 1.1 |
| FR-36 to FR-41 | `chapters`, `readingProgress` |
| FR-42, FR-45 | `readingProgress` |
| FR-43 | `users` |
| FR-44 | `savedBooks` |
| FR-46 | Settings are stored on the device (DataStore), not in Firestore |
| FR-47, FR-57 | `notifications`, `subscriptions` |
| FR-48 to FR-51 | `books.accessType`, `subscriptions`, `chapters`, `extras` (security rules) |
| FR-52 to FR-56, FR-65 | `subscriptions`, `config/plan` |
| FR-58 | `config/plan` |
| FR-59, FR-60 | `subscriptions`, `users` |
| NFR-07, NFR-08 | Security rules, no storage of AI chat |
