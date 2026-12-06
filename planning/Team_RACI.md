# Bookmate Team RACI and Expertise

Team: Sarkar Shuvo, Karmaker Sudipta, Sadik Md Nafis. State: after release tag v1.1.

## 1. How to read the table
- **R** = Responsible (does the work). **A** = Accountable (owns the result; one owner per row). **C** = Consulted. **I** = Informed.
- **A/R** = owns the result and also does the work.

## 2. RACI matrix

| # | Work area | Shuvo | Sudipta | Nafis |
|---|---|---|---|---|
| 1 | Product scope | A/R | C | C |
| 2 | Architecture | A/R | C | I |
| 3 | SRS and RTM | R | R | A/R |
| 4 | Design documents | R | R | A |
| 5 | Firestore data model and security rules | C | A/R | I |
| 6 | Firebase project, access, google-services.json, App Check | A | R | I |
| 7 | Seed tool and demo data (9 full-text books, 4 accounts) | I | A/R | C |
| 8 | Android features | A/R | R | I |
| 9 | AI integration (AiService) | A/R | C | I |
| 10 | Unit tests (224 at v1.1) | A/R | R | C |
| 11 | Firestore rules tests (75 at v1.1) | I | A/R | C |
| 12 | Test Plan, manual tests, bug reports | C | C | A/R |
| 13 | Bug fixing | A/R | R | C |
| 14 | Pull request review and merge (1 approval needed) | A/R | R | R |
| 15 | README | A | R | C |
| 16 | Documents aligned with the code (PR 9 and 10) | I | R | A |
| 17 | Release check and final demo | A/R | R | R |

## 3. Who does what (from the project records)
- **Sarkar Shuvo (lead, Android, AI):** project lead and repository owner. Android app, AI integration through AiService, unit tests for logic and AI parts, fixes critical bugs, approves the release. Source: README, Staffing Plan, Test Plan.
- **Karmaker Sudipta (backend and data):** Firestore data model and security rules, 75 rules tests, seed tool and test data, Premium and subscription rules, co-develops app features, keeps documents aligned with the code. Source: Staffing Plan, Test Plan, pull requests.
- **Sadik Md Nafis (QA and documents):** owns the Test Plan, runs manual and system tests, writes bug reports, updates RTM results, checks format and consistency of documents. Source: Staffing Plan, Test Plan, Project Standards.

## 4. Notes
- The owner (A) in rows 1, 2, 4, 6, 9 and 15 is an assumption from the roles above. The team should confirm it.
- Rows 3 and 4: Shuvo is marked R because the git history shows he first wrote the RTM, System Architecture, AI Integration Design and Sequence Diagrams. Row 4 owner: the Staffing Plan says Shuvo leads design, but A is Nafis; the team decides.
- Numbers of automated tests (224 unit, 75 rules) are from the v1.1 clean-clone check (see evidence/).
