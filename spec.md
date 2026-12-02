# Spec: Budget Tracker (Android)

Class project for the Mobile module. A minimal money/budget tracking app, written in Java with Android Studio. Fully offline: everything is stored locally on the device and survives app restarts.

## Goal

Let the user sign in with a local demo account, record income and expenses, and see where their money went. The app must work end to end and be easy to demo.

## Hard requirements (from the teacher)

- Exactly **4 activities** (screens). No more, no fewer.
- Built in **Android Studio**, language **Java**.
- Deliverables, submitted via the class Google Form by **Sunday December 6, 2026**:
  1. Link to a **public GitHub repository**
  2. The **APK** file

## The 4 activities

1. **MainActivity (Login gate + Balance)**
  - On launch, if no session is stored, show a login form (username, password, Login button) inside this activity. After a successful login, show the balance view instead.
  - Balance view: current balance (income minus expenses), buttons to the other screens, and a Logout button.
2. **AddTransactionActivity**: form with amount, label, type (income or expense), category from a fixed list (Food, Transport, Housing, Leisure, Other). Save returns to Main.
3. **TransactionListActivity**: scrollable list of all transactions, newest first, each row showing label, category, signed amount.
4. **SummaryActivity**: expense totals per category.

Why login lives inside MainActivity: a separate LoginActivity would make 5 activities and break the teacher's rule.

## Demo login (local only)

- One fixed demo account, checked on the device only: username `demo`, password `demo1234`. Show these credentials on the login form as a hint.
- No registration, no network, no real authentication. This is a demo.
- The logged-in state is saved locally (SharedPreferences) so the user stays signed in after restart until Logout.
- Wrong credentials show an error message and stay on the login form. Empty fields are rejected.
## Storage (local persistence, not in memory)

- All transactions are saved in a local **SQLite database** using Android's built-in `SQLiteOpenHelper` (no extra library). Data must still be there after the app is closed and reopened.
- The session flag is saved in **SharedPreferences**.
- No in-memory static lists or singletons holding the data. Screens read from the repository every time they appear.
- No network calls, no cloud, no external storage.

## Architecture (clean architecture, kept small)

Single module, split by package, with dependencies pointing inward only:

- `domain` (pure Java, no Android imports)
  - `model`: `Transaction`, `TransactionType`, `Category`
  - `repository`: interfaces `TransactionRepository`, `SessionRepository`
  - `usecase`: `AddTransaction`, `GetTransactions`, `GetBalance`, `GetCategoryTotals`, `Login`, `Logout`, `IsLoggedIn`
- `data`
  - `local`: `AppDatabase` (SQLiteOpenHelper), `TransactionDao`, `SessionStorage` (SharedPreferences)
  - `repository`: `TransactionRepositoryImpl`, `SessionRepositoryImpl` implementing the domain interfaces
- `presentation`
  - the 4 activities, the list adapter, and simple presenter/helper classes if needed. Activities call use cases only, never the database directly.
- `di`: one small `AppContainer` class that builds the database, repositories and use cases by hand (manual dependency injection, no Hilt/Dagger).

Rules: domain knows nothing about Android or data. Presentation depends on domain only. Data implements domain interfaces. Do not over-engineer: no multi-module, no extra frameworks.

## Data model

`Transaction`: `long id`, `double amount`, `String label`, `Category category`, `TransactionType type` (INCOME or EXPENSE), `long timestamp`.

## Non-goals (do not build)

- No real accounts, registration, password reset or network login
- No cloud sync, no network calls
- No charts or external libraries (including Room, Hilt, Dagger, Retrofit)
- No fancy UI: default widgets, simple layouts

## Acceptance criteria

- App compiles and runs on an emulator or phone without crashing.
- Login with `demo` / `demo1234` works; wrong credentials are rejected; Logout returns to the login form; login state persists across restarts.
- A transaction can be added, appears in the list, updates the balance, and shows in the per-category totals.
- Close and reopen the app: transactions are still there.
- Exactly 4 activities, all reachable from Main and able to navigate back.
- Package structure follows the architecture section; no activity touches the database directly.

## Repository

- Public GitHub repo, suggested name: `budget-tracker-android`.
- Short **README**: what the app does, the 4 screens, demo credentials, architecture overview, how to build and run in Android Studio, how to install the APK.