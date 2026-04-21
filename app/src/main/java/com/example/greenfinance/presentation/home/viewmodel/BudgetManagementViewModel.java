package com.example.greenfinance.presentation.home.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.repository.repositoryImpl.BudgetRepositoryImpl;

import com.example.greenfinance.presentation.common.BaseViewModel;

import java.math.BigDecimal;

/**
 * 预算管理 ViewModel
 */
public class BudgetManagementViewModel extends BaseViewModel {

    private final BudgetRepositoryImpl budgetRepository;

    private final MutableLiveData<Budget> currentBudget = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saving = new MutableLiveData<>();

    public BudgetManagementViewModel(@NonNull Application application) {
        super(application);
        budgetRepository = BudgetRepositoryImpl.getInstance();
    }

    @Override
    public void refresh() {
        loadCurrentMonthBudget();
    }

    /**
     * 加载当前月份的预算
     */
    public void loadCurrentMonthBudget() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH) + 1;

        observeOnce(budgetRepository.getBudget(year, month), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                currentBudget.setValue(response.getData());
            }
        });
    }

    /**
     * 保存预算
     */
    public void saveBudget(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            message.setValue("请输入有效的预算金额");
            return;
        }

        saving.setValue(true);

        // 获取当前年月
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH) + 1;

        // 创建或更新预算
        Budget budget = new Budget();
        budget.setYear(year);
        budget.setMonth(month);
        budget.setAmount(amount.doubleValue());

        observeOnce(budgetRepository.setBudget(budget), response -> {
            saving.setValue(false);
            if (response != null && response.isSuccess()) {
                currentBudget.setValue(response.getData());
                message.setValue("保存成功");
            } else {
                String msg = response != null ? response.getMessage() : "保存失败";
                message.setValue(msg);
            }
        });
    }

    // Getters
    public LiveData<Budget> getCurrentBudget() {
        return currentBudget;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<Boolean> getSaving() {
        return saving;
    }
}
