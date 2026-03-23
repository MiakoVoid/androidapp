package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.greenfinance.data.local.AppDatabase;
import com.example.greenfinance.data.local.dao.FinancialAdviceDao;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.CategoryExpense;
import com.example.greenfinance.data.model.DailyExpense;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.api.AiService;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.BillService;
import com.example.greenfinance.data.remote.api.ReportService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.repository.ReportRepository;
import android.content.Context;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportRepositoryImpl implements ReportRepository {
    private static final String TAG = "ReportRepositoryImpl";
    private static ReportRepositoryImpl instance;
    private final BillService billService;
    private final ReportService reportService;
    private final AiService aiService;
    private final FinancialAdviceDao adviceDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private final SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    private ReportRepositoryImpl(Context context) {
        try {
            billService = ApiClient.getBillService();
            reportService = ApiClient.getReportService();
            aiService = ApiClient.getAiService();
            adviceDao = AppDatabase.getInstance(context).financialAdviceDao();
            Log.d(TAG, "ReportRepositoryImpl initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize ReportRepositoryImpl", e);
            throw new RuntimeException("Failed to initialize ReportRepositoryImpl", e);
        }
    }

    public static ReportRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new ReportRepositoryImpl(context);
        }
        return instance;
    }

    @Override
    public LiveData<BaseResponse<List<CategoryExpense>>> getCategoryExpenses(String startTime, String endTime) {
        MutableLiveData<BaseResponse<List<CategoryExpense>>> liveData = new MutableLiveData<>();
        if (reportService == null) {
            liveData.setValue(error("报表服务未初始化"));
            return liveData;
        }
        reportService.getCategoryExpenses(startTime, endTime).enqueue(new Callback<BaseResponse<List<CategoryExpense>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<CategoryExpense>>> call, Response<BaseResponse<List<CategoryExpense>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                    return;
                }
                fallbackCategoryFromBills(startTime, endTime, liveData);
            }

            @Override
            public void onFailure(Call<BaseResponse<List<CategoryExpense>>> call, Throwable t) {
                fallbackCategoryFromBills(startTime, endTime, liveData);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<List<DailyExpense>>> getDailyExpenses(String startTime, String endTime) {
        MutableLiveData<BaseResponse<List<DailyExpense>>> liveData = new MutableLiveData<>();
        if (reportService == null) {
            liveData.setValue(errorDaily("报表服务未初始化"));
            return liveData;
        }
        reportService.getDailyExpenses(startTime, endTime).enqueue(new Callback<BaseResponse<List<DailyExpense>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<DailyExpense>>> call, Response<BaseResponse<List<DailyExpense>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                    return;
                }
                fallbackDailyFromBills(startTime, endTime, liveData);
            }

            @Override
            public void onFailure(Call<BaseResponse<List<DailyExpense>>> call, Throwable t) {
                fallbackDailyFromBills(startTime, endTime, liveData);
            }
        });
        return liveData;
    }


    @Override
    public LiveData<BaseResponse<FinancialAdvice>> getFinancialAdvice() {
        MutableLiveData<BaseResponse<FinancialAdvice>> liveData = new MutableLiveData<>();
        if (reportService == null && aiService == null) {
            liveData.setValue(errorAdvice("建议服务未初始化"));
            return liveData;
        }
        if (reportService != null) {
            reportService.getFinancialAdvice().enqueue(new Callback<BaseResponse<FinancialAdvice>>() {
                @Override
                public void onResponse(Call<BaseResponse<FinancialAdvice>> call, Response<BaseResponse<FinancialAdvice>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        FinancialAdvice advice = response.body().getData();
                        if (advice != null) {
                            android.util.Log.d("ReportRepository", "getFinancialAdvice: aiAdvice=" + advice.getAiAdvice());
                            android.util.Log.d("ReportRepository", "getFinancialAdvice: localAdvice=" + advice.getLocalAdvice());
                        }
                        liveData.setValue(response.body());
                    } else {
                        fetchAdviceFromAi(liveData);
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse<FinancialAdvice>> call, Throwable t) {
                    fetchAdviceFromAi(liveData);
                }
            });
            return liveData;
        }
        fetchAdviceFromAi(liveData);
        return liveData;
    }

    private void fetchAdviceFromAi(MutableLiveData<BaseResponse<FinancialAdvice>> liveData) {
        if (aiService == null) {
            liveData.setValue(errorAdvice("获取建议失败"));
            return;
        }
        aiService.getFinancialAdvice().enqueue(new Callback<BaseResponse<FinancialAdvice>>() {
            @Override
            public void onResponse(Call<BaseResponse<FinancialAdvice>> call, Response<BaseResponse<FinancialAdvice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    FinancialAdvice advice = response.body().getData();
                    if (advice != null) {
                        android.util.Log.d("ReportRepository", "fetchAdviceFromAi: aiAdvice=" + advice.getAiAdvice());
                        android.util.Log.d("ReportRepository", "fetchAdviceFromAi: localAdvice=" + advice.getLocalAdvice());
                    }
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(errorAdvice("获取建议失败"));
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<FinancialAdvice>> call, Throwable t) {
                liveData.setValue(errorAdvice("网络请求失败"));
            }
        });
    }

    @Override
    public LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenses() {
        MutableLiveData<BaseResponse<List<ExpectedExpense>>> liveData = new MutableLiveData<>();
        if (reportService == null) {
            liveData.setValue(errorExpected("报表服务未初始化"));
            return liveData;
        }
        reportService.getExpectedExpenses().enqueue(new Callback<BaseResponse<List<ExpectedExpense>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<ExpectedExpense>>> call, Response<BaseResponse<List<ExpectedExpense>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(errorExpected("获取预计支出失败"));
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<List<ExpectedExpense>>> call, Throwable t) {
                liveData.setValue(errorExpected("网络请求失败"));
            }
        });
        return liveData;
    }

    @Override
    public LiveData<FinancialAdvice> getFinancialAdviceFromLocal(int year, int month) {
        return adviceDao.getAdviceByMonth(year, month);
    }

    @Override
    public void saveFinancialAdviceToLocal(FinancialAdvice advice) {
        executor.execute(() -> adviceDao.insertAdvice(advice));
    }

    private BaseResponse<FinancialAdvice> errorAdvice(String msg) {
        BaseResponse<FinancialAdvice> resp = new BaseResponse<>();
        resp.setSuccess(false);
        resp.setMessage(msg);
        return resp;
    }

    private BaseResponse<List<ExpectedExpense>> errorExpected(String msg) {
        BaseResponse<List<ExpectedExpense>> resp = new BaseResponse<>();
        resp.setSuccess(false);
        resp.setMessage(msg);
        return resp;
    }


    private void fallbackCategoryFromBills(String startDate, String endDate, MutableLiveData<BaseResponse<List<CategoryExpense>>> liveData) {
        String[] range = toFullDayRange(startDate, endDate);
        fetchAllBills(range[0], range[1], billsResponse -> {
            if (billsResponse == null || !billsResponse.isSuccess() || billsResponse.getData() == null) {
                liveData.setValue(error("报表加载失败，请检查网络"));
                return;
            }
            List<Bill> bills = billsResponse.getData();
            if (bills.isEmpty()) {
                liveData.setValue(ok(Collections.emptyList()));
                return;
            }

            Map<String, BigDecimal> sumByCategory = new HashMap<>();
            BigDecimal total = BigDecimal.ZERO;
            for (Bill b : bills) {
                if (b == null) {
                    continue;
                }
                BigDecimal amt = b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO;
                if (amt.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                String name = b.getCategoryName() != null ? b.getCategoryName() : "未分类";
                BigDecimal old = sumByCategory.get(name);
                sumByCategory.put(name, (old != null ? old : BigDecimal.ZERO).add(amt));
                total = total.add(amt);
            }

            if (total.compareTo(BigDecimal.ZERO) <= 0) {
                liveData.setValue(ok(Collections.emptyList()));
                return;
            }

            List<CategoryExpense> out = new ArrayList<>();
            for (Map.Entry<String, BigDecimal> entry : sumByCategory.entrySet()) {
                BigDecimal amt = entry.getValue() != null ? entry.getValue() : BigDecimal.ZERO;
                if (amt.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                CategoryExpense ce = new CategoryExpense();
                ce.setCategoryName(entry.getKey());
                ce.setAmount(amt.doubleValue());
                BigDecimal pct = amt.multiply(new BigDecimal("100")).divide(total, 2, RoundingMode.HALF_UP);
                ce.setPercentage(String.format(java.util.Locale.CHINA, "%.2f%%", pct.doubleValue()));
                out.add(ce);
            }
            out.sort((a, b) -> {
                Double aa = a != null ? a.getAmount() : null;
                Double bb = b != null ? b.getAmount() : null;
                if (aa == null && bb == null) return 0;
                if (aa == null) return 1;
                if (bb == null) return -1;
                return Double.compare(bb, aa);
            });
            liveData.setValue(ok(out));
        });
    }

    private void fallbackDailyFromBills(String startDate, String endDate, MutableLiveData<BaseResponse<List<DailyExpense>>> liveData) {
        String[] range = toFullDayRange(startDate, endDate);
        fetchAllBills(range[0], range[1], billsResponse -> {
            if (billsResponse == null || !billsResponse.isSuccess() || billsResponse.getData() == null) {
                liveData.setValue(errorDaily("报表加载失败，请检查网络"));
                return;
            }
            List<Bill> bills = billsResponse.getData();
            if (bills.isEmpty()) {
                liveData.setValue(okDaily(Collections.emptyList()));
                return;
            }

            Map<String, Double> expenseByDay = new HashMap<>();
            Map<String, Double> incomeByDay = new HashMap<>();
            for (Bill b : bills) {
                if (b == null || b.getBillTime() == null) {
                    continue;
                }
                double amt = b.getAmount() != null ? b.getAmount().doubleValue() : 0.0;
                String day = dayFormat.format(b.getBillTime());
                if (b.getType() == 2) { // 收入
                    Double old = incomeByDay.get(day);
                    incomeByDay.put(day, (old != null ? old : 0.0) + amt);
                } else { // 支出
                    Double old = expenseByDay.get(day);
                    expenseByDay.put(day, (old != null ? old : 0.0) + amt);
                }
            }

            List<String> days = new ArrayList<>();
            days.addAll(expenseByDay.keySet());
            for (String day : incomeByDay.keySet()) {
                if (!days.contains(day)) days.add(day);
            }
            Collections.sort(days);

            List<DailyExpense> out = new ArrayList<>();
            for (String day : days) {
                DailyExpense de = new DailyExpense();
                de.setDate(day);
                de.setExpense(expenseByDay.getOrDefault(day, 0.0));
                de.setIncome(incomeByDay.getOrDefault(day, 0.0));
                out.add(de);
            }
            liveData.setValue(okDaily(out));
        });
    }

    private String[] toFullDayRange(String startDate, String endDate) {
        String s = startDate != null ? startDate.trim() : "";
        String e = endDate != null ? endDate.trim() : "";
        if (s.length() >= 10) {
            s = s.substring(0, 10);
        }
        if (e.length() >= 10) {
            e = e.substring(0, 10);
        }
        return new String[]{s + " 00:00:00", e + " 23:59:59"};
    }

    private void fetchAllBills(String startTime, String endTime, BillsCallback callback) {
        fetchBillsPage(1, 200, startTime, endTime, new ArrayList<>(), callback);
    }

    private void fetchBillsPage(int page, int size, String startTime, String endTime, List<Bill> acc, BillsCallback callback) {
        billService.getBillList(page, size, startTime, endTime, null, null, 1).enqueue(new Callback<BaseResponse<BillListResponse>>() {
            @Override
            public void onResponse(Call<BaseResponse<BillListResponse>> call, Response<BaseResponse<BillListResponse>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.e(TAG, "getBillList failed: " + response.message());
                    callback.onResult(errorBills("报表加载失败: " + response.message()));
                    return;
                }
                BaseResponse<BillListResponse> body = response.body();
                if (!body.isSuccess() || body.getData() == null) {
                    callback.onResult(errorBills(body.getMessage() != null ? body.getMessage() : "报表加载失败"));
                    return;
                }
                BillListResponse data = body.getData();
                List<Bill> records = data.getRecords();
                if (records != null && !records.isEmpty()) {
                    acc.addAll(records);
                }
                int pages = data.getPages();
                if (pages <= 0) {
                    pages = 1;
                }
                if (page < pages) {
                    fetchBillsPage(page + 1, size, startTime, endTime, acc, callback);
                    return;
                }
                BaseResponse<List<Bill>> ok = new BaseResponse<>();
                ok.setSuccess(true);
                ok.setCode(body.getCode());
                ok.setMessage(body.getMessage());
                ok.setData(acc);
                callback.onResult(ok);
            }

            @Override
            public void onFailure(Call<BaseResponse<BillListResponse>> call, Throwable t) {
                Log.e(TAG, "getBillList error: " + t.getMessage(), t);
                callback.onResult(errorBills("报表加载失败，请检查网络"));
            }
        });
    }

    private BaseResponse<List<CategoryExpense>> ok(List<CategoryExpense> data) {
        BaseResponse<List<CategoryExpense>> resp = new BaseResponse<>();
        resp.setSuccess(true);
        resp.setCode(0);
        resp.setMessage("");
        resp.setData(data);
        return resp;
    }

    private BaseResponse<List<CategoryExpense>> error(String msg) {
        BaseResponse<List<CategoryExpense>> resp = new BaseResponse<>();
        resp.setSuccess(false);
        resp.setCode(-1);
        resp.setMessage(msg);
        resp.setData(Collections.emptyList());
        return resp;
    }

    private BaseResponse<List<DailyExpense>> okDaily(List<DailyExpense> data) {
        BaseResponse<List<DailyExpense>> resp = new BaseResponse<>();
        resp.setSuccess(true);
        resp.setCode(0);
        resp.setMessage("");
        resp.setData(data);
        return resp;
    }

    private BaseResponse<List<DailyExpense>> errorDaily(String msg) {
        BaseResponse<List<DailyExpense>> resp = new BaseResponse<>();
        resp.setSuccess(false);
        resp.setCode(-1);
        resp.setMessage(msg);
        resp.setData(Collections.emptyList());
        return resp;
    }

    private BaseResponse<List<Bill>> errorBills(String msg) {
        BaseResponse<List<Bill>> resp = new BaseResponse<>();
        resp.setSuccess(false);
        resp.setCode(-1);
        resp.setMessage(msg);
        resp.setData(Collections.emptyList());
        return resp;
    }

    private interface BillsCallback {
        void onResult(BaseResponse<List<Bill>> billsResponse);
    }
}
