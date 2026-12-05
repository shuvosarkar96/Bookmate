# Project Schedule (Gantt Chart) — Bookmate

## 1. What this chart shows

This is the schedule **as it was carried out**. It was built on 2026-12-05 from the dates of the commits, merged pull requests and release tags in this repository (`git log`). It is not the original plan.

- **Planned period** (Staffing Plan, section 1): 2026-10-12 to about mid-December 2026, about 9 weeks.
- **Planned order of work** (project context): System Request, Feasibility Analysis, Staffing Plan, Project Standards, Risk Assessment, SRS, Design, Implementation.
- **Result:** the work followed this order. The release tags `v1.0` and `v1.1` are dated 2026-12-05, which is the end of week 8 of the planned 9 weeks.

## 2. Gantt chart

```mermaid
gantt
    title Bookmate schedule as carried out (from the git history)
    dateFormat YYYY-MM-DD
    axisFormat %m-%d
    section Planning and analysis
    Repository and folders               :done, p0, 2026-10-12, 1d
    Planning documents and SRS (first version) :done, p1, 2026-10-19, 1d
    section Design
    RTM, architecture, AI design, sequence diagrams :done, d1, 2026-11-04, 1d
    Database design                      :done, d2, 2026-11-07, 1d
    Test plan and UI design              :done, d3, 2026-11-08, 1d
    section Implementation
    App skeleton, catalog, subscription  :done, i1, 2026-11-18, 2d
    AI help                              :done, i2, 2026-11-20, 1d
    Profile and My Books                 :done, i3, 2026-11-21, 1d
    Polish, fixes, documents aligned     :done, i4, 2026-11-23, 6d
    All books readable, redeem codes, AI needs a subscription :done, i5, 2026-12-05, 1d
    section Release and handover
    RACI, tags v1.0 and v1.1             :done, r1, 2026-12-05, 1d
    Landing page, prototype, this chart  :active, r2, 2026-12-05, 1d
    section Pull requests merged
    PR 2 to 4 (skeleton, catalog, subscription) :milestone, m1, 2026-11-19, 0d
    PR 5 (AI)                            :milestone, m2, 2026-11-20, 0d
    PR 6 (profile and My Books)          :milestone, m3, 2026-11-21, 0d
    PR 7 to 10 (polish, fixes, documents) :milestone, m4, 2026-11-28, 0d
    PR 11 to 15 (books, RACI, redeem codes, documents) :milestone, m5, 2026-12-05, 0d
```

## 3. Where the dates come from

| Item | Date | Source in git |
|---|---|---|
| Repository and folders created | 2026-10-12 | First commits |
| System Request, Feasibility Analysis, Staffing Plan, Project Standards, Risk Assessment, SRS (first versions) | 2026-10-19 | First commit of each file |
| RTM, System Architecture, AI Integration Design, Sequence Diagrams | 2026-11-04 | First commit of each file |
| Database Design | 2026-11-07 | First commit |
| Test Plan, UI Design | 2026-11-08 | First commits |
| First app commit (`implementation/Bookmate`) | 2026-11-18 | First commit in the folder |
| Firebase rules and seed tool | 2026-11-19 | First commits in `implementation/firebase` and `implementation/tools` |
| Pull requests 2, 3, 4 (skeleton, catalog, subscription) | 2026-11-19 | Merge commits |
| Pull request 5 (AI) | 2026-11-20 | Merge commit |
| Pull request 6 (profile and My Books) | 2026-11-21 | Merge commit |
| Pull requests 7 to 10 (polish, bottom bar fix, documents aligned, README note) | 2026-11-28 | Merge commits |
| Pull requests 11 to 15 (all books readable, books and scan fix, RACI, redeem codes, documents) | 2026-12-05 | Merge commits |
| Release tags `v1.0` and `v1.1` | 2026-12-05 | Tags |

## 4. Commits per week

| ISO week | Dates | Commits |
|---|---|---|
| 42 | 10-12 to 10-18 | 10 |
| 43 | 10-19 to 10-25 | 16 |
| 44 | 10-26 to 11-01 | 0 |
| 45 | 11-02 to 11-08 | 8 |
| 46 | 11-09 to 11-15 | 0 |
| 47 | 11-16 to 11-22 | 61 |
| 48 | 11-23 to 11-29 | 19 |
| 49 | 11-30 to 12-06 | 13 |

## 5. How to read the chart

- A bar starts at the first commit of that work. Short bars mean the first version was committed that day. Many documents were changed again later; the last change of the design documents, the SRS and the README is 2026-12-05, when they were aligned with the final app.
- The chart shows what git records. Meetings, work on a local machine before a commit, and reviews that happened outside GitHub do not appear in it.
- The work follows the process in the Project Standards: a branch for each change, a pull request, one approval from another member, then a merge (see `planning/Team_RACI.md`, row 14).
