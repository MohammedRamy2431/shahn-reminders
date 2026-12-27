# Shahn Bill Reminders: Sprint 3 Team Project

We are rebuilding Shahn's nightly bill-reminder batch in modern Java 21. It reads `data/*.csv`, decides how every bill ends tonight (2026-12-20, Cairo), sends reminders and prints a night report.
Everything here is fictional: customers, phone numbers and bills.

**Repository:** https://github.com/MohammedRamy2431/shahn-reminders · **Deadline:** Sun 27 Dec 2026, 11:59 PM Cairo

## Team and who does what

| Member | Name (GitHub) | Role | You build (branch) | Wave |
|---|---|---|---|---|
| M1 | Mohammed Nosayer ([@MohammedRamy2431](https://github.com/MohammedRamy2431)) | Team lead + integration + Concurrency builder | `ReminderService.run()`, `App.java`, `BillerChecks` (virtual threads), `NightBatchTest`, `BillerChecksTest`, README, submission (`part2/run-app`) | 3 |
| M2 | Mohamed Khalifa ([@bn-khalifa](https://github.com/bn-khalifa)) | Domain builder A | `Biller`, `Bill`, `BillerTest`, `BillTest` (`part1/biller-bill`) | 1 |
| M3 | Mohamed Ashraf ([@MohamedAshraf19940](https://github.com/MohamedAshraf19940)) | Domain builder B + Test lead | 5 outcome records in `BillOutcome`, `InMemoryRepository`, `InMemoryRepositoryTest`, `TestSupport` (`part1/outcomes-repo`) | 1 |
| M4 | Mostafa Hesham ([@Mostafa-Hesham1](https://github.com/Mostafa-Hesham1)) | Service builder A | `DataLoader` (CSV loading + rejected lines), `ReminderService.message()`, `DataLoaderTest`, `MessageTest` (`part2/loading-messages`) | 2 |
| M5 | Mohamed Mostafa ([@MuhamedMustafaRa](https://github.com/MuhamedMustafaRa); commits also as [@MuhammedMustafa12](https://github.com/MuhammedMustafa12)) | Service builder B | `ReminderService.decide()`, `ReminderServiceTest` (`part2/decide`) | 2 |

The exact files each person touches, the schedule and the demo split are in **[docs/TEAM_PLAN.md](docs/TEAM_PLAN.md)**.
The full spec, rules and expected results are in **[docs/PROJECT_SPEC.md](docs/PROJECT_SPEC.md)**.

## How we work (quick rundown)

1. **Waves.** Wave 1 (M2, M3) → wave 2 (M4, M5) → wave 3 (M1, including Part 4). Start coding against someone's types only after their PR is merged.
2. **Signatures are decided by whoever comes first.** Your PR description ends with a **"Signatures for downstream"** section (public records/methods others will use). The next member uses them as they are. Need a change? Ask the owner.
3. **Branch → PR → review → merge.** Never push to `main`. Your reviewer is the member who builds on your work:
   M2→M5 · M3→M4 · M4→M1 · M5→M3 · M1→M2. GitHub Actions runs `mvn test` on every PR (the **mvn test** check must be green), M3 confirms, then M1 merges.
4. **Stay in your files.** In `ReminderService.java`, touch only your own method. Do not edit `CsvFiles`, `FakeBillerGateway`, `NightReport`, the notifiers, `Customer`, `Payment`, `Repository` or `data/`.
5. **Rules that are graded:** money is `long` piastres (never `double`); time only via the `Clock` (never `LocalDate.now()` without it); `Optional` instead of null; every switch over `BillOutcome` uses patterns and has **no `default`**; exact names from the brief.
6. **Tests:** JUnit 5, fixed `Clock`, a `Notifier` lambda that records messages (use M3's `TestSupport`). At least 2 tests each.
7. **Commits:** small, with meaningful messages, e.g. `Add Overdue message template`.

## Pull requests and reviews

Every member's work went in through a pull request reviewed by a teammate (state as of 27 Dec 2026).
Full history: https://github.com/MohammedRamy2431/shahn-reminders/pulls?q=is%3Apr

| PR | Part | Author | Reviewed by | Review | State |
|---|---|---|---|---|---|
| [#1](https://github.com/MohammedRamy2431/shahn-reminders/pull/1) | Setup: team roster and repo link | M1 Mohammed Nosayer | none (repo setup) | n/a | Merged 24 Dec by M1 |
| [#2](https://github.com/MohammedRamy2431/shahn-reminders/pull/2) | Setup: GitHub Actions runs `mvn test` on every PR | M1 Mohammed Nosayer | none (repo setup) | n/a | Merged 24 Dec by M1 |
| [#3](https://github.com/MohammedRamy2431/shahn-reminders/pull/3) | Part 1: `Biller`, `Bill` + tests | M2 Mohamed Khalifa | M5 Mohamed Mostafa | Approved 25 Dec | Merged 25 Dec by M1 |
| [#4](https://github.com/MohammedRamy2431/shahn-reminders/pull/4) | Part 1: outcome records, `InMemoryRepository`, `TestSupport` | M3 Mohamed Ashraf | M4 Mostafa Hesham | Approved 25 Dec | Merged 26 Dec by M1 |
| [#5](https://github.com/MohammedRamy2431/shahn-reminders/pull/5) | Part 2: `decide()` + tests | M5 Mohamed Mostafa (PR from @MuhamedMustafaRa, commit from @MuhammedMustafa12) | M3 Mohamed Ashraf | Approved 26 Dec | Merged 26 Dec by M3 |
| [#6](https://github.com/MohammedRamy2431/shahn-reminders/pull/6) | Part 2: CSV loading, `message()` + tests | M4 Mostafa Hesham | M1 Mohammed Nosayer | Approved 27 Dec | Merged 27 Dec by M1 |
| [#7](https://github.com/MohammedRamy2431/shahn-reminders/pull/7) | Part 2 + Part 4: `run()`, `App`, `BillerChecks` + tests | M1 Mohammed Nosayer | M2 Mohamed Khalifa | Approved 27 Dec | Merged 27 Dec by M2 |
Every PR had to pass the **mvn test** check before merging; `main` needs 1 approval and accepts no direct pushes.

## Done means
`mvn -q compile exec:java` prints:
```
Shahn night report · 2026-12-20
Lines read: 26 · Rejected lines: 2
Paid 7 · Paid late 3 · Due soon 4 · Overdue 3 · Skipped 3 · Not due 4
Reminders sent: 7 · Late fees: 125.00 EGP
Biller checks took <well under 1000> ms
```
and `mvn test` is green.

---

# Reference (from the starter)

## Run it
- IntelliJ: File > Open > the folder with pom.xml, then run `App` and the tests.
- Terminal: `mvn test` and `mvn -q compile exec:java` (arguments: data folder, run date; defaults `data` and `2026-12-20`).
- Java 21 or newer. Money is in piastres (`long`), never `double`.

## Billers
| Code in bills.csv | Display name | Grace days | Late fee |
|---|---|---|---|
| ELECTRICITY | Electricity | 3 | 30.00 EGP (3000 piastres) |
| WATER | Water | 5 | 15.00 EGP (1500 piastres) |
| GAS | Gas | 3 | 20.00 EGP (2000 piastres) |
| INTERNET | Internet | 0 | 25.00 EGP (2500 piastres) |
| MOBILE | Mobile | 0 | 10.00 EGP (1000 piastres) |

`Biller.fromCode` trims and ignores case: ` electricity ` is ELECTRICITY. Anything else (for example `ELECTRICTY`) is `Optional.empty()`.

## Deciding a bill (in this order)
Fee date = due date + the biller's grace days. Tonight = `LocalDate.now(clock)`.
1. A payment exists and was made on or before the fee date: `Paid`.
2. A payment exists and was made after the fee date: `PaidLate`, with the biller's late fee.
3. No payment, and the customer is unknown, opted out, or has no phone: `Skipped`, with the reason. No message.
4. No payment, and tonight is after the fee date: `Overdue`, with the days late (tonight minus the due date) and the late fee. Reminder.
5. No payment, and the fee date is tonight or at most 3 days away: `DueSoon`, with the days left (fee date minus tonight). Reminder.
6. Anything else: `NotDue`. No message.

Late fees in the report = the fees of every `PaidLate` and `Overdue` bill.

## Broken bill lines
A line whose biller is unknown, or whose amount is 0 or less, is not loaded. Record `bills.csv line N: reason`
(N = the line number in the file, header = line 1) and go on with the next line.

## Messages (use text blocks; %s and %d as in String.formatted)
DueSoon:
```
Shahn: your %s bill %s of %s EGP is due %s.
Pay by %s to avoid a %s EGP late fee.
```
(display name, bill id, amount, `today` / `in 1 day` / `in N days`, fee date as yyyy-MM-dd, late fee)

Overdue:
```
Shahn: your %s bill %s of %s EGP is %d days late.
A late fee of %s EGP applies. Pay in the Shahn app today.
```
(display name, bill id, amount, days late, late fee). Amounts use `NightReport.egp(...)`, for example `415.00`.

## Part 4
Before a reminder is sent, `FakeBillerGateway.isStillOpen(billId)` asks the biller whether the bill is still open (200 ms a call). A bill that is no longer open was paid at a branch today: it becomes `Paid` with channel `BRANCH` and gets no message. Run the checks in parallel with virtual threads and put the time they took in the report.

## Tests every team must have (at least 10 in total)
- each of the six outcomes, with a fixed `Clock`
- rule order: a paid bill of an opted-out customer is `Paid`
- a fee date that is exactly tonight (`DueSoon`, 0 days, "is due today")
- a broken line is rejected with its line number, and the batch goes on
- the exact text of both messages, checked through a `Notifier` lambda that records messages in a list
- the full night report for the real data in `data/`
