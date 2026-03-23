package com.example.greenfinance.presentation.expectedexpense.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.ExpectedExpenseRepository;
import com.example.greenfinance.data.repository.repositoryImpl.BudgetRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.ExpectedExpenseRepositoryImpl;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ExpectedExpenseListViewModel extends AndroidViewModel {
    private final ExpectedExpenseRepository repository;
    private final BudgetRepositoryImpl budgetRepository;
    
    private final MutableLiveData<List<ExpectedExpense>> expenses = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Budget> budget = new MutableLiveData<>();
    
    private int currentPage = 1;
    private static final int PAGE_SIZE = 20;
    private boolean hasMore = true;
    private int currentYear, currentMonth;

    public ExpectedExpenseListViewModel(@NonNull Application application) {
        super(application);
        repository = ExpectedExpenseRepositoryImpl.getInstance(application);
        budgetRepository = BudgetRepositoryImpl.getInstance();
        
        Calendar cal = Calendar.getInstance();
        currentYear = cal.get(Calendar.YEAR);
        currentMonth = cal.get(Calendar.MONTH) + 1;

        // Listen for data refresh signals
        com.example.greenfinance.common.event.DataRefreshBus.signal().observeForever(signal -> {
            if (signal != null && signal > 0) {
                refresh();
            }
        });
    }

    public void setMonth(int year, int month) {
        this.currentYear = year;
        this.currentMonth = month;
        refresh();
    }

    public void refresh() {
        currentPage = 1;
        hasMore = true;
        loadExpenses(true);
        loadBudget();
    }

    public void loadMore() {
        if (Boolean.TRUE.equals(isLoading.getValue()) || !hasMore) return;
        loadExpenses(false);
    }

    private void loadExpenses(boolean isRefresh) {
        isLoading.setValue(true);
        
        repository.getExpectedExpenseListByMonth(currentPage, PAGE_SIZE, currentYear, currentMonth)
                .observeForever(response -> {
                    isLoading.setValue(false);
                    if (response != null && response.isSuccess()) {
                        List<ExpectedExpense> newData = response.getData();
                        if (newData != null) {
                            // 排序逻辑：未支付（status != 2）优先，然后按日期升序
                            newData.sort((e1, e2) -> {
                                boolean p1 = e1.isPaid();
                                boolean p2 = e2.isPaid();
                                if (p1 != p2) return p1 ? 1 : -1;
                                if (e1.getDueDate() != null && e2.getDueDate() != null) {
                                    return e1.getDueDate().compareTo(e2.getDueDate());
                                }
                                return 0;
                            });
                        }
                        if (isRefresh) {
                            expenses.setValue(newData != null ? newData : new ArrayList<>());
                        } else {
                            List<ExpectedExpense> currentList = expenses.getValue();
                            if (currentList == null) currentList = new ArrayList<>();
                            List<ExpectedExpense> updatedList = new ArrayList<>(currentList);
                            if (newData != null) {
                                updatedList.addAll(newData);
                            }
                            expenses.setValue(updatedList);
                        }
                        hasMore = newData != null && newData.size() == PAGE_SIZE;
                        if (hasMore) currentPage++;
                    } else {
                        errorMessage.setValue(response != null ? response.getMessage() : "加载失败");
                    }
                });
    }

    private void loadBudget() {
        budgetRepository.getBudget(currentYear, currentMonth).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                budget.setValue(response.getData());
            }
        });
    }

    public void confirmExpense(long id) {
        repository.confirm(id).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                refresh();
            } else {
                errorMessage.setValue(response != null ? response.getMessage() : "确认失败");
            }
        });
    }

    public void deleteExpense(long id) {
        repository.delete(id).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                refresh();
            } else {
                errorMessage.setValue(response != null ? response.getMessage() : "删除失败");
            }
        });
    }

    public void updateBudget(double amount) {
        Budget currentBudget = budget.getValue();
        Budget update = new Budget();
        if (currentBudget != null) {
            update.setId(currentBudget.getId());
        }
        update.setAmount(amount);
        update.setYear(currentYear);
        update.setMonth(currentMonth);
        update.setUserId(com.example.greenfinance.common.util.SecurePreferences.getUserId());

        budgetRepository.setBudget(update).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                budget.setValue(response.getData());
                com.example.greenfinance.common.event.DataRefreshBus.notifyChanged();
            } else {
                errorMessage.setValue(response != null ? response.getMessage() : "保存预算失败");
            }
        });
    }

    public LiveData<List<ExpectedExpense>> getExpenses() { return expenses; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Budget> getBudget() { return budget; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;
        public Factory(Application application) { this.application = application; }
        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(ExpectedExpenseListViewModel.class)) {
                return (T) new ExpectedExpenseListViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
