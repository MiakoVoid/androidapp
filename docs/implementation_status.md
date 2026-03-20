# GreenFinance Android Implementation Status

## Completed Features

### 1. Core Architecture
- **Dependencies**: Added ML Kit (Chinese OCR) and MPAndroidChart.
- **Networking**: Configured Retrofit with `ApiClient` pointing to `http://10.0.2.2:8080/api/`.
- **Data Layer**: Implemented Repositories for Auth, Bill, Budget, and Report.

### 2. Bill Management (The "3 Ways")
- **Manual Add**: Fully implemented in `ManualBillingActivity`.
- **Text/NLP Add**: Implemented `TextBillingDialogFragment`.
  - Uses `POST /api/bills/parse/text` endpoint.
  - Pre-fills `ManualBillingActivity` with parsed data.
- **Screenshot/OCR Add**: Implemented `ScreenshotBillingActivity`.
  - Supports Camera and Gallery.
  - Uses Google ML Kit (Chinese) for text recognition.
  - Uses `POST /api/bills/parse/text` endpoint for parsing OCR result.
  - Pre-fills `ManualBillingActivity`.

### 3. Budget Management
- **Data Model**: Defined `Budget` model.
- **UI**: Implemented `BudgetManagementActivity` to set monthly budget.
- **Home Integration**: Home dashboard displays real-time budget progress and remaining amount.

### 4. Reports & Analysis
- **UI**: Implemented `ReportFragment` using MPAndroidChart.
- **Charts**:
  - PieChart: Expense by Category.
  - BarChart: Daily Expense Trend.
- **Data**: Fetches data from `ReportRepository`.

### 5. Calendar View
- **UI**: Implemented `CalendarFragment` with `CalendarView`.
- **Logic**: Select date to view daily bills list and summary (Income/Expense).

## Assumed APIs
The following API endpoints were assumed and implemented in the Android client:

### Budget
- `GET /api/budget?year={year}&month={month}`
- `POST /api/budget` (Body: Budget object)

### Report
- `GET /api/report/category?startTime={start}&endTime={end}` -> Returns list of `CategoryExpense`
- `GET /api/report/trend?startTime={start}&endTime={end}` -> Returns list of `DailyExpense`

### Bill Parsing
- `POST /api/bills/parse/text?text={text}` -> Returns `Bill` object (AI parsed)

## Next Steps for Backend Team
- Ensure the above endpoints are implemented to support the Android client features.
- Integrate Qwen model for the `/parse/text` endpoint.
