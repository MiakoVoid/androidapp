package com.example.greenfinance.presentation.home.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.BillDateGroupUtil;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.remote.response.BillStatistics;
import com.example.greenfinance.data.repository.BillRepository;
import com.example.greenfinance.data.repository.BudgetRepository;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.BudgetRepositoryImpl;
import com.example.greenfinance.presentation.common.BaseViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import lombok.Getter;

public class HomeViewModel extends BaseViewModel {
    private static final String TAG = "HomeViewModel";

    private final BillRepository billRepository;
    private final BudgetRepository budgetRepository;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    // UI Data
    @Getter
    public LiveData<String> todayExpense;
    @Getter
    public LiveData<String> monthExpense;
    @Getter
    public LiveData<String> monthIncome;
    @Getter
    public final LiveData<Boolean> hasBills;
    
    // Bill List Data with State
    private final MutableLiveData<List<Object>> _billItems = new MutableLiveData<>();
    public final LiveData<List<Object>> billItems = _billItems;
    
    private final MutableLiveData<Boolean> _empty = new MutableLiveData<>(false);
    public final LiveData<Boolean> empty = _empty;

    private final MutableLiveData<Boolean> _budgetLoading = new MutableLiveData<>(false);

    private final MutableLiveData<String> _budgetError = new MutableLiveData<>();

    // Budget related
    private final LiveData<BillStatistics> statisticsData;
    private final LiveData<Budget> budgetData;
    
    private final MediatorLiveData<com.example.greenfinance.presentation.home.adapter.HomeAdapter.HeaderData> _headerData = new MediatorLiveData<>();
    public final LiveData<com.example.greenfinance.presentation.home.adapter.HomeAdapter.HeaderData> headerData = _headerData;

    private final MutableLiveData<Long> refreshTrigger = new MutableLiveData<>(0L);
    private final MediatorLiveData<Boolean> _isRefreshing = new MediatorLiveData<>();
    public final LiveData<Boolean> isRefreshing = _isRefreshing;

    private final MutableLiveData<Boolean> _billsLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _todayLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _monthLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _incomeLoading = new MutableLiveData<>(false);

    public HomeViewModel(@NonNull Application application) {
        this(application, BillRepositoryImpl.getInstance(application), BudgetRepositoryImpl.getInstance());
    }

    public HomeViewModel(@NonNull Application application, BillRepository billRepository, BudgetRepository budgetRepository) {
        super(application);
        this.billRepository = billRepository;
        this.budgetRepository = budgetRepository;

        // Fetch Statistics from Backend (New optimization)
        statisticsData = Transformations.switchMap(refreshTrigger, trigger -> {
            _todayLoading.setValue(true);
            _monthLoading.setValue(true);
            _incomeLoading.setValue(true);
            return Transformations.map(billRepository.getBillStatistics(), response -> {
                _todayLoading.setValue(false);
                _monthLoading.setValue(false);
                _incomeLoading.setValue(false);
                if (response != null && response.isSuccess()) {
                    return response.getData();
                }
                return null;
            });
        });

        // Today Expense from Statistics
        todayExpense = Transformations.map(statisticsData, stats -> {
            BigDecimal amount = stats != null && stats.getTodayExpense() != null ? stats.getTodayExpense() : BigDecimal.ZERO;
            return "¥" + amount.setScale(2, RoundingMode.HALF_UP).toString();
        });

        // Month Expense String from Statistics
        monthExpense = Transformations.map(statisticsData, stats -> {
            BigDecimal amount = stats != null && stats.getMonthExpense() != null ? stats.getMonthExpense() : BigDecimal.ZERO;
            return "¥" + amount.setScale(2, RoundingMode.HALF_UP).toString();
        });

        // Month Income from Statistics
        monthIncome = Transformations.map(statisticsData, stats -> {
            BigDecimal amount = stats != null && stats.getMonthIncome() != null ? stats.getMonthIncome() : BigDecimal.ZERO;
            return "¥" + amount.setScale(2, RoundingMode.HALF_UP).toString();
        });

        // Has Bills
        hasBills = Transformations.switchMap(refreshTrigger, trigger -> 
            Transformations.map(billRepository.getBillList(1, 1, null, null, null, null, null), response -> 
                response != null && response.isSuccess() && response.getData() != null && response.getData().getTotal() > 0
            )
        );

        // Budget Data
        budgetData = Transformations.switchMap(refreshTrigger, trigger -> {
            Calendar calendar = Calendar.getInstance();
            _budgetLoading.postValue(true);
            _budgetError.postValue(null);
            return Transformations.map(budgetRepository.getBudget(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1), response -> {
                _budgetLoading.postValue(false);
                if (response != null && response.isSuccess()) {
                    return response.getData();
                }
                String msg = response != null ? response.getMessage() : null;
                if (msg == null || msg.trim().isEmpty()) {
                    msg = "预算加载失败";
                }
                _budgetError.postValue(msg);
                return null;
            });
        });

        // Setup Refreshing Mediator
        setupRefreshingMediator();

        // Setup Consolidated Header Mediator
        setupHeaderMediator();

        // Initial Load
        refresh();
    }

    private void setupHeaderMediator() {
        androidx.lifecycle.Observer<Object> updateHeader = trigger -> {
            Budget budget = budgetData.getValue();
            BillStatistics stats = statisticsData.getValue();

            BigDecimal todayExp = stats != null && stats.getTodayExpense() != null ? stats.getTodayExpense() : BigDecimal.ZERO;
            BigDecimal monthExp = stats != null && stats.getMonthExpense() != null ? stats.getMonthExpense() : BigDecimal.ZERO;
            BigDecimal monthInc = stats != null && stats.getMonthIncome() != null ? stats.getMonthIncome() : BigDecimal.ZERO;

            String todayStr = "¥" + todayExp.setScale(2, RoundingMode.HALF_UP).toString();
            String mExpenseStr = "¥" + monthExp.setScale(2, RoundingMode.HALF_UP).toString();
            String mIncomeStr = "¥" + monthInc.setScale(2, RoundingMode.HALF_UP).toString();

            BigDecimal expense = BigDecimal.ZERO;
            BigDecimal budgetAmount = BigDecimal.ZERO;
            if (stats != null) {
                expense = stats.getBudgetUsed() != null ? stats.getBudgetUsed() : monthExp;
                budgetAmount = stats.getMonthBudget() != null ? stats.getMonthBudget() : BigDecimal.ZERO;
            }
            if (budgetAmount.compareTo(BigDecimal.ZERO) == 0 && budget != null && budget.getAmount() != null) {
                budgetAmount = BigDecimal.valueOf(budget.getAmount());
            }
            if (expense.compareTo(BigDecimal.ZERO) == 0 && budget != null && budget.getUsedAmount() != null) {
                expense = BigDecimal.valueOf(budget.getUsedAmount());
            }

            boolean isBudgetSet = budgetAmount.compareTo(BigDecimal.ZERO) > 0;
            int progress = 0;
            int color = R.color.budget_sufficient;
            String usageText = "请先设置预算";
            String dailyText = "";

            if (isBudgetSet) {
                BigDecimal remaining;
                BigDecimal dailyBudget = stats != null && stats.getDailyBudget() != null ? stats.getDailyBudget() : BigDecimal.ZERO;
                BigDecimal todayRemaining = stats != null && stats.getTodayRemaining() != null ? stats.getTodayRemaining() : BigDecimal.ZERO;

                if (stats != null && stats.getTodayRemaining() != null) {
                    remaining = stats.getTodayRemaining();
                } else if (budget != null && budget.getRemainingAmount() != null) {
                    remaining = BigDecimal.valueOf(budget.getRemainingAmount());
                } else {
                    remaining = budgetAmount.subtract(expense);
                }

                if (budget != null && budget.getUsageRate() != null) {
                    progress = BigDecimal.valueOf(budget.getUsageRate()).setScale(0, RoundingMode.HALF_UP).intValue();
                } else if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
                    progress = expense.multiply(new BigDecimal("100")).divide(budgetAmount, 0, RoundingMode.HALF_UP).intValue();
                }
                
                color = progress < 80 ? R.color.budget_sufficient : 
                        progress < 100 ? R.color.budget_warning : R.color.budget_exceeded;
                
                usageText = "¥" + expense.setScale(2, RoundingMode.HALF_UP).toString() + " / ¥" + budgetAmount.setScale(2, RoundingMode.HALF_UP).toString();
                
                if (stats != null && stats.getTodayRemaining() != null) {
                    BigDecimal remainingVal = stats.getTodayRemaining();
                    if (remainingVal.compareTo(BigDecimal.ZERO) >= 0) {
                        dailyText = "今日剩余可用：¥" + remainingVal.setScale(2, RoundingMode.HALF_UP).toString();
                    } else {
                        dailyText = "今日已超额：¥" + remainingVal.abs().setScale(2, RoundingMode.HALF_UP).toString();
                    }
                } else {
                    dailyText = "今日预算：¥" + dailyBudget.setScale(2, RoundingMode.HALF_UP).toString();
                }
            }

            com.example.greenfinance.presentation.home.adapter.HomeAdapter.HeaderData data = 
                new com.example.greenfinance.presentation.home.adapter.HomeAdapter.HeaderData(
                    todayStr, mExpenseStr, mIncomeStr, progress, color, usageText, dailyText, isBudgetSet
                );
            
            if (!data.equals(_headerData.getValue())) {
                _headerData.setValue(data);
            }
        };

        _headerData.addSource(statisticsData, updateHeader);
        _headerData.addSource(budgetData, updateHeader);
    }

    private void setupRefreshingMediator() {
        androidx.lifecycle.Observer<Boolean> updateRefreshing = trigger -> {
            boolean isAnyLoading = 
                Boolean.TRUE.equals(_billsLoading.getValue()) || 
                Boolean.TRUE.equals(_todayLoading.getValue()) || 
                Boolean.TRUE.equals(_monthLoading.getValue()) || 
                Boolean.TRUE.equals(_incomeLoading.getValue()) || 
                Boolean.TRUE.equals(_budgetLoading.getValue());
            
            if (_isRefreshing.getValue() == null || _isRefreshing.getValue() != isAnyLoading) {
                _isRefreshing.setValue(isAnyLoading);
            }
        };

        _isRefreshing.addSource(_billsLoading, updateRefreshing);
        _isRefreshing.addSource(_todayLoading, updateRefreshing);
        _isRefreshing.addSource(_monthLoading, updateRefreshing);
        _isRefreshing.addSource(_incomeLoading, updateRefreshing);
        _isRefreshing.addSource(_budgetLoading, updateRefreshing);
    }

    public void refresh() {
        refreshTrigger.setValue(android.os.SystemClock.elapsedRealtime());
        loadFullBillList();
    }

    public LiveData<BaseResponse<Void>> deleteBills(List<Long> ids) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        if (ids == null || ids.isEmpty()) {
            BaseResponse<Void> error = new BaseResponse<>();
            error.setSuccess(false);
            error.setMessage("请选择要删除的账单");
            liveData.setValue(error);
            return liveData;
        }
        _loading.setValue(true);
        _error.setValue(null);
        deleteBillsSequential(ids, 0, liveData);
        return liveData;
    }

    private void deleteBillsSequential(List<Long> ids, int index, MutableLiveData<BaseResponse<Void>> liveData) {
        if (index >= ids.size()) {
            _loading.setValue(false);
            BaseResponse<Void> ok = new BaseResponse<>();
            ok.setSuccess(true);
            ok.setMessage("删除成功");
            liveData.setValue(ok);
            refresh();
            return;
        }
        Long id = ids.get(index);
        if (id == null || id <= 0) {
            deleteBillsSequential(ids, index + 1, liveData);
            return;
        }
        observeOnce(billRepository.deleteBill(id), response -> {
            if (response != null && response.isSuccess()) {
                deleteBillsSequential(ids, index + 1, liveData);
                return;
            }
            _loading.setValue(false);
            BaseResponse<Void> error = new BaseResponse<>();
            error.setSuccess(false);
            error.setMessage(response != null && response.getMessage() != null ? response.getMessage() : "删除失败，请重试");
            liveData.setValue(error);
            _error.setValue(error.getMessage());
        });
    }

    private void loadFullBillList() {
        String q = searchQuery.getValue();
        if (q != null) {
            q = q.trim();
        }
        if (q != null && q.isEmpty()) {
            q = null;
        }

        _billsLoading.setValue(true);
        _loading.setValue(true);
        _error.setValue(null);
        _empty.setValue(false);

        LiveData<BaseResponse<BillListResponse>> call;
        if (q == null) {
            // No search query, fetch regular list
            call = billRepository.getBillList(1, 20, null, null, null, null, null);
        } else {
            // Search mode: use /bills/search endpoint with keyword
            BigDecimal amount = null;
            try {
                amount = new BigDecimal(q);
            } catch (Exception ignored) {
            }
            call = billRepository.searchBills(1, 50, q, q, q, amount, amount, amount);
        }

        observeOnce(call, response -> {
            _billsLoading.setValue(false);
            _loading.setValue(false);
            if (response != null && response.isSuccess() && response.getData() != null) {
                List<Bill> records = response.getData().getRecords();
                if (records == null || records.isEmpty()) {
                    _billItems.setValue(new ArrayList<>());
                    _empty.setValue(true);
                } else {
                    // Process UTF-8 and group
                    for (Bill bill : records) {
                        decodeUTF8(bill);
                    }
                    _billItems.setValue(BillDateGroupUtil.groupBillsByDate(records));
                    _empty.setValue(false);
                }
            } else {
                _billItems.setValue(new ArrayList<>());
                _empty.setValue(true);
                _error.setValue("账单数据加载失败，请检查网络");
            }
        });
    }

    private void decodeUTF8(Bill bill) {
        if (bill == null) return;
        bill.setMerchant(safeURLDecode(bill.getMerchant()));
        bill.setRemark(safeURLDecode(bill.getRemark()));
        bill.setCategoryName(safeURLDecode(bill.getCategoryName()));
    }

    private String safeURLDecode(String input) {
        if (input == null || input.isEmpty()) return input;
        // 如果字符串中没有 %，URLDecoder 主要是处理 + 转空格，
        // 但如果不是真正的 URL 编码数据，这可能会导致意外修改原始数据。
        // 这里我们主要处理 % 导致的解码错误。
        try {
            return java.net.URLDecoder.decode(input, "UTF-8");
        } catch (IllegalArgumentException e) {
            // 如果解码失败（如包含无效的 % 序列），则返回原字符串
            return input;
        } catch (Exception e) {
            Log.w(TAG, "URL decoding failed for string: " + input);
            return input;
        }
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
        loadFullBillList();
    }

    public LiveData<Boolean> isRefreshing() { return isRefreshing; }

    public static class Factory implements androidx.lifecycle.ViewModelProvider.Factory {
        private final Application application;

        public Factory(Application application) {
            this.application = application;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(HomeViewModel.class)) {
                return (T) new HomeViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
