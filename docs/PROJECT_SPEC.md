# Project Spec — Shahn Bill Reminders, Rebuilt in Modern Java

Sources: `Project-brief-(PDF).pdf` and the starter ZIP `shahn-reminders` (its `README.md` is in the repo root).
This file merges both into one spec. If this file and the brief disagree, the brief and starter README win.

---

## 1. Goal

Rebuild Shahn's nightly bill-reminder batch as a small Maven service on **Java 21** (`maven.compiler.release` 21; JDK 21+ works, 27 is installed).
It reads customers, bills and payments from CSV files, decides how each bill ends **tonight**, sends the right reminders through a `Notifier`, and prints a `NightReport`.

- **Tonight** = Sunday **2026-12-20**, Africa/Cairo (`App.CAIRO`), always from `LocalDate.now(clock)`.
- **Money** is in piastres (`long`, 100 piastres = 1 EGP). Never use `double`.
- **Team project**: 4–5 people, one GitHub repo, branches + reviewed PRs, green `mvn test` before every merge.

## 2. Dates and deadlines

| When | What is done |
|---|---|
| Mon 21 Dec 2026 (Coach Workshop 1) | Part 2: the full night report on the real data |
| Wed 23 Dec 2026 (Coach Workshop 2) | Part 3 tests and Part 4 done |
| **Sun 27 Dec 2026, 11:59 PM Cairo** | Final ZIP on the LMS (−5% per late day; max 2 attempts, last one graded) |
| After the deadline | 6-minute demo with the coach |

## 3. Project layout (exact names from the brief, do not rename)

```
pom.xml                      com.shahn:shahn-reminders · Java 21 · JUnit 5.11.4 · exec-maven-plugin (main = App)
README.md                    starter README (billers, rules, messages, tests); add repo link + team + roles
data/customers.csv           10 customers
data/bills.csv               26 data lines, 2 broken on purpose (lines 14 and 23)
data/payments.csv            8 payments
data/biller_open.csv         bills closed at a branch today (B-1014, B-1015)
docs/PROJECT_SPEC.md         this file
src/main/java/com/shahn/reminders/
  App.java                   batch entry point            TODO Part 2 (wiring)
  domain/Biller.java         enum                         TODO Part 1
  domain/Bill.java           record                       TODO Part 1 (compact constructor)
  domain/BillOutcome.java    sealed interface + records   TODO Part 1 (5 outcomes missing)
  domain/Customer.java       record                       given
  domain/Payment.java        record                       given
  repo/Repository.java       interface                    given
  repo/InMemoryRepository.java generic <T, ID>            TODO Part 1
  io/CsvFiles.java           CSV reader                   given, do not change
  notify/Notifier.java       @FunctionalInterface         given
  notify/ConsoleNotifier.java                             given
  gateway/BillerGateway.java interface                    given
  gateway/FakeBillerGateway.java  200 ms per call         given, do not change
  service/ReminderService.java  decide(), message()       TODO Part 2 (+ Part 4)
  service/NightReport.java   record + print() + egp()     given, do not change print()
src/test/java/com/shahn/reminders/
  io/CsvFilesTest.java       given, green
  service/ReminderServiceTest.java                        TODO Part 3 (≥ 10 tests)
```

Run: `mvn test` and `mvn -q compile exec:java` (args: data folder, run date; defaults `data`, `2026-12-20`).

## 4. Part 1 · Domain (25% of scope)

### 4.1 `Biller` enum
Fields set by a constructor and kept in `final` fields: `displayName`, `graceDays`, `lateFeePiastres`.

| Code | Display name | Grace days | Late fee |
|---|---|---|---|
| ELECTRICITY | Electricity | 3 | 3000 (30.00 EGP) |
| WATER | Water | 5 | 1500 (15.00 EGP) |
| GAS | Gas | 3 | 2000 (20.00 EGP) |
| INTERNET | Internet | 0 | 2500 (25.00 EGP) |
| MOBILE | Mobile | 0 | 1000 (10.00 EGP) |

`static Optional<Biller> fromCode(String code)`: trims, ignores case, **never throws** (null/blank/unknown → `Optional.empty()`).
- `" electricity "` → `ELECTRICITY`; `"ELECTRICTY"` → `Optional.empty()`.

### 4.2 `Bill` record
`Bill(String billId, String customerId, Biller biller, long amountPiastres, LocalDate dueDate)`.
The compact constructor throws `IllegalArgumentException` with a message that says why when: no customer, no biller, no due date, or amount ≤ 0.
The amount message must make the rejected-line text `amount must be more than 0` (see 5.1).
- `amountPiastres = -5000` → `IllegalArgumentException`.

### 4.3 `BillOutcome` sealed interface
Every outcome is a record implementing `BillOutcome` with `Bill bill()`. `Paid(Bill bill, LocalDate paidOn, String channel)` is given; add:

| Record | Data it needs (suggested) |
|---|---|
| `PaidLate` | bill, paidOn, lateFeePiastres |
| `DueSoon` | bill, daysLeft, feeDate |
| `Overdue` | bill, daysLate, lateFeePiastres |
| `Skipped` | bill, reason |
| `NotDue` | bill |

Every `switch` over `BillOutcome` uses type/record patterns and has **no `default`**.

### 4.4 `InMemoryRepository<T, ID>`
Built on `Function<T, ID> idOf` (pass a method reference, e.g. `Customer::customerId`).
- keeps insertion order (e.g. `LinkedHashMap`); saving the same id again replaces the item
- `findById` → `Optional<T>`; `findAll` → unmodifiable list; `size`

**Part 1 has its own tests** (Biller, Bill, repository).

## 5. Part 2 · Loading, deciding, messages, report (30% of scope)

### 5.1 Loading
Load the three CSVs with `CsvFiles.read` into repositories:
- customers by `customerId`, payments by `billId`, bills (list or repository by `billId`)
- `customers.csv` phone may be empty (`""`), `optedOut` is `true/false`
- A broken bill line is **not loaded**: record `bills.csv line N: reason` (N = file line number, header = line 1) and go on.

Expected rejected lines on the real data:
```
bills.csv line 14: unknown biller "ELECTRICTY"
bills.csv line 23: amount must be more than 0
```
`Lines read` counts all 26 data lines, including the rejected ones.

### 5.2 `decide(Bill)`: the rules, in this order
Fee date = due date + biller grace days. Tonight = `LocalDate.now(clock)`.

| # | Condition | Outcome |
|---|---|---|
| 1 | Payment exists, paid on or before the fee date | `Paid` |
| 2 | Payment exists, paid after the fee date | `PaidLate` (biller late fee) |
| 3 | No payment; customer unknown, opted out, or no phone | `Skipped` (reason), no message |
| 4 | No payment; tonight after fee date | `Overdue` (days late = tonight − **due** date; late fee), reminder |
| 5 | No payment; fee date is tonight or ≤ 3 days away | `DueSoon` (days left = fee date − tonight), reminder |
| 6 | Anything else | `NotDue`, no message |

Payment is checked **before** opt-out (B-1020).

### 5.3 `message(BillOutcome)`: switch with patterns + text blocks
DueSoon (display name, bill id, amount, `today` / `in 1 day` / `in N days`, fee date yyyy-MM-dd, late fee):
```
Shahn: your %s bill %s of %s EGP is due %s.
Pay by %s to avoid a %s EGP late fee.
```
Overdue (display name, bill id, amount, days late, late fee):
```
Shahn: your %s bill %s of %s EGP is %d days late.
A late fee of %s EGP applies. Pay in the Shahn app today.
```
Amounts are formatted with `NightReport.egp(...)` (e.g. `415.00`). Reminders go through `Notifier.send(phone, text)`.

### 5.4 Night report
`Late fees` = the fees of every `PaidLate` and `Overdue` bill. `Reminders sent` = messages actually sent.
`NightReport.print()` must not be changed.

## 6. Part 3 · Tests (20% of scope)
At least **10** JUnit 5 tests of your own, each with `Clock.fixed(...)` and a `Notifier` lambda that records messages in a list:
- each of the six outcomes
- rule order: a paid bill of an opted-out customer is `Paid`
- fee date exactly tonight → `DueSoon`, 0 days, "is due today"
- a broken line is rejected with its line number, and the batch goes on
- the exact text of both messages
- the full night report for the real data in `data/`
- Part 1 tests: `fromCode`, `Bill` validation, repository behaviour

Breaking any rule on purpose must turn at least one test red.

## 7. Part 4 · Parallel biller checks (15% of scope)
Before a reminder goes out (only `DueSoon` / `Overdue` bills), call `gateway.isStillOpen(billId)` (200 ms each).
- Run all checks at the same time: `Executors.newVirtualThreadPerTaskExecutor()` + futures.
- Measure the time and put it in `NightReport.billerCheckTime`.
- A bill that is no longer open → `Paid` with channel `BRANCH`, no message.
- Keep the results in the same order as the bills.
- Expected: **9** checks; B-1014 and B-1015 become Paid; well under 1000 ms (sequential ≈ 1800 ms).

## 8. Expected results for 2026-12-20 (worked out from the data and the rules)

| Line | Bill | Customer | Biller | Due → fee date | Before Part 4 | Final (with Part 4) |
|---|---|---|---|---|---|---|
| 2 | B-1001 | C-01 Mostafa | Electricity 415.00 | 12-15 → 12-18 | Overdue 5 d, 30.00 | same |
| 3 | B-1002 | C-01 | Internet 300.00 | 12-21 → 12-21 | DueSoon 1 d | same |
| 4 | B-1003 | C-02 | Water | 12-10 → 12-15 | Paid (12-14) | same |
| 5 | B-1004 | C-02 | Mobile | 12-18 → 12-18 | PaidLate (12-19), 10.00 | same |
| 6 | B-1005 | C-03 | Gas | 12-22 → 12-25 | NotDue | same |
| 7 | B-1006 | C-03 | `electricity ` | 12-19 → 12-22 | DueSoon 2 d | same |
| 8 | B-1007 | C-04 (opted out) | Electricity | 12-12 → 12-15 | Skipped (opted out) | same |
| 9 | B-1008 | C-05 (no phone) | Water | 12-17 → 12-22 | Skipped (no phone) | same |
| 10 | B-1009 | C-06 | Internet 300.00 | 12-20 → 12-20 | DueSoon 0 d ("is due today") | same |
| 11 | B-1010 | C-06 | Gas | 12-05 → 12-08 | Paid (12-07) | same |
| 12 | B-1011 | C-07 | Mobile | 12-14 → 12-14 | Overdue 6 d, 10.00 | same |
| 13 | B-1012 | C-07 | Electricity | 12-11 → 12-14 | PaidLate (12-16), 30.00 | same |
| 14 | B-1025 | — | `ELECTRICTY` | — | **rejected** | rejected |
| 15 | B-1013 | C-08 | Water | 12-28 → 01-02 | NotDue | same |
| 16 | B-1014 | C-08 | Internet | 12-16 → 12-16 | Overdue 4 d, 25.00 | **Paid (BRANCH)** |
| 17 | B-1015 | C-09 | Electricity | 12-18 → 12-21 | DueSoon 1 d | **Paid (BRANCH)** |
| 18 | B-1016 | C-09 | Gas | 12-09 → 12-12 | Paid (12-12, on fee date) | same |
| 19 | B-1017 | C-10 | Mobile | 12-22 → 12-22 | DueSoon 2 d | same |
| 20 | B-1018 | C-10 | Water | 12-13 → 12-18 | Overdue 7 d, 15.00 | same |
| 21 | B-1019 | C-02 | Electricity | 12-30 → 01-02 | NotDue | same |
| 22 | B-1020 | C-04 (opted out) | Internet | 12-19 → 12-19 | Paid (12-19), payment before opt-out | same |
| 23 | B-1026 | — | Mobile −50.00 | — | **rejected** | rejected |
| 24 | B-1021 | C-06 | Electricity | 12-13 → 12-16 | PaidLate (12-18), 30.00 | same |
| 25 | B-1022 | C-03 | Mobile | 12-10 → 12-10 | Paid (12-09) | same |
| 26 | B-1023 | C-11 (unknown) | Water | 12-19 → 12-24 | Skipped (unknown customer) | same |
| 27 | B-1024 | C-01 | Gas | 12-23 → 12-26 | NotDue | same |

Totals before Part 4: Paid 5 · Paid late 3 · Due soon 5 · Overdue 4 · Skipped 3 · Not due 4 (9 reminders).
Late fees: PaidLate 10 + 30 + 30 = 70.00, Overdue 30 + 10 + 15 = 55.00 (no B-1014 fee once it is Paid), total **125.00 EGP**.

### 8.1 Self-checks (final, from the brief)
```
Shahn night report · 2026-12-20
Lines read: 26 · Rejected lines: 2
Paid 7 · Paid late 3 · Due soon 4 · Overdue 3 · Skipped 3 · Not due 4
Reminders sent: 7 · Late fees: 125.00 EGP
Biller checks took <well under 1000> ms
```
- B-1001 message: `Shahn: your Electricity bill B-1001 of 415.00 EGP is 5 days late.` / `A late fee of 30.00 EGP applies. Pay in the Shahn app today.`
- B-1009: DueSoon, 0 days left, "is due today", pay by 2026-12-20.
- B-1020: Paid (payment checked before opt-out).

## 9. Team roles

| Role | Owns |
|---|---|
| Team lead | Plan and repo; merges PRs; submits the ZIP |
| Domain builder | Part 1: Biller, Bill, BillOutcome, InMemoryRepository |
| Service builder | Part 2: loading, decide(), message(), the report |
| Concurrency / I/O builder | Part 4 |
| Test lead | Part 3: test plan and tests; runs `mvn test` before every merge |
| Everyone | Writes code and tests, reviews one PR, can explain any class |

## 10. Submission
One ZIP `Sprint3_Project_TeamName.zip` (team lead uploads):
- the Maven project **without `target/`**
- a labelled screenshot of the green `mvn test` run
- `night-report.txt` (the batch output)
- `README.md` with the GitHub repo link, team members and their roles

Add the coach as a GitHub collaborator before the demo. Use only the case data; no real personal data.

## 11. Assessment (pass ≥ 60%)
**Scope:** Part 1 25% · Part 2 30% · Part 3 20% · Part 4 15% · Demo + README 10%.
**Quality:** matches every self-check 35% · modern Java (records, sealed + exhaustive switch, Optional, Clock, no double for money) 30% · tests prove each rule 20% · Git teamwork (branches, reviewed PRs from every member, meaningful commits) 15%.

## 12. Stretch (optional)
- Quiet hours with `LocalTime`: no message 22:00–08:00 Cairo; keep those reminders for the morning; test with the Clock.
- Read bills with `Files.lines` + a stream, with a short note on why it holds less in memory (Session 9).
