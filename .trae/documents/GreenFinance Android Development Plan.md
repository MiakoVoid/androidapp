I have analyzed the current codebase and project requirements. Here is the plan to complete the Android frontend development for GreenFinance.

# Development Plan: GreenFinance Android App

## 1. Project Setup & Dependency Management
-   **Add Missing Dependencies**:
    -   Google ML Kit for Text Recognition (OCR).
    -   MPAndroidChart (or similar) for Data Visualization/Reports.
    -   Update `libs.versions.toml` and `build.gradle.kts`.

## 2. Core Data Layer Implementation
-   **Budget Module**:
    -   Create `Budget` data model.
    -   Create `BudgetService` (Retrofit interface).
    -   Implement `BudgetRepository` and `BudgetRepositoryImpl`.
-   **Report Module**:
    -   Create `Report` data models (e.g., `ExpenseAnalysis`).
    -   Create `ReportService` (Retrofit interface).
    -   Implement `ReportRepository` and `ReportRepositoryImpl`.

## 3. Feature Implementation: Bill Management (The "3 Ways to Add Bill")
-   **Manual Add**:
    -   Refine `AddBillActivity` to support full field entry (Category, Sub-category, Amount, Time, Merchant, Remark).
-   **Text/Voice Add (NLP)**:
    -   Implement a text input dialog/screen.
    -   Integrate with Backend API for text parsing.
    -   Show "Confirmation/Preview" screen with parsed results before saving.
-   **Screenshot/Image Add (OCR)**:
    -   Implement Image Picker (Gallery & Camera).
    -   Integrate **Google ML Kit** to extract text from images.
    -   Implement logic to parse extracted text (simple regex/heuristic on client side OR send text/image to backend for AI processing - *I will assume backend processing if API exists, otherwise client-side heuristics + backend refinement*).
    -   Show "Confirmation/Preview" screen.

## 4. Feature Implementation: Core UI Modules
-   **Home Dashboard**:
    -   Connect `HomeFragment` to `BudgetRepository` and `BillRepository` to show real data (Today's spend, Monthly budget progress).
-   **Budget Management**:
    -   Implement UI to Set/Edit Monthly Budget.
    -   Visual progress bar for budget usage.
-   **Reports & Analysis**:
    -   Implement `ReportFragment` using MPAndroidChart.
    -   Show "Expense by Category" (Pie Chart) and "Trend Analysis" (Line/Bar Chart).
-   **Calendar View**:
    -   Implement `CalendarFragment` to show bills by date.

## 5. Refinement & Verification
-   **Material Design 3**: Ensure all UI components follow the specified color palette and design guidelines.
-   **Error Handling**: Add global error handling for network requests (Interceptors).
-   **Documentation**: Update `docs/` with new API usage and feature descriptions.
