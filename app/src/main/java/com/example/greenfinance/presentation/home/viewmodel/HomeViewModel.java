package com.example.greenfinance.presentation.home.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.BillDateGroupUtil;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.BudgetRepositoryImpl;
import com.example.greenfinance.data.repository.AiRepository;
import com.example.greenfinance.data.repository.BillRepository;
import com.example.greenfinance.data.repository.BudgetRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import com.example.greenfinance.presentation.common.BaseViewModel;
import android.app.Application;
import androidx.annotation.NonNull;

public class HomeViewModel extends BaseViewModel {
    private static final String TAG = "HomeViewModel";

    private final BillRepository billRepository;
    private final BudgetRepository budgetRepository;
    private final AiRepository aiRepository;
    
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    // UI Data
    public final LiveData<String> todayExpense;
    public final LiveData<String> monthExpense;
    public final LiveData<String> monthIncome;
    public final LiveData<Boolean> hasBills;
    
    // Bill List Data with State
    private final MutableLiveData<List<Object>> _billItems = new MutableLiveData<>();
    public final LiveData<List<Object>> billItems = _billItems;
    
    private final MutableLiveData<Boolean> _empty = new MutableLiveData<>(false);
    public final LiveData<Boolean> empty = _empty;

    private final MutableLiveData<Boolean> _budgetLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> budgetLoading = _budgetLoading;

    private final MutableLiveData<String> _budgetError = new MutableLiveData<>();
    public final LiveData<String> budgetError = _budgetError;

    // Budget related
    private final LiveData<BigDecimal> monthExpenseAmount;
    private final LiveData<Budget> budgetData;
    
    private final MediatorLiveData<String> remainingBudget = new MediatorLiveData<>();
    private final MediatorLiveData<Integer> budgetProgress = new MediatorLiveData<>();
    private final MediatorLiveData<Integer> budgetProgressColor = new MediatorLiveData<>();
    private final MediatorLiveData<String> budgetUsageText = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> hasBudget = new MediatorLiveData<>();

    private final MutableLiveData<Boolean> refreshTrigger = new MutableLiveData<>();
    private final MediatorLiveData<Boolean> _isRefreshing = new MediatorLiveData<>();
    public final LiveData<Boolean> isRefreshing = _isRefreshing;

    private final MutableLiveData<Boolean> _billsLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _todayLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _monthLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> _incomeLoading = new MutableLiveData<>(false);

    public HomeViewModel(@NonNull Application application) {
        this(application, BillRepositoryImpl.getInstance(application), BudgetRepositoryImpl.getInstance(), AiRepositoryImpl.getInstance());
    }
    
    public HomeViewModel(@NonNull Application application, BillRepository billRepository, BudgetRepository budgetRepository) {
        this(application, billRepository, budgetRepository, AiRepositoryImpl.getInstance());
    }

    public HomeViewModel(@NonNull Application application, BillRepository billRepository, BudgetRepository budgetRepository, AiRepository aiRepository) {
        super(application);
        this.billRepository = billRepository;
        this.budgetRepository = budgetRepository;
        this.aiRepository = aiRepository;

        // Today Expense
        todayExpense = Transformations.switchMap(refreshTrigger, trigger -> {
            String[] times = getTodayRange();
            _todayLoading.setValue(true);
            return Transformations.map(billRepository.getBillList(1, 100, times[0], times[1], null, null, 2), response -> {
                _todayLoading.setValue(false);
                BigDecimal total = BigDecimal.ZERO;
                if (response != null && response.isSuccess() && response.getData() != null && response.getData().getRecords() != null) {
                    for (Bill bill : response.getData().getRecords()) {
                        total = total.add(bill.getAmount());
                    }
                }
                return "¥" + total.setScale(2, RoundingMode.HALF_UP).toString();
            });
        });

        // Month Expense Source (Raw Amount)
        monthExpenseAmount = Transformations.switchMap(refreshTrigger, trigger -> {
            String[] times = getMonthRange();
            _monthLoading.setValue(true);
            return Transformations.map(billRepository.getBillList(1, 100, times[0], times[1], null, null, 2), response -> {
                _monthLoading.setValue(false);
                BigDecimal total = BigDecimal.ZERO;
                if (response != null && response.isSuccess() && response.getData() != null && response.getData().getRecords() != null) {
                    for (Bill bill : response.getData().getRecords()) {
                        total = total.add(bill.getAmount());
                    }
                }
                return total;
            });
        });

        // Month Expense String
        monthExpense = Transformations.map(monthExpenseAmount, amount -> "¥" + amount.setScale(2, RoundingMode.HALF_UP).toString());

        // Month Income
        monthIncome = Transformations.switchMap(refreshTrigger, trigger -> {
            String[] times = getMonthRange();
            _incomeLoading.setValue(true);
            return Transformations.map(billRepository.getBillList(1, 100, times[0], times[1], null, null, 1), response -> {
                _incomeLoading.setValue(false);
                BigDecimal total = BigDecimal.ZERO;
                if (response != null && response.isSuccess() && response.getData() != null && response.getData().getRecords() != null) {
                    for (Bill bill : response.getData().getRecords()) {
                        total = total.add(bill.getAmount());
                    }
                }
                return "¥" + total.setScale(2, RoundingMode.HALF_UP).toString();
            });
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

        // Setup Budget Mediators
        setupBudgetMediators();

        // Setup Refreshing Mediator
        setupRefreshingMediator();

        // Initial Load
        refresh();
    }

    private void setupRefreshingMediator() {
        androidx.lifecycle.Observer<Boolean> updateRefreshing = trigger -> {
            boolean isAnyLoading = 
                Boolean.TRUE.equals(_billsLoading.getValue()) ||
                Boolean.TRUE.equals(_todayLoading.getValue()) ||
                Boolean.TRUE.equals(_monthLoading.getValue()) ||
                Boolean.TRUE.equals(_incomeLoading.getValue()) ||
                Boolean.TRUE.equals(_budgetLoading.getValue());
            _isRefreshing.setValue(isAnyLoading);
        };

        _isRefreshing.addSource(_billsLoading, updateRefreshing);
        _isRefreshing.addSource(_todayLoading, updateRefreshing);
        _isRefreshing.addSource(_monthLoading, updateRefreshing);
        _isRefreshing.addSource(_incomeLoading, updateRefreshing);
        _isRefreshing.addSource(_budgetLoading, updateRefreshing);
    }

    public void refresh() {
        refreshTrigger.setValue(true);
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
        try {
            if (bill.getMerchant() != null) {
                bill.setMerchant(java.net.URLDecoder.decode(bill.getMerchant(), "UTF-8"));
            }
            if (bill.getRemark() != null) {
                bill.setRemark(java.net.URLDecoder.decode(bill.getRemark(), "UTF-8"));
            }
            if (bill.getCategoryName() != null) {
                bill.setCategoryName(java.net.URLDecoder.decode(bill.getCategoryName(), "UTF-8"));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error decoding UTF-8", e);
        }
    }

    private void setupBudgetMediators() {
        // Observer for both budget and expense to update all budget UI fields
        androidx.lifecycle.Observer<Object> updateBudgetUI = trigger -> {
            Budget budget = budgetData.getValue();

            BigDecimal expense = monthExpenseAmount.getValue();
            if (expense == null) {
                expense = BigDecimal.ZERO;
            }
            if (budget != null && budget.getUsedAmount() != null) {
                expense = BigDecimal.valueOf(budget.getUsedAmount());
            }
            
            BigDecimal budgetAmount = BigDecimal.ZERO;
            if (budget != null && budget.getAmount() != null) {
                budgetAmount = BigDecimal.valueOf(budget.getAmount());
            }
            
            boolean isBudgetSet = budgetAmount.compareTo(BigDecimal.ZERO) > 0;
            hasBudget.setValue(isBudgetSet);

            if (isBudgetSet) {
                BigDecimal remaining;
                if (budget != null && budget.getRemainingAmount() != null) {
                    remaining = BigDecimal.valueOf(budget.getRemainingAmount());
                } else {
                    remaining = budgetAmount.subtract(expense);
                }
                
                remainingBudget.setValue("¥" + remaining.setScale(2, RoundingMode.HALF_UP).toString());
                
                int progress;
                if (budget != null && budget.getUsageRate() != null) {
                    progress = new BigDecimal(budget.getUsageRate()).setScale(0, RoundingMode.HALF_UP).intValue();
                } else {
                    progress = expense.multiply(new BigDecimal("100")).divide(budgetAmount, 0, RoundingMode.HALF_UP).intValue();
                }
                budgetProgress.setValue(progress);
                
                int colorRes = progress < 80 ? R.color.budget_sufficient : 
                              progress < 100 ? R.color.budget_warning : R.color.budget_exceeded;
                budgetProgressColor.setValue(colorRes);
                
                budgetUsageText.setValue("¥" + expense.setScale(2, RoundingMode.HALF_UP).toString() + "/" + "¥" + budgetAmount.setScale(2, RoundingMode.HALF_UP).toString());
            } else {
                remainingBudget.setValue("¥0.00");
                budgetProgress.setValue(0);
                budgetProgressColor.setValue(R.color.budget_sufficient);
                budgetUsageText.setValue("请先设置预算");
            }
        };

        remainingBudget.addSource(monthExpenseAmount, updateBudgetUI);
        remainingBudget.addSource(budgetData, updateBudgetUI);
        
        budgetProgress.addSource(monthExpenseAmount, updateBudgetUI);
        budgetProgress.addSource(budgetData, updateBudgetUI);
        
        budgetProgressColor.addSource(monthExpenseAmount, updateBudgetUI);
        budgetProgressColor.addSource(budgetData, updateBudgetUI);
        
        budgetUsageText.addSource(monthExpenseAmount, updateBudgetUI);
        budgetUsageText.addSource(budgetData, updateBudgetUI);
        
        hasBudget.addSource(monthExpenseAmount, updateBudgetUI);
        hasBudget.addSource(budgetData, updateBudgetUI);
    }

    public void loadRealData() {
        refresh();
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
        loadFullBillList();
    }

    private String[] getTodayRange() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        String start = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        String end = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        return new String[]{start, end};
    }

    private String[] getMonthRange() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        String start = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        String end = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        return new String[]{start, end};
    }
    
    public LiveData<String> getTodayExpense() { return todayExpense; }
    public LiveData<String> getMonthExpense() { return monthExpense; }
    public LiveData<String> getMonthIncome() { return monthIncome; }
    public LiveData<Boolean> getHasBills() { return hasBills; }
    public LiveData<String> getRemainingBudget() { return remainingBudget; }
    public LiveData<Integer> getBudgetProgress() { return budgetProgress; }
    public LiveData<Integer> getBudgetProgressColor() { return budgetProgressColor; }
    public LiveData<String> getBudgetUsageText() { return budgetUsageText; }
    public LiveData<Boolean> getHasBudget() { return hasBudget; }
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
