# Changelog — Bookmate

All notable changes per release. Dates come from the git tags and merged pull requests (PR). Both tags were created on 2026-12-05.

## v1.1 — 2026-12-05

Premium by redeem code, and AI help for subscribers only.

- **Redeem codes (PR #14).** A subscription can start only with a redeem code. A code has 12 characters, belongs to one account, works once, and expires after 14 days. It gives 30 days of Premium. A Member can tap "Request a code" at Checkout; the owners issue the code by hand with the seed tool (`python seed.py --only codes`). The security rules refuse a subscription that has no valid code.
- **AI needs a subscription (PR #14).** Every AI request is checked in one place. Members without an active subscription see the dialog "AI help is a Premium feature" with a Subscribe button. This check is made in the app. The Recommend tab is not blocked.
- **Requirement changes.** FR-49, FR-51, FR-53 and FR-55 were changed, and FR-61 to FR-64 were added (SRS, RTM).
- **Documents aligned with the app (PR #15).** README, SRS, RTM, Test Plan, Database Design, Sequence Diagrams, System Architecture, and AI Integration Design (new section 14, "AI at a Glance").
- **Tests.** 224 unit tests and 75 security rules tests, both passing (see `evidence/`).
- **Team RACI (PR #13).** `planning/Team_RACI.md` added.
- **Landing page, prototype and schedule (PR #17).** `docs/` (GitHub Pages), `planning/Project_Schedule_Gantt.md`, `evidence/unit-tests-v1.1.txt`.

## v1.0 — 2026-12-05

First complete release of the app, documents and tests.

- **App skeleton, catalog and subscription (PR #2, #3, #4).**
- **AI help (PR #5).** Gemini through Firebase AI Logic, using only the text the reader has read.
- **Profile and My Books (PR #6).**
- **Polish and fixes (PR #7, #8).** Interface polish and a bottom bar fix.
- **Documents aligned with the app (PR #9, #10, #12).**
- **All books readable, scan fix (PR #11, #12).**

## Notes

- Payment is simulated. No real money is used.
- The AI subscription check runs in the app, not on a server.
- Google plans to enforce App Check for Firebase AI Logic from 2027-01-21 (see `design/AI_Integration_Design.md`).
