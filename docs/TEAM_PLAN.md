# Team Plan: Shahn Bill Reminders (5 members)

Spec: `docs/PROJECT_SPEC.md` · Deadline: **Sun 27 Dec 2026, 11:59 PM Cairo**

The brief has five roles for a team of 4–5. The Domain and Service roles are each split between two people, and the team lead also builds Part 4.
Each member owns one area of code **and** its tests (≥ 2 tests each, 14+ in total; the brief asks for ≥ 10), opens at least one PR and reviews one.

All paths below are relative to `src/main/java/com/shahn/reminders/` (main) or `src/test/java/com/shahn/reminders/` (test).
**NEW** = the member creates the file. **EDIT** = the file exists in the starter.

---

## 1. Overview

| Member | Name | GitHub | Brief role | Area | Works in wave |
|---|---|---|---|---|---|
| **M2** | Mohamed Khalifa | @bn-khalifa | Domain builder A | `Biller`, `Bill` | 1 |
| **M3** | Mohamed Ashraf | @MohamedAshraf19940 | Domain builder B + **Test lead** | outcome records, `InMemoryRepository`, shared test helpers | 1 |
| **M4** | Mostafa Hesham | @Mostafa-Hesham1 | Service builder A | loading the CSV files, `message()` | 2 |
| **M5** | Mohamed Mostafa | @MuhamedMustafaRa | Service builder B | `decide()` | 2 |
| **M1** | Mohammed Nosayer | @MohammedRamy2431 | Team lead + integration + Concurrency builder | batch `run()`, `App`, Part 4 parallel biller checks, README, submission | 3 |

Repository: https://github.com/MohammedRamy2431/shahn-reminders

---

## 2. Incremental signature rule

There is **no up-front contract meeting**. Signatures are decided one wave at a time:

1. **The member whose work comes first (upstream) decides their own signatures freely**: record components, method names, parameters, return types, exception messages.
2. When the upstream PR is merged, its description has a **"Signatures for downstream"** section listing every public type and method others will use.
3. **The member who depends on that work (downstream) adopts those signatures as merged.** They do not change upstream code. If something is really missing, they ask the owner, who adds it in a small follow-up PR.
4. The downstream member **reviews** the upstream PR (see §5), so they agree with the signatures before the merge.
5. While waiting, a downstream member reads the spec, plans their tests and prepares only code that does not use the missing types.

Signatures fixed by the starter or the brief (`Biller.displayName/graceDays/lateFeePiastres/fromCode`, the `Bill` and `Paid` records,
`Repository`, `decide(Bill)`, `message(BillOutcome)`, `NightReport`, `CsvFiles`, `Notifier`, `BillerGateway`) are **not** open for decision.

### Dependency chain: who decides, who adopts

| Wave | Member | Decides (owns the signature of) | Adopts from |
|---|---|---|---|
| 1 | M2 | `Biller` constructor + fields; `Bill` exception messages (the amount message **must** be `amount must be more than 0`) | starter only |
| 1 | M3 | Components of `PaidLate`, `DueSoon`, `Overdue`, `Skipped`, `NotDue`; `InMemoryRepository` internals; `TestSupport` API | starter only |
| 2 | M4 | `DataLoader` API and its result type (e.g. bills + lines read + rejected lines); the `unknown biller "X"` reason text | M2 (`fromCode`, `Bill` errors), M3 (repository, records for `message()`, `TestSupport`) |
| 2 | M5 | Private helpers inside `decide()` (e.g. fee date) | M2 (grace days, late fee), M3 (records, repository, `TestSupport`) |
| 3 | M1 | `ReminderService.run(...)` signature, how counts and late fees are built; `BillerChecks` API | M4 (`DataLoader`, `message()`), M5 (`decide()`), M3 (`Paid` record) |

```
Wave 1        Wave 2                     Wave 3
M2 ──────┬──> M4 (loading, message) ──┬─> M1 (run, App, Part 4, final report test)
M3 ──────┼──> M5 (decide) ────────────┘
         └──> TestSupport used by every test
```

---

## 3. Exactly which files each member touches

### M2: Domain builder A (wave 1)
| File | Action | What |
|---|---|---|
| `main/.../domain/Biller.java` | EDIT | constants with display name, grace days, late fee; constructor; final fields; the 3 getters; `fromCode` (trim, ignore case, `Optional`, never throws) |
| `main/.../domain/Bill.java` | EDIT | compact constructor: no customer / biller / due date, amount ≤ 0 → `IllegalArgumentException` with reason |
| `test/.../domain/BillerTest.java` | NEW | `" electricity "` → ELECTRICITY, `"ELECTRICTY"` / null / blank → empty, values of every biller |
| `test/.../domain/BillTest.java` | NEW | amount −5000 and 0 throw, each missing field throws, a valid bill is created |

### M3: Domain builder B + Test lead (wave 1)
| File | Action | What |
|---|---|---|
| `main/.../domain/BillOutcome.java` | EDIT | add records `PaidLate`, `DueSoon`, `Overdue`, `Skipped`, `NotDue` (leave `Paid` as is) |
| `main/.../repo/InMemoryRepository.java` | EDIT | insertion order, replace on same id, `findById` → `Optional`, unmodifiable `findAll`, `size` |
| `test/.../repo/InMemoryRepositoryTest.java` | NEW | order kept, same id replaces, missing id → empty, `findAll` cannot be changed, `size` |
| `test/.../TestSupport.java` | NEW | shared helpers: fixed `Clock` at 2026-12-20 Cairo, recording `Notifier` (lambda into a list), small builders for bills/customers/payments |

### M4: Service builder A (wave 2)
| File | Action | What |
|---|---|---|
| `main/.../service/DataLoader.java` | NEW | read `customers.csv`, `payments.csv`, `bills.csv` with `CsvFiles` into repositories; broken line → `bills.csv line N: reason`, batch goes on; its result type (record) lives in this file or next to it |
| `main/.../service/ReminderService.java` | EDIT **only `message()`** | exhaustive pattern switch over `BillOutcome` (no `default`), the two text blocks, `today` / `in 1 day` / `in N days` |
| `test/.../service/DataLoaderTest.java` | NEW | real data: 24 bills, lines 14 and 23 rejected with exact reasons, 26 lines read |
| `test/.../service/MessageTest.java` | NEW | exact B-1001 Overdue text, exact B-1009 "is due today" text, `in 1 day` / `in N days` |

### M5: Service builder B (wave 2)
| File | Action | What |
|---|---|---|
| `main/.../service/ReminderService.java` | EDIT **only `decide()`** (+ its private helpers) | the six rules in order, fee date = due + grace, tonight from the Clock |
| `test/.../service/ReminderServiceTest.java` | EDIT (starter file) | one test per outcome (Paid, PaidLate, Skipped ×3 reasons, Overdue, DueSoon, NotDue), rule order (opted out but paid → Paid), fee date exactly tonight → DueSoon 0, days late counted from the **due** date |

### M1: Team lead + integration + Concurrency builder (wave 3)
| File | Action | What |
|---|---|---|
| `main/.../service/ReminderService.java` | EDIT **only add `run(...)`** (+ private helpers) | decide every bill, send reminders through the `Notifier`, count outcomes, sum late fees, build `NightReport`; one call to `BillerChecks` between decide and send, its time goes to `billerCheckTime` |
| `main/.../App.java` | EDIT | replace the TODO: `DataLoader` → `ReminderService` (clock, `ConsoleNotifier`, `FakeBillerGateway`) → `run` → print report and rejected lines |
| `test/.../service/NightBatchTest.java` | NEW | full night report on the real `data/` with the final numbers, 9 biller checks under 1000 ms |
| `main/.../service/BillerChecks.java` | NEW | for DueSoon/Overdue outcomes, call `gateway.isStillOpen` in parallel with `Executors.newVirtualThreadPerTaskExecutor()` + futures, keep the bill order, not open → `Paid(bill, tonight, "BRANCH")`, measure the time |
| `test/.../service/BillerChecksTest.java` | NEW | closed bill → Paid (BRANCH) with order kept, only DueSoon/Overdue checked, 9 checks under 1000 ms |
| `README.md` | EDIT | GitHub repo link, team members, roles |
| `night-report.txt` (project root) | NEW | output of the final run |
| `.gitignore` | EDIT (if needed) | |
| GitHub repo, screenshot, ZIP | n/a | create repo, add members + coach, protect `main`, merge PRs, labelled `mvn test` screenshot, `Sprint3_Project_TeamName.zip` without `target/` |

### Files nobody edits
`io/CsvFiles.java`, `gateway/BillerGateway.java`, `gateway/FakeBillerGateway.java`, `notify/Notifier.java`, `notify/ConsoleNotifier.java`,
`service/NightReport.java`, `domain/Customer.java`, `domain/Payment.java`, `repo/Repository.java`, `test/.../io/CsvFilesTest.java`, `data/*.csv`, `pom.xml` (except M1, if a plugin change is really needed).

### Shared file: `ReminderService.java`
Three members touch it, each **only inside their own method**: M5 `decide()`, M4 `message()`, M1 `run()` (with the Part 4 call).
Because the waves are in order, the edits come in sequence and do not conflict. Always rebase on `main` before opening the PR.

---

## 4. Schedule (today is Thu 24 Dec, so the workshop milestones of 21 and 23 Dec have already passed)

| Day | Wave | Goal |
|---|---|---|
| **Thu 24 Dec** | 1 | M2 + M3 merged (with "Signatures for downstream"); M1 creates the repo and protects `main` |
| **Fri 25 Dec** | 2 → 3 | M4 + M5 merged by midday; M1 `run()` + `App` merged by evening; the report prints on real data |
| **Sat 26 Dec** | 3 | M1 adds Part 4 and locks the full report test; M3 runs the "break a rule, see red" check; self-checks match |
| **Sun 27 Dec** | n/a | M1: README, `night-report.txt`, screenshot, ZIP uploaded well before 11:59 PM; demo rehearsal |

---

## 5. Git workflow and reviews

- Branches: `part1/biller-bill` (M2), `part1/outcomes-repo` (M3), `part2/loading-messages` (M4), `part2/decide` (M5), `part2/run-app` (M1, includes Part 4)
- Small commits with meaningful messages, e.g. `Add DueSoon and Overdue message templates`
- PR (with "Signatures for downstream") → reviewed → M3 confirms `mvn test` green → M1 merges. Nobody pushes to `main`.

### Review pairs: the downstream member reviews the PR they will build on
| PR by | Reviewed by | Why |
|---|---|---|
| M2 | M5 | M5 uses grace days and late fees |
| M3 | M4 | M4 uses the outcome records in `message()` and the repository in loading |
| M4 | M1 | M1 calls `DataLoader` and `message()` from `run()` |
| M5 | M3 | the test lead checks the rule tests |
| M1 | M2 | M2 is free after wave 1 |

Each member reviews exactly one PR.

---

## 6. Demo (6 minutes, after the deadline)

| Segment | Who |
|---|---|
| Run the batch live and show the report | M1 |
| Run `mvn test` live | M3 |
| Show one reviewed PR | M4 or M5 |
| Design choice: why outcomes are sealed records + exhaustive switch | M2 / M3 |
| Virtual threads: sequential ~1800 ms vs parallel | M1 |

Everyone must be able to explain **any** class, so read each other's PRs and not only your own area.
