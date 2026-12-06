# Requirements Traceability Matrix (RTM) — Bookmate

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-11 | Project team | First version: requirements, use cases, design, test case IDs |
| 1.1 | 2026-11 | Project team | Aligned with SRS 1.1: loans and reservations removed, FR-48 to FR-60 added (Free/Premium, subscription), test case IDs TC-62 to TC-74 reserved |
| 1.2 | 2026-12 | Project team | Code and Result columns filled from the v1.1 source files and the automated test runs (224 unit tests, 75 rules tests); manual test cases not run yet |
| 1.3 | 2026-12-06 | Project team | Manual smoke test recorded: 10 test cases passed (TC-02, TC-24, TC-28, TC-31, TC-62, TC-63, TC-67, TC-68, TC-75, TC-79), tested by MD NAFIS SADIK on Samsung Z fold 7 |
| 1.4 | 2026-12-06 | Project team | FR-65 added (Member cancels own subscription) with TC-80; counts updated (55 FR in use, 82 rules tests) |

## 1. Purpose
This matrix links every requirement in the SRS to its source, use case, design screen, test case, code, and test result. It shows that nothing in the SRS is forgotten and nothing is built without a reason. It is updated in each phase.

## 2. How to Read It
- **Source:** SR-1 to SR-8 are the business requirements in the System Request. Admin requirements use SR-8 (the SRS calls it "SR value (library staff)"). **Change 1.1** marks requirements added in version 1.1 of the SRS, when borrowing (SR-4) was replaced by Free and Premium books with a subscription. Removed requirements keep their row and ID and are marked removed.
- **Design:** SCR IDs are screens in the UI Design document. "Pending" means the screen is not drawn yet (UI Design version 1.1, section 8).
- **Test case:** IDs are reserved now (TC-01 to TC-47 for FR-01 to FR-47, TC-48 to TC-61 for NFR-01 to NFR-14, TC-62 to TC-74 for FR-48 to FR-60). The Test Plan defines them.
- **Code** and **Result:** Code lists the source files (or the seed tool) that implement the requirement; "-" means no file is named yet. Result "Auto pass" means the named automated tests pass on v1.1 (224 unit tests and 75 rules tests, see `evidence/`); the link from test class to requirement comes from the class names. "Not run" means the manual or review test case has not been run yet; Pass or Fail is entered when it is run.
- Use case "-" means the requirement has no use case yet; it is a simple screen or list.

## 3. Functional Requirements

| ID | Requirement | Priority | Source | Use case | Design | Test case | Code | Result |
|---|---|---|---|---|---|---|---|---|
| FR-01 | Register as a Member | Must | SR-1 | UC-01 | SCR-02 | TC-01 | RegisterScreen, RegisterViewModel, FirebaseAuthRepository, Validators | Not run (manual) |
| FR-02 | Log in and log out | Must | SR-1 | UC-01 | SCR-01, SCR-13 | TC-02 | LoginScreen, LoginViewModel, FirebaseAuthRepository | Pass (manual TC-02, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-03 | View and edit profile | Should | SR-1 | UC-01 | SCR-11; edit screen pending | TC-03 | ProfileScreen, EditProfileScreen, EditProfileViewModel | Not run (manual) |
| FR-04 | Reset forgotten password | Could | SR-1 | UC-01 | Pending | TC-04 | - | Not run (manual) |
| FR-05 | Show screens by role (Member or Admin) | Must | SR-1 | UC-01 | SCR-01, SCR-15 | TC-05 | BookmateApp, Routes, AppUser | Not run (manual) |
| FR-06 | Search by title, author, ISBN | Must | SR-2 | UC-02 | SCR-05 | TC-06 | SearchScreen, SearchViewModel, BookSearch | Not run (manual) |
| FR-07 | Filter and browse by genre and access type (Free or Premium) | Should | SR-2 | UC-02 | SCR-05 | TC-07 | SearchScreen, SearchViewModel, BookSearch | Not run (manual) |
| FR-08 | Home list (new and popular books) | Should | SR-2 | UC-02 | SCR-04 | TC-08 | HomeScreen, HomeViewModel | Not run (manual) |
| FR-09 | Show book details | Must | SR-3 | UC-02 | SCR-06 | TC-09 | BookDetailScreen, BookDetailViewModel | Not run (manual) |
| FR-10 | Show a clear message for no result | Must | SR-2 | UC-02 | SCR-05; state screen pending | TC-10 | SearchScreen, SearchViewModel | Not run (manual) |
| FR-11 | Removed in 1.1: borrow a book | - | - | - | - | TC-11 (removed) | - | - |
| FR-12 | Removed in 1.1: reserve a book | - | - | - | - | TC-12 (removed) | - | - |
| FR-13 | Removed in 1.1: cancel a reservation | - | - | - | - | TC-13 (removed) | - | - |
| FR-14 | Removed in 1.1: show loans and reservations | - | - | - | - | TC-14 (removed) | - | - |
| FR-15 | Removed in 1.1: renew a loan | - | - | - | - | TC-15 (removed) | - | - |
| FR-16 | Removed in 1.1: show loan history | - | - | - | - | TC-16 (removed) | - | - |
| FR-17 | Removed in 1.1: remind before due date (replaced by FR-57) | - | - | - | - | TC-17 (removed) | - | - |
| FR-18 | Removed in 1.1: prevent borrowing when no copy is available | - | - | - | - | TC-18 (removed) | - | - |
| FR-19 | Scan ISBN with the camera | Could | SR-5 | UC-07 | SCR-14 | TC-19 | ScanScreen, ScanViewModel, IsbnScanner, IsbnParsers | Auto pass: IsbnParsersTest; manual not run |
| FR-20 | Show matching or external book information | Could | SR-5 | UC-07 | SCR-14 | TC-20 | DefaultIsbnLookupRepository, RetrofitBookWebSource, IsbnLookupRules | Auto pass: DefaultIsbnLookupRepositoryTest, IsbnLookupRulesTest; manual not run |
| FR-21 | Recommend from genres and history | Should | SR-6 | UC-06 | SCR-04; Recommend tab pending | TC-21 | RuleBasedRecommender, Recommendations, RecommendViewModel, GetRecommendations | Auto pass: RuleBasedRecommenderTest, RecommenderTest; manual not run |
| FR-22 | Recommend from natural-language request | Should | SR-6 | UC-06 | Pending | TC-22 | Recommender, RecommendationParser, PromptBuilder | Auto pass: RecommenderTest, RecommendationParserTest; manual not run |
| FR-23 | Reason for each recommendation, link to detail | Could | SR-6 | UC-06 | Pending | TC-23 | RecommendTab, Recommendation, RecommendationParser | Auto pass: RecommendationParserTest; manual not run |
| FR-24 | AI summary of a whole book | Must | SR-7 | UC-05 | SCR-06, SCR-09 | TC-24 | GetBookSummary, ChunkSummarizer, PromptBuilder | Auto pass: ChunkSummarizerTest, PromptBuilderTest, UseCasesTest; manual Pass (TC-24, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-25 | AI summary of a chapter | Should | SR-7 | UC-05 | SCR-09; picker pending | TC-25 | GetChapterSummary, TextSelector | Auto pass: TextSelectorTest, UseCasesTest; manual not run |
| FR-26 | AI summary of a page range | Could | SR-7 | UC-05 | Pending | TC-26 | VirtualPages, TextSelector | Auto pass: VirtualPagesTest, TextSelectorTest; manual not run |
| FR-27 | Follow-up questions in a chat | Should | SR-7 | UC-05 | SCR-09 | TC-27 | AskAboutBook, AiChatSession, AiChatViewModel | Auto pass: AiChatSessionTest, ChatContextTest, ChatContextPickTest; manual not run |
| FR-28 | Show AI accuracy notice | Must | SR-6, SR-7 | UC-05, UC-06, UC-10 | SCR-08, SCR-09 | TC-28 | AiAnswerCard, AiAnswerController, AiMessages | Auto pass: AiAnswerControllerTest, AiOutputTest; manual Pass (TC-28, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-29 | Chapter or page summaries only with full text; else description-based | Must | SR-7 | UC-05 | Pending | TC-29 | GetDescriptionSummary, PromptBuilder | Auto pass: UseCasesTest, PromptBuilderTest; manual not run |
| FR-30 | Loading state and AI error message | Must | SR-6, SR-7 | UC-05, UC-06, UC-10 | Pending | TC-30 | AiErrorMapper, AiAnswerController, AiError | Auto pass: AiErrorMapperTest, AiAnswerControllerTest, DefaultAiRepositoryTest; manual not run |
| FR-31 | Admin adds a book | Must | SR-8 | UC-08 | SCR-15 | TC-31 | AddBookScreen, AddBookViewModel, BookForm, FirestoreAdminRepository | Auto pass: BookFormTest; manual Pass (TC-31, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-32 | Admin edits or removes a book | Must | SR-8 | UC-08 | Pending | TC-32 | ManageBooksScreen, ManageBooksViewModel, FirestoreAdminRepository | Not run (manual) |
| FR-33 | Removed in 1.1: Admin records a return | - | - | - | - | TC-33 (removed) | - | - |
| FR-34 | Removed in 1.1: Admin views loans and reservations (replaced by FR-59) | - | - | - | - | TC-34 (removed) | - | - |
| FR-35 | Admin fills book data by ISBN lookup | Could | SR-8 | UC-07, UC-08 | SCR-14, SCR-15 | TC-35 | BookFill, AddBookViewModel | Auto pass: BookFillTest; manual not run |
| FR-36 | Read a book in the Reader | Should | SR-7 | UC-10 | SCR-06, SCR-07 | TC-36 | ReaderScreen, ReaderViewModel, FirestoreChapterRepository | Not run (manual) |
| FR-37 | Save and continue reading position | Should | SR-7 | UC-10 | SCR-04, SCR-07 | TC-37 | ReaderViewModel, FirestoreReadingProgressRepository | Not run (manual) |
| FR-38 | Floating AI button in the Reader | Should | SR-7 | UC-10 | SCR-07 | TC-38 | ReaderScreen, ReaderAiSheet | Not run (manual) |
| FR-39 | AI options: summarize chapter, recap, explain, ask | Should | SR-7 | UC-10 | SCR-08 | TC-39 | ReaderAiSheet, ExplainPart, GetRecap, GetChapterSummary, AskAboutBook | Auto pass: RecapUseCasesTest, UseCasesTest; manual not run |
| FR-40 | Use reading position to choose AI text | Should | SR-7 | UC-10 | SCR-08 | TC-40 | TextSelector, ReaderViewModel | Auto pass: TextSelectorPositionTest, TextSelectorTest; manual not run |
| FR-41 | Recap so far without spoilers | Could | SR-7 | UC-10 | SCR-08 | TC-41 | GetRecap, TextSelector | Auto pass: SpoilerSafetyTest, RecapUseCasesTest; manual not run |
| FR-42 | Profile shows current book and finished count | Could | SR-1 | - | SCR-11 | TC-42 | ProfileScreen, ProfileViewModel, MyBooksBuilder | Not run (manual) |
| FR-43 | Onboarding: pick favorite genres | Should | SR-1, SR-6 | UC-01 | SCR-03 | TC-43 | OnboardingScreen, OnboardingViewModel, Genre | Not run (manual) |
| FR-44 | Save a book to a Saved list | Should | SR-2 | - | SCR-06, SCR-12 | TC-44 | FirestoreSavedBooksRepository, BookDetailViewModel, MyBooksBuilder | Auto pass: MyBooksBuilderTest; manual not run |
| FR-45 | Mark finished and show Finished list | Could | Change 1.1 | - | SCR-12 | TC-45 | MyBooksBuilder, MyBooksScreen | Auto pass: MyBooksBuilderTest, MyBooksTabRequestTest; manual not run |
| FR-46 | Settings screen | Should | SR-1 | - | SCR-13 | TC-46 | SettingsScreen, SettingsViewModel, TextSizes, AiInfoScreen | Auto pass: TextSizesTest; manual not run |
| FR-47 | Notifications screen | Could | Change 1.1 | - | New screen (no SCR id) | TC-47 | NotificationsScreen, NotificationsViewModel, NotificationRules | Auto pass: NotificationRulesTest; manual not run |
| FR-48 | Show whether the Member can read the book | Must | Change 1.1 | UC-03 | SCR-06 | TC-62 | AccessRules, AccessChip, BookDetailViewModel | Auto pass: AccessRulesTest; manual Pass (TC-62, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-49 | Free books readable by any Member (AI help needs a subscription, FR-64) | Must | Change 1.1 | UC-10 | SCR-06, SCR-07 | TC-63 | AccessRules, ReaderViewModel | Auto pass: AccessRulesTest, AiAccessRulesTest; manual Pass (TC-63, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-50 | Premium lock card and Subscribe button; text refused by security rules | Must | Change 1.1 | UC-03 | SCR-06 | TC-64 | BookDetailScreen, AccessRules, firestore.rules | Auto pass: AccessRulesTest, rules tests; manual not run |
| FR-51 | Locked Premium book shows book information only (AI summary needs a subscription, FR-64) | Should | Change 1.1 | UC-05 | SCR-06, SCR-09 | TC-65 | BookDetailViewModel, AiChatViewModel, AccessRules | Auto pass: AiAccessRulesTest; manual not run |
| FR-52 | Subscription screen | Must | Change 1.1 | UC-03 | New screen (no SCR id) | TC-66 | SubscriptionScreen, SubscriptionViewModel, Plan | Not run (manual) |
| FR-53 | Simulated checkout (Demo payment) | Must | Change 1.1 | UC-03 | New screen (no SCR id) | TC-67 | CheckoutScreen, CheckoutViewModel, FirestoreSubscriptionRepository | Auto pass: RedeemCodeTest, SubscriptionActionsTest, rules tests; manual Pass (TC-67, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-54 | Premium books lock again after the end date | Must | Change 1.1 | UC-03 | SCR-06, SCR-07 | TC-68 | SubscriptionRules, AccessRules | Auto pass: SubscriptionRulesTest, AccessRulesTest, rules tests; manual Pass (TC-68, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-55 | Renew by subscribing again | Should | Change 1.1 | UC-03 | New screen (no SCR id) | TC-69 | SubscriptionActions, SubscriptionRules | Auto pass: SubscriptionActionsTest, SubscriptionRulesTest; manual not run |
| FR-56 | Subscription status on Profile | Should | Change 1.1 | - | SCR-11 | TC-70 | ProfileScreen, ProfileViewModel, SubscriptionRules | Auto pass: SubscriptionRulesTest; manual not run |
| FR-57 | Remind before the subscription ends | Could | Change 1.1 | - | New screen (no SCR id) | TC-71 | NotificationRules, FirestoreNotificationRepository | Auto pass: NotificationRulesTest; manual not run |
| FR-58 | Admin sets the plan price | Should | SR-8 | UC-09 | New screen (no SCR id) | TC-72 | PlanPriceScreen, PlanPriceViewModel, PlanPrice | Auto pass: PlanPriceTest, rules tests; manual not run |
| FR-59 | Admin lists Members with subscription status | Should | SR-8 | UC-09 | New screen (no SCR id) | TC-73 | SubscribersScreen, SubscribersViewModel, MemberSearch | Auto pass: MemberSearchTest; manual not run |
| FR-60 | Admin activates, extends, or ends a subscription | Should | SR-8 | UC-09 | New screen (no SCR id) | TC-74 | SubscriptionActions, SubscribersViewModel, FirestoreAdminRepository | Auto pass: SubscriptionActionsTest, rules tests; manual not run |
| FR-61 | Redeem a code to start or extend Premium; rules refuse a write without a valid code | Must | Team decision | UC-03 | New screen (no SCR id) | TC-75, TC-76 | RedeemCode, RedeemModels, CheckoutViewModel, firestore.rules | Auto pass: RedeemCodeTest, rules tests; manual Pass (TC-75, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-62 | Request a code from the checkout | Should | Team decision | UC-03 | New screen (no SCR id) | TC-77 | CheckoutViewModel, FirestoreSubscriptionRepository, firestore.rules | Auto pass: rules tests; manual not run |
| FR-63 | Owners issue codes with the seed tool | Should | Team decision | - | - | TC-78 | seed.py | Not run (owner run) |
| FR-64 | AI help only with an active subscription | Must | Team decision | UC-10 | SCR-07, SCR-09 | TC-79 | AiChatViewModel, AccessRules | Auto pass: AiAccessRulesTest; manual Pass (TC-79, 2026-12-06, MD NAFIS SADIK, Samsung Z fold 7) |
| FR-65 | Member cancels own subscription (confirm dialog, Premium and AI stop at once, subscribe again with a new code) | Should | Team decision | UC-03 | New screen (no SCR id) | TC-80 | SubscriptionViewModel, SubscriptionScreen, ProfileScreen, FirestoreSubscriptionRepository, SubscriptionActions, firestore.rules | Auto pass: SubscriptionActionsTest (end logic), rules tests (7 cancel tests); manual not run |

## 4. Non-Functional Requirements

| ID | Category | Requirement | Source | Design / where handled | Test case | Code | Result |
|---|---|---|---|---|---|---|---|
| NFR-01 | Usability | Simple to use, Material Design 3 style | SR value (user experience) | All screens (UI Design) | TC-48 | Theme, Color, Type, components | Not run (manual) |
| NFR-02 | Performance | Search results within 3 s (target) | SR value (less time to find books) | Architecture | TC-49 | BookSearch, FirebaseBookRepository | Not run (manual) |
| NFR-03 | Performance | AI loading indicator at once, answer within 15 s (target) | SR value (quicker understanding) | SCR-08, SCR-09; Architecture | TC-50 | AiAnswerController, AiAnswerCard | Not run (manual) |
| NFR-04 | Reliability | No crash offline, empty result or API failure | SR constraint (AI service and internet) | State screens (pending) | TC-51 | FailureMessage, AiErrorMapper | Auto pass: FailureMessageTest, AiErrorMapperTest; manual not run |
| NFR-05 | Security | No plain-text passwords | SR constraint (security) | Architecture | TC-52 | FirebaseAuthRepository | Not run (review) |
| NFR-06 | Security | API keys not in the public repository | SR constraint (security) | Project Standards; Architecture | TC-53 | .gitignore, AiConfig | Not run (review) |
| NFR-07 | Security | Members cannot use Admin functions or see others' data | SR constraint (security) | Architecture | TC-54 | firestore.rules | Auto pass: rules tests (75 pass, evidence/rules-tests-v1.1.txt) |
| NFR-08 | Privacy | Collect only needed data; sample data in tests | SR constraint (security) | Architecture | TC-55 | - | Not run (review) |
| NFR-09 | Transparency | AI output marked as AI-generated | SR constraint (AI accuracy) | SCR-08, SCR-09, SCR-13 | TC-56 | AiAnswerCard, AiAnswerController | Auto pass: AiAnswerControllerTest, AiOutputTest; manual not run |
| NFR-10 | Legal | Full text only for public-domain books | SR constraint (book text) | Architecture | TC-57 | - | Not run (review) |
| NFR-11 | Compatibility | Runs on the minimum Android version set in Design | SR constraint (platform) | Architecture | TC-58 | - | Not run (manual) |
| NFR-12 | Maintainability | Follow Project Standards; AI provider in one module | Project Standards | Architecture | TC-59 | AiService, FirebaseAiService | Not run (review) |
| NFR-13 | Availability | App works when external services are down | SR constraint (AI service limits) | Architecture | TC-60 | DefaultAiRepository, FailureMessage | Not run (manual) |
| NFR-14 | Testability | Every requirement has a test case | Project Standards | Test Plan | TC-61 | RTM, Test_Plan | Partial: see section 7 |

## 5. Use Case to Requirement

| Use case | Requirements |
|---|---|
| UC-01 | FR-01, FR-02, FR-03, FR-04, FR-05, FR-43 |
| UC-02 | FR-06, FR-07, FR-08, FR-09, FR-10 |
| UC-03 | FR-48 to FR-56, FR-65 |
| UC-04 | (removed in 1.1) |
| UC-05 | FR-24 to FR-30 |
| UC-06 | FR-21, FR-22, FR-23, FR-28, FR-30 |
| UC-07 | FR-19, FR-20, FR-35 |
| UC-08 | FR-31, FR-32, FR-35 |
| UC-09 | FR-58, FR-59, FR-60 |
| UC-10 | FR-36 to FR-41, FR-28, FR-30 |

FR-42, FR-44, FR-45, FR-46, FR-47, and FR-57 have no use case yet (see section 2).

## 6. Risk to Requirement

| Risk | What reduces it |
|---|---|
| R-01 Wrong AI summaries | FR-28, FR-29, FR-41, NFR-09 |
| R-02 AI free tier changes | FR-30, NFR-12, NFR-13 |
| R-03 Not enough time | Priorities (Must, Should, Could) in the SRS |
| R-04 API key leak | NFR-06 |
| R-08 Copyright | FR-29, NFR-10 |
| R-09 Poor book data | FR-10, FR-35 |
| R-10 Chapter splitting | FR-25, FR-37, FR-40 |
| R-12 Needs internet | FR-30, NFR-04, NFR-13 |
| R-16 Late testing | NFR-14, test case IDs TC-01 to TC-80 |

## 7. Status Summary

| Item | Count |
|---|---|
| Functional requirements | 55 in use (Must 20, Should 24, Could 11); 10 removed in 1.1; FR-61 to FR-65 were added after the v1.0 check |
| Non-functional requirements | 14 |
| Screen coverage | Counted for version 1.0 (47 requirements) and not recounted in 1.1. The new screens (Subscription, Checkout, Plan price, Subscribers, Notifications) have no SCR id yet. |
| Requirements with code | Filled in version 1.2 from the v1.1 source files; FR-04, NFR-08, NFR-10 and NFR-11 have no file named yet and show "-" |
| Requirements tested | Automated results filled in (224 unit tests pass; 82 rules tests pass, 75 from v1.1 plus 7 for FR-65). Manual smoke test: 10 cases passed on 2026-12-06 by MD NAFIS SADIK (TC-02, TC-24, TC-28, TC-31, TC-62, TC-63, TC-67, TC-68, TC-75, TC-79); all other manual and review cases show "Not run" until they are run and recorded here |
