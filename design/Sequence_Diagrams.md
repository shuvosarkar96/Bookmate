# Sequence Diagrams — Bookmate

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-11 | Project team | First version |
| 1.1 | 2026-11 | Project team | Aligned with the finished app: the borrow, reserve, and return diagrams are replaced by subscribe, access check, and Admin subscription diagrams; the summary and scan diagrams are updated |
| 1.2 | 2026-12-06 | Project team | Diagram 3.10 added: a Member cancels their own subscription (FR-65) |

## 1. Purpose
These diagrams show how the parts of Bookmate work together for the main use cases of the SRS. They follow the System Architecture (layers and components), the Database Design (transactions and collections), and the AI Integration Design (text selection, stored summaries, error handling). They are the guide for writing the code and the test cases.

GitHub shows the diagrams automatically. If a viewer does not, paste the diagram text into the Mermaid Live Editor (mermaid.live).

## 2. Diagram List

| Diagram | Use case | Requirements |
|---|---|---|
| 3.1 Register and onboarding | UC-01 | FR-01, FR-43 |
| 3.2 Search and open a book | UC-02 | FR-06, FR-07, FR-09, FR-10 |
| 3.3 Subscribe to read a Premium book | UC-03 | FR-52, FR-53, FR-55 |
| 3.4 Open a book: access check and Premium lock | UC-03, UC-10 | FR-36, FR-48 to FR-51, FR-54 |
| 3.5 Manage a Member subscription (Admin) | UC-09 | FR-59, FR-60 |
| 3.6 AI help while reading (Recap so far) | UC-10 | FR-38 to FR-41, FR-28, FR-30 |
| 3.7 AI book summary | UC-05 | FR-24, FR-29 |
| 3.8 AI recommendation | UC-06 | FR-21 to FR-23 |
| 3.9 Scan an ISBN | UC-07 | FR-19, FR-20, FR-35 |
| 3.10 Cancel a subscription | UC-03 | FR-65 |

Not drawn: login and logout, saved books, settings, notifications, and Admin add or edit book (UC-08). They are simple one-step actions on one collection, described in the Database Design.

## 3. Diagrams

### 3.1 Register and onboarding (UC-01)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Register screen
  participant VM as AuthViewModel
  participant AR as AuthRepository
  participant FA as Firebase Authentication
  participant FS as Firestore
  M->>S: Enter name, email, password
  S->>VM: register(name, email, password)
  VM->>AR: register(...)
  AR->>FA: Create account
  alt Account created
    FA-->>AR: User ID
    AR->>FS: Create users/uid with role member
    FS-->>AR: Saved
    AR-->>VM: Success
    VM-->>S: Go to Onboarding
    M->>S: Pick favorite genres
    S->>VM: saveGenres(list)
    VM->>FS: Update favoriteGenres and onboardingDone
    VM-->>S: Go to Home
  else Email used or weak password
    FA-->>AR: Error
    AR-->>VM: Error with reason
    VM-->>S: Show message
  end
```

### 3.2 Search and open a book (UC-02)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Search screen
  participant VM as SearchViewModel
  participant BR as BookRepository
  participant FS as Firestore
  M->>S: Open Search tab
  S->>VM: load()
  VM->>BR: getCatalog()
  BR->>FS: Read books
  FS-->>BR: Book list
  BR-->>VM: Books
  M->>S: Type a query and set filters
  S->>VM: search(query, filters)
  VM->>VM: Filter on the device by title, author, genre, Free or Premium
  alt Results found
    VM-->>S: Show list
    M->>S: Tap a book
    S->>S: Open Book Detail
  else No result
    VM-->>S: Show empty-result message
  end
```

### 3.3 Subscribe to read a Premium book (UC-03)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Subscription and Checkout screens
  participant VM as CheckoutViewModel
  participant SR as SubscriptionRepository
  participant FS as Firestore
  M->>S: Open the Subscription screen from a locked Premium book
  S->>VM: Load
  VM->>SR: Load plan and subscription
  SR->>FS: Read config/plan and subscriptions/uid
  FS-->>SR: Plan and current subscription or none
  SR-->>VM: Plan, status, end date
  VM-->>S: Show plan, price, 30 days, what it unlocks, status
  M->>S: Enter the redeem code and confirm the Demo payment
  S->>VM: Confirm
  VM->>SR: Redeem the code
  SR->>FS: Read redeemCodes/code
  FS-->>SR: The code (only if it was issued for this Member)
  Note over SR: New end date is the code period (30 days) after the current end date if still active, otherwise after now
  SR->>FS: One batched write: mark the code used and write subscriptions/uid with status active, startedBy code, codeId
  alt Rules accept (own unused code, not expired, end date within the code period plus 1 day)
    FS-->>SR: Saved
    SR-->>VM: Success
    VM-->>S: Show the new end date
  else Rules refuse or no connection
    FS-->>SR: Error
    SR-->>VM: Error
    VM-->>S: Show an error message, nothing changes
  end
```

### 3.4 Open a book: access check and Premium lock (UC-03, UC-10)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Book Detail screen
  participant VM as BookDetailViewModel
  participant FS as Firestore
  M->>S: Open a book
  S->>VM: Load the book
  VM->>FS: Read the book and subscriptions/uid
  FS-->>VM: Book (accessType) and subscription or none
  VM->>VM: Member can read if the book is free, or the subscription is active (status active and end date in the future)
  alt Member can read and the book has full text
    VM-->>S: Show the Read button
    M->>S: Tap Read
    S->>FS: Read chapters (the security rules check access)
    FS-->>S: Chapter text
  else Premium book and no active subscription
    VM-->>S: Show lock card, Subscribe button, and description (the AI summary needs a subscription)
    Note over S,FS: If the chapter text were requested anyway, the security rules refuse it
  else No full text
    VM-->>S: Show the book information without a Read button
  end
```

### 3.5 Manage a Member subscription, by Admin (UC-09)
```mermaid
sequenceDiagram
  autonumber
  actor A as Admin
  participant S as Subscribers screen
  participant VM as SubscribersViewModel
  participant AR as AdminRepository
  participant FS as Firestore
  A->>S: Open Subscribers from the Admin tools
  S->>VM: Load
  VM->>AR: Load Members and their subscriptions
  AR->>FS: Read users and subscriptions
  FS-->>AR: Members and subscriptions
  AR-->>VM: List with status (active until a date, ended, or none)
  VM-->>S: Show the list and the search field
  A->>S: Choose a Member and tap Activate, Extend, or End
  S->>VM: Apply the action
  VM->>AR: Write the subscription
  AR->>FS: Write subscriptions/uid with startedBy admin (End sets status ended)
  alt Saved
    FS-->>AR: Saved
    AR-->>VM: Success
    VM-->>S: Show the new status
  else Error or no connection
    FS-->>AR: Error
    AR-->>VM: Error
    VM-->>S: Show an error message, nothing changes
  end
```

### 3.6 AI help while reading: Recap so far (UC-10)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant R as Reader screen
  participant VM as AiChatViewModel
  participant UC as GetRecap use case
  participant TS as TextSelector
  participant CR as ChapterRepository
  participant PB as PromptBuilder
  participant AI as AiRepository and AiService
  M->>R: Tap floating AI button
  R-->>M: Show AI sheet
  M->>R: Choose Recap so far
  R->>VM: recap(bookId, chapter, paragraph)
  VM->>UC: execute(position)
  UC->>CR: Load stored summaries of earlier chapters
  CR-->>UC: Summaries
  UC->>CR: Load current chapter paragraphs
  CR-->>UC: Paragraphs
  UC->>TS: Keep paragraphs up to the position only
  TS-->>UC: Selected text
  UC->>PB: Build recap prompt
  PB-->>UC: Prompt
  UC->>AI: generateStream(prompt)
  VM-->>R: Show loading state
  alt Answer arrives
    AI-->>VM: Text chunks
    VM-->>R: Show text with notice AI-generated, may be inaccurate
  else Error, timeout or limit
    AI-->>VM: Error
    VM-->>R: Show error message, Member keeps reading
  end
```

### 3.7 AI book summary (UC-05)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Book Detail or AI Chat screen
  participant VM as AiChatViewModel
  participant UC as GetBookSummary use case
  participant BR as BookRepository
  participant AI as AiRepository and AiService
  M->>S: Tap Summarize with AI
  S->>VM: summarize(bookId)
  VM->>UC: execute(bookId)
  UC->>BR: Get book
  BR-->>UC: Book
  alt Member can read the book and a stored summary exists (extras/summary)
    UC-->>VM: Stored summary
    VM-->>S: Show summary with AI notice
  else Member can read the book, it has full text, no stored summary
    UC->>AI: Summarize chapter by chapter, then merge
    AI-->>UC: Summary
    UC-->>VM: Summary
    VM-->>S: Show summary with AI notice
  else No full text, or a locked Premium book
    UC->>AI: Summarize the description only
    AI-->>UC: Summary starting with the description-only notice
    UC-->>VM: Summary
    VM-->>S: Show summary, hide chapter options
  end
```

### 3.8 AI recommendation (UC-06)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as AI tab, Recommend
  participant VM as RecommendViewModel
  participant UC as GetRecommendations use case
  participant BR as BookRepository
  participant AI as AiRepository and AiService
  M->>S: Open Recommend, type a request or use default
  S->>VM: recommend(request)
  VM->>UC: execute(request)
  UC->>BR: Get catalog, favorite genres, recent history
  BR-->>UC: Data
  UC->>AI: Prompt with catalog list and reader profile
  alt Valid JSON answer
    AI-->>UC: Book IDs with reasons
    UC->>UC: Keep only IDs that exist in the catalog, remove duplicates
    UC-->>VM: Recommendations
  else Bad answer or error
    UC->>UC: Use rule-based list by genre match
    UC-->>VM: Rule-based recommendations
  end
  VM-->>S: Show books with reasons and AI notice
  M->>S: Tap a recommended book
  S->>S: Open Book Detail
```

### 3.9 Scan an ISBN (UC-07)
```mermaid
sequenceDiagram
  autonumber
  actor U as Member or Admin
  participant S as Scan screen
  participant VM as ScanViewModel
  participant SR as ML Kit scanner
  participant BR as IsbnLookupRepository
  participant WEB as Google Books and Open Library
  U->>S: Open Scan
  S->>SR: Start ML Kit scanner
  SR-->>VM: ISBN
  VM->>BR: Look up the ISBN
  BR->>BR: Search catalog in Firestore
  alt Found in catalog
    BR-->>VM: Book
    VM-->>S: Open Book Detail
  else Not in catalog
    BR->>WEB: Look up ISBN (Google Books first, then Open Library)
    alt Found online
      WEB-->>BR: Book information
      BR-->>VM: External book
      VM-->>S: Show information, Admin can add to catalog
    else Not found
      VM-->>S: Show Book not found, offer typing the ISBN
    else Both services failed (no connection or service error)
      VM-->>S: Show an error message
    end
  end
```

### 3.10 Cancel a subscription (UC-03, FR-65)
```mermaid
sequenceDiagram
  autonumber
  actor M as Member
  participant S as Profile and Subscription screens
  participant VM as SubscriptionViewModel
  participant SR as SubscriptionRepository
  participant FS as Firestore
  M->>S: Tap Manage subscription on the Profile card
  S->>VM: Load
  VM->>SR: Load plan and subscription
  SR->>FS: Read config/plan and subscriptions/uid
  FS-->>SR: Plan and active subscription
  SR-->>VM: Plan, status active, end date
  VM-->>S: Show the status and the Cancel subscription button (only when active)
  M->>S: Tap Cancel subscription
  S-->>M: Dialog says Premium stops right away, instead of on the end date
  alt Member taps Keep Premium
    S-->>M: Dialog closes, nothing changes
  else Member confirms
    S->>VM: Confirm cancel
    VM->>SR: Cancel the subscription
    SR->>FS: Read subscriptions/uid
    Note over SR: New end date is the earlier of the old end date and now, status ended
    SR->>FS: Update subscriptions/uid with status ended, endDate and updatedAt only
    alt Rules accept (own document, active to ended, end date not later)
      FS-->>SR: Saved
      SR-->>VM: Success
      VM->>SR: Reload the subscription
      VM-->>S: Show the notice, the status Ended on the date, and the Subscribe button
    else Rules refuse or no connection
      FS-->>SR: Error
      SR-->>VM: Error
      VM-->>S: Show an error message, nothing changes
    end
  end
```

## 4. Notes for Implementation
- Every ViewModel call ends in a `UiState` of Success or Error, so each diagram's error branch becomes an error message on screen (FR-30, NFR-04).
- Diagram 3.3 (Member subscribes) and 3.5 (Admin writes a subscription) are the two places where a subscription is written; their test cases must cover the failure branch. The security rules behind diagram 3.4 are covered by the 75 emulator tests in `implementation/firebase`.
- Diagram 3.6 is the most important AI test: the text sent must never include paragraphs after the reader's position (FR-40, FR-41).
- Diagram 3.3 also covers the failure messages for a code that is not valid, already used, or expired (FR-61). "Request a code" writes `codeRequests/{uid}` as pending; the owners then issue codes with the seed tool (FR-62, FR-63).
- Every AI request (Reader sheet, Book Detail summary, AI tab chips and questions) passes `AiChatViewModel.send`, which reads the subscription first (FR-64). Without an active subscription no AI request is sent and a Premium dialog with a Subscribe button is shown.
