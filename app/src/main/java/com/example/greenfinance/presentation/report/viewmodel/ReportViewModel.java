package com.example.greenfinance.presentation.report.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.CategoryExpense;
import com.example.greenfinance.data.model.DailyExpense;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.repository.repositoryImpl.ReportRepositoryImpl;
import com.example.greenfinance.presentation.common.BaseViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ReportViewModel extends BaseViewModel {

    public enum Dimension {
        DAILY, MONTHLY
    }

    private static final String TAG = "ReportViewModel";
    private final ReportRepositoryImpl reportRepository;
    
    private final MutableLiveData<List<CategoryExpense>> categoryExpenses = new MutableLiveData<>();
    private final MutableLiveData<List<DailyExpense>> trendData = new MutableLiveData<>();
    private final MutableLiveData<FinancialAdvice> financialAdvice = new MutableLiveData<>();
    private final MutableLiveData<List<ExpectedExpense>> expectedExpenses = new MutableLiveData<>();
    
    private final MutableLiveData<Dimension> currentDimension = new MutableLiveData<>(Dimension.DAILY);
    private final MutableLiveData<String> selectedDate = new MutableLiveData<>();
    private final MutableLiveData<Integer> selectedYear = new MutableLiveData<>();
    private final MutableLiveData<Integer> selectedMonth = new MutableLiveData<>();
    
    private final MutableLiveData<Double> totalIncome = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> totalExpense = new MutableLiveData<>(0.0);
    private final MutableLiveData<Boolean> _adviceLoading = new MutableLiveData<>(false);

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    public ReportViewModel(@NonNull Application application) {
        super(application);
        reportRepository = ReportRepositoryImpl.getInstance(application);
        Calendar cal = Calendar.getInstance();
        selectedDate.setValue(sdf.format(cal.getTime()));
        selectedYear.setValue(cal.get(Calendar.YEAR));
        selectedMonth.setValue(cal.get(Calendar.MONTH) + 1);
        loadData();
    }

    public LiveData<List<CategoryExpense>> getCategoryExpenses() { return categoryExpenses; }
    public LiveData<List<DailyExpense>> getTrendData() { return trendData; }
    public LiveData<FinancialAdvice> getFinancialAdvice() { return financialAdvice; }
    public LiveData<List<ExpectedExpense>> getExpectedExpenses() { return expectedExpenses; }
    public LiveData<Dimension> getCurrentDimension() { return currentDimension; }
    public LiveData<String> getSelectedDate() { return selectedDate; }
    public LiveData<Integer> getSelectedYear() { return selectedYear; }
    public LiveData<Integer> getSelectedMonth() { return selectedMonth; }
    public LiveData<Double> getTotalIncome() { return totalIncome; }
    public LiveData<Double> getTotalExpense() { return totalExpense; }
    public LiveData<Boolean> getAdviceLoading() { return _adviceLoading; }

    public void setDimension(Dimension dimension) {
        if (currentDimension.getValue() != dimension) {
            currentDimension.setValue(dimension);
            loadData();
        }
    }

    public void setDate(String date) {
        selectedDate.setValue(date);
        if (currentDimension.getValue() == Dimension.DAILY) {
            loadData();
        }
    }

    public void setYearMonth(int year, int month) {
        selectedYear.setValue(year);
        selectedMonth.setValue(month);
        if (currentDimension.getValue() == Dimension.MONTHLY) {
            loadData();
        }
    }

    @Override
    public void refresh() {
        loadData();
    }

    private void loadData() {
        Dimension dimension = currentDimension.getValue();
        String startDate;
        String endDate;

        if (dimension == Dimension.DAILY) {
            // 7日统计：以 selectedDate 为终点的最近7天
            endDate = selectedDate.getValue();
            Calendar cal = Calendar.getInstance();
            try {
                Date date = sdf.parse(endDate);
                if (date != null) {
                    cal.setTime(date);
                    cal.add(Calendar.DAY_OF_YEAR, -6); // 往前推 6 天，共 7 天
                    startDate = sdf.format(cal.getTime());
                } else {
                    startDate = endDate;
                }
            } catch (Exception e) {
                startDate = endDate;
            }
        } else {
            int year = selectedYear.getValue() != null ? selectedYear.getValue() : Calendar.getInstance().get(Calendar.YEAR);
            int month = selectedMonth.getValue() != null ? selectedMonth.getValue() : Calendar.getInstance().get(Calendar.MONTH) + 1;
            Calendar cal = Calendar.getInstance();
            cal.set(year, month - 1, 1);
            startDate = sdf.format(cal.getTime());
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            endDate = sdf.format(cal.getTime());
        }

        _loading.setValue(true);
        _error.setValue(null);
        AtomicInteger pending = new AtomicInteger(3);

        observeOnce(reportRepository.getCategoryExpenses(startDate, endDate), response -> {
            if (response != null && response.isSuccess()) {
                List<CategoryExpense> data = response.getData();
                categoryExpenses.setValue(data != null ? data : Collections.emptyList());
                
                double expenseSum = 0;
                if (data != null) {
                    for (CategoryExpense ce : data) {
                        expenseSum += ce.getAmount();
                    }
                }
                totalExpense.setValue(expenseSum);
            } else {
                categoryExpenses.setValue(Collections.emptyList());
                totalExpense.setValue(0.0);
                _error.setValue("分类数据加载失败");
            }
            if (pending.decrementAndGet() == 0) _loading.setValue(false);
        });

        String finalStartDate = startDate;
        observeOnce(reportRepository.getDailyExpenses(startDate, endDate), response -> {
            if (response != null && response.isSuccess()) {
                List<DailyExpense> data = response.getData();
                processTrendData(data, finalStartDate, endDate);
                
                double incomeSum = 0;
                if (data != null) {
                    for (DailyExpense de : data) {
                        incomeSum += de.getIncome();
                    }
                }
                totalIncome.setValue(incomeSum);
            } else {
                trendData.setValue(Collections.emptyList());
                totalIncome.setValue(0.0);
                _error.setValue("趋势数据加载失败");
            }
            if (pending.decrementAndGet() == 0) _loading.setValue(false);
        });

        // 加载当前年月的本地缓存建议
        int year = selectedYear.getValue() != null ? selectedYear.getValue() : Calendar.getInstance().get(Calendar.YEAR);
        int month = selectedMonth.getValue() != null ? selectedMonth.getValue() : Calendar.getInstance().get(Calendar.MONTH) + 1;
        observeOnce(reportRepository.getFinancialAdviceFromLocal(year, month), localAdvice -> {
            if (localAdvice != null) {
                financialAdvice.setValue(localAdvice);
            } else {
                financialAdvice.setValue(null);
            }
        });

        observeOnce(reportRepository.getExpectedExpenses(), response -> {
            if (response != null && response.isSuccess()) {
                expectedExpenses.setValue(response.getData());
            } else {
                expectedExpenses.setValue(Collections.emptyList());
            }
            if (pending.decrementAndGet() == 0) _loading.setValue(false);
        });
    }

    public void fetchFinancialAdvice() {
        Dimension dimension = currentDimension.getValue();
        String startDate;
        String endDate;

        if (dimension == Dimension.DAILY) {
            endDate = selectedDate.getValue();
            Calendar cal = Calendar.getInstance();
            try {
                Date date = sdf.parse(endDate);
                if (date != null) {
                    cal.setTime(date);
                    cal.add(Calendar.DAY_OF_YEAR, -6);
                    startDate = sdf.format(cal.getTime());
                } else {
                    startDate = endDate;
                }
            } catch (Exception e) {
                startDate = endDate;
            }
        } else {
            int year = selectedYear.getValue() != null ? selectedYear.getValue() : Calendar.getInstance().get(Calendar.YEAR);
            int month = selectedMonth.getValue() != null ? selectedMonth.getValue() : Calendar.getInstance().get(Calendar.MONTH) + 1;
            Calendar cal = Calendar.getInstance();
            cal.set(year, month - 1, 1);
            startDate = sdf.format(cal.getTime());
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            endDate = sdf.format(cal.getTime());
        }

        String finalStartDate = startDate;
        String finalEndDate = endDate;

        _adviceLoading.setValue(true);
        observeOnce(reportRepository.getFinancialAdvice(), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                FinancialAdvice advice = response.getData();
                advice.setYear(selectedYear.getValue());
                advice.setMonth(selectedMonth.getValue());
                financialAdvice.setValue(advice);
                
                if (advice.getCategoryExpenseList() != null) {
                    categoryExpenses.setValue(advice.getCategoryExpenseList());
                }
                
                if (advice.getDailyTrendList() != null) {
                    processTrendData(advice.getDailyTrendList(), finalStartDate, finalEndDate);
                }
                
                if (advice.getExpectedExpenseList() != null) {
                    expectedExpenses.setValue(advice.getExpectedExpenseList());
                }
                
                if (advice.getTotalExpense() != null) {
                    try {
                        totalExpense.setValue(Double.parseDouble(advice.getTotalExpense()));
                    } catch (Exception ignored) {}
                }

                reportRepository.saveFinancialAdviceToLocal(advice);
            }
            _adviceLoading.setValue(false);
        });
    }

    private void processTrendData(List<DailyExpense> rawData, String startDateStr, String endDateStr) {
        try {
            Date startDate = sdf.parse(startDateStr);
            Date endDate = sdf.parse(endDateStr);
            
            Map<String, DailyExpense> dataMap = new HashMap<>();
            if (rawData != null) {
                for (DailyExpense de : rawData) dataMap.put(de.getDate(), de);
            }

            List<DailyExpense> filledData = new ArrayList<>();
            Calendar cal = Calendar.getInstance();
            cal.setTime(startDate);

            while (!cal.getTime().after(endDate)) {
                String dateStr = sdf.format(cal.getTime());
                DailyExpense de = dataMap.get(dateStr);
                if (de == null) {
                    de = new DailyExpense();
                    de.setDate(dateStr);
                    de.setExpense(0.0);
                    de.setIncome(0.0);
                }
                filledData.add(de);
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
            trendData.setValue(filledData);
        } catch (Exception e) {
            Log.e(TAG, "Error processing trend data", e);
            trendData.setValue(Collections.emptyList());
        }
    }
}