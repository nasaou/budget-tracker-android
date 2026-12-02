# Agent instructions: Budget Tracker build

You are building the Android app described in `spec.md`. Read it first. These rules override any default instinct to add more.

## Non-negotiables

- **Language: Java.** No Kotlin.
- **IDE/build: Android Studio**, standard Gradle project, recent stable API level. Use the "Empty Views Activity" template, not Compose.
- **Exactly 4 activities**: MainActivity, AddTransactionActivity, TransactionListActivity, SummaryActivity. The demo login is a login form shown inside MainActivity. Do NOT create a LoginActivity, splash screen or settings screen.
- **Local persistence, not memory.** Transactions go in a SQLite database via the built-in `SQLiteOpenHelper`. The login session flag goes in `SharedPreferences`. No static or singleton lists holding data. Data must survive closing the app.
- **Demo login is local only.** Fixed account `demo` / `demo1234`, checked on the device, no network, no registration.
- **No third-party libraries** beyond what the template includes (appcompat, material, constraintlayout). No Room, Hilt, Dagger, Retrofit.

## Architecture: clean architecture, kept small

Packages (single module):

- `domain`: `model` (Transaction, TransactionType, Category), `repository` (interfaces), `usecase` (AddTransaction, GetTransactions, GetBalance, GetCategoryTotals, Login, Logout, IsLoggedIn). Pure Java, no `android.*` imports.
- `data`: `local` (AppDatabase, TransactionDao, SessionStorage), `repository` (implementations of the domain interfaces).
- `presentation`: the 4 activities and the list adapter. Activities call use cases only, never the database or SharedPreferences directly.
- `di`: `AppContainer`, a manual wiring class created in a custom `Application` class. No DI framework.

Dependencies point inward: presentation -> domain <- data. Do not add ViewModel/LiveData/MVVM; plain activities that call use cases and refresh in `onResume` are fine. Do not over-engineer beyond this layout.

## Style

- Minimal, just-working code. Prefer boring and readable over clever.
- Plain XML layouts with standard widgets (TextView, Button, EditText, Spinner, RecyclerView or ListView).
- Small, self-explanatory classes. Comments only where something is non-obvious.

## Build order

1. Create the project and the `domain` package: models, repository interfaces, use cases.
2. `data` package: `AppDatabase`, `TransactionDao`, `SessionStorage`, repository implementations.
3. `AppContainer` and the custom `Application` class (register it in the manifest).
4. `MainActivity`: login form when not logged in (demo / demo1234), balance view plus navigation and Logout when logged in.
5. `AddTransactionActivity` with input validation (reject empty or non-numeric amount).
6. `TransactionListActivity`, newest first.
7. `SummaryActivity`: expense totals per category.
8. Test on an emulator: wrong login, correct login, add income and expenses, check balance, list and summary, close and reopen the app, logout.

## Verification

- Compute expected results by hand for a small test set and confirm the app matches.
- Edge cases: empty list (balance 0, empty summary), invalid amount, empty login fields, wrong password.
- Persistence: force-stop the app, reopen, confirm transactions and login state are still there.
- Confirm there are exactly 4 activities in `AndroidManifest.xml`.

## Deliverables

- Working APK (debug APK from Build > Build APK(s) is acceptable).
- A `README.md` at the repo root: what the app does, the 4 screens, demo credentials, architecture overview, build and run steps, APK install steps.
- Code destined for a public GitHub repo named `budget-tracker-android`; keep it tidy and use the standard Android `.gitignore`.