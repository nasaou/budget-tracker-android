# Budget Tracker (Android)

An offline Android budget tracker written in Java for the Mobile module class project. All transactions, predefined categories, and login state are stored locally on the device using SQLite and `SharedPreferences` so data survives app restarts.

## Screens (6 Activities)

1. **`MainActivity` (Login Gate, Dashboard & Recent Transactions)**
   - Shows a local login form when signed out.
   - Once signed in, displays the current balance (`income - expenses`), a compact **Account** button in the top-right header, navigation buttons to the other screens, and a **Recent Transactions** list (latest 5 entries).
2. **`AddTransactionActivity`**
   - Form to record an income or expense with a floating numpad keyboard for amount entry, description label, type (`Expense` / `Income`), and a category picker loaded from SQLite (with a shortcut to manage categories).
   - Validates positive numeric amounts and non-empty labels before saving to SQLite.
3. **`TransactionListActivity`**
   - Scrollable list of all recorded transactions, ordered newest first, displaying label, category, and signed amount.
   - **Tap** a transaction to edit it: the add form opens pre-filled (type, amount, label, category) and saving updates that row in place, keeping its original date.
   - **Hold** a transaction to delete it after a confirmation dialog. The list and every total update as soon as you come back.
4. **`SummaryActivity`**
   - Displays expense totals grouped by category along with the overall expense total.
5. **`CategoriesActivity`**
   - Displays the predefined categories (`Food`, `Transport`, `Housing`, `Leisure`, `Other` seeded by default) and lets you add or delete custom categories persisted in SQLite.
6. **`AccountActivity`**
   - Displays the signed-in demo account, local storage stats, and the **Logout** button.

## Demo Credentials

- **Username:** `demo`
- **Password:** `demo1234`

Authentication is local-only (checked on-device, no network calls). The signed-in state persists in `SharedPreferences` until you tap **Logout**.

## Architecture

Single Gradle module (`app`) structured with Clean Architecture principles and manual dependency injection:

- `com.example.aura.domain` (pure Java, no `android.*` imports)
  - `model`: `Transaction`, `TransactionType`, `Category`
  - `repository`: `TransactionRepository`, `CategoryRepository`, `SessionRepository`
  - `usecase`: `AddTransaction`, `UpdateTransaction`, `DeleteTransaction`, `GetTransactionById`, `GetTransactions`, `GetBalance`, `GetCategoryTotals`, `GetCategories`, `AddCategory`, `DeleteCategory`, `Login`, `Logout`, `IsLoggedIn`
- `com.example.aura.data`
  - `local`: `AppDatabase` (`SQLiteOpenHelper`), `TransactionDao`, `CategoryDao`, `SessionStorage` (`SharedPreferences`)
  - `repository`: `TransactionRepositoryImpl`, `CategoryRepositoryImpl`, `SessionRepositoryImpl`
- `com.example.aura.presentation`
  - `MainActivity`, `AddTransactionActivity`, `TransactionListActivity`, `SummaryActivity`, `CategoriesActivity`, `AccountActivity`, `TransactionAdapter`, `CategoryAdapter`, `CurrencyFormatter`
- `com.example.aura.di`
  - `AppContainer` instantiated in `AuraApplication`

Dependencies point inward (`presentation -> domain <- data`), and activities only call use cases.

## Build and Run in Android Studio

1. Clone this repository and open the project root in **Android Studio**.
2. Wait for Gradle sync to complete.
3. Select an Android emulator or physical device (API 24+).
4. Click **Run** (`app` configuration) or run from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```
   To run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

## Install the APK

1. Build the debug APK in Android Studio via **Build > Build Bundle(s) / APK(s) > Build APK(s)** (or `./gradlew assembleDebug`).
2. The APK is generated at:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
3. Install on a connected device/emulator via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   Or copy `app-debug.apk` to your Android device and open it to install.
