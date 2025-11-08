package com.example.greenfinance.presentation.home.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.repository.BillRepositoryImpl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeViewModel extends ViewModel {
    private static final String TAG = "HomeViewModel";
    
    private MutableLiveData<String> todayExpense = new MutableLiveData<>();
    private MutableLiveData<String> monthExpense = new MutableLiveData<>();
    private MutableLiveData<String> monthIncome = new MutableLiveData<>();
    private MutableLiveData<String> remainingBudget = new MutableLiveData<>();
    private MutableLiveData<Integer> budgetProgress = new MutableLiveData<>();
    private MutableLiveData<Integer> budgetProgressColor = new MutableLiveData<>();
    private MutableLiveData<String> budgetUsageText = new MutableLiveData<>();
    private MutableLiveData<Boolean> hasBudget = new MutableLiveData<>(); // 是否设置了预算
    private MutableLiveData<Boolean> hasBills = new MutableLiveData<>(); // 是否有账单
    
    private BillRepositoryImpl billRepository;
    
    public HomeViewModel() {
        billRepository = BillRepositoryImpl.getInstance();
        // 初始化数据
        initData();
    }
    
    private void initData() {
        loadRealData();
    }
    
    /**
     * 加载真实数据
     */
    private void loadRealData() {
        // 获取今日支出
        loadTodayExpense();
        
        // 获取本月支出和收入
        loadMonthData();
        
        // 检查是否有账单
        checkIfHasBills();
    }
    
    /**
     * 获取今日支出
     */
    private void loadTodayExpense() {
        // 获取今天的开始和结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        String startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        String endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        // 获取今日支出数据 (type=1表示支出)
        billRepository.getBillList(1, 100, startTime, endTime, null, null, 1)
                .observeForever(response -> {
                    if (response != null && response.isSuccess() && response.getData() != null && response.getData().getList() != null) {
                        List<Bill> bills = response.getData().getList();
                        BigDecimal total = BigDecimal.ZERO;
                        for (Bill bill : bills) {
                            total = total.add(bill.getAmount());
                        }
                        todayExpense.postValue("¥" + total.toString());
                    } else {
                        todayExpense.postValue("¥0.00");
                        Log.e(TAG, "获取今日支出失败");
                    }
                });
    }
    
    /**
     * 获取本月支出和收入
     */
    private void loadMonthData() {
        // 获取本月的开始和结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        String startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        String endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.getTime());
        
        // 获取本月支出数据 (type=1表示支出)
        billRepository.getBillList(1, 100, startTime, endTime, null, null, 1)
                .observeForever(response -> {
                    if (response != null && response.isSuccess() && response.getData() != null && response.getData().getList() != null) {
                        List<Bill> bills = response.getData().getList();
                        BigDecimal total = BigDecimal.ZERO;
                        for (Bill bill : bills) {
                            total = total.add(bill.getAmount());
                        }
                        monthExpense.postValue("¥" + total.toString());
                        
                        // 更新预算相关信息
                        updateBudgetData(total);
                    } else {
                        monthExpense.postValue("¥0.00");
                        Log.e(TAG, "获取本月支出失败");
                        // 即使获取失败，也更新预算数据
                        updateBudgetData(BigDecimal.ZERO);
                    }
                });
        
        // 获取本月收入数据 (type=2表示收入)
        billRepository.getBillList(1, 100, startTime, endTime, null, null, 2)
                .observeForever(response -> {
                    if (response != null && response.isSuccess() && response.getData() != null && response.getData().getList() != null) {
                        List<Bill> bills = response.getData().getList();
                        BigDecimal total = BigDecimal.ZERO;
                        for (Bill bill : bills) {
                            total = total.add(bill.getAmount());
                        }
                        monthIncome.postValue("¥" + total.toString());
                    } else {
                        monthIncome.postValue("¥0.00");
                        Log.e(TAG, "获取本月收入失败");
                    }
                });
    }
    
    /**
     * 检查是否有账单
     */
    private void checkIfHasBills() {
        billRepository.getBillList(1, 1, null, null, null, null, null)
                .observeForever(response -> {
                    if (response != null && response.isSuccess() && response.getData() != null) {
                        hasBills.postValue(response.getData().getTotal() > 0);
                    } else {
                        hasBills.postValue(false);
                    }
                });
    }
    
    /**
     * 更新预算数据
     * @param monthExpense 本月支出
     */
    private void updateBudgetData(BigDecimal monthExpense) {
        // 示例数据，实际应该从服务器获取用户设置的预算
        // 这里假设用户预算为5000元
        BigDecimal budget = new BigDecimal("5000.00");
        
        // 检查是否设置了预算（这里简单地假设如果预算大于0就表示已设置）
        boolean isBudgetSet = budget.compareTo(BigDecimal.ZERO) > 0;
        hasBudget.postValue(isBudgetSet);
        
        if (isBudgetSet) {
            BigDecimal remaining = budget.subtract(monthExpense);
            
            remainingBudget.postValue("¥" + remaining.toString());
            
            // 计算预算进度
            int progress = budget.compareTo(BigDecimal.ZERO) > 0 ? 
                    monthExpense.multiply(new BigDecimal("100")).divide(budget, 0, BigDecimal.ROUND_HALF_UP).intValue() : 0;
            budgetProgress.postValue(progress);
            
            // 设置预算进度条颜色
            int colorRes = progress < 80 ? R.color.budget_sufficient : 
                          progress < 100 ? R.color.budget_warning : R.color.budget_exceeded;
            budgetProgressColor.postValue(colorRes);
            
            // 设置预算使用文本
            budgetUsageText.postValue("¥" + monthExpense.toString() + "/" + "¥" + budget.toString());
        } else {
            // 没有设置预算
            remainingBudget.postValue("¥0.00");
            budgetProgress.postValue(0);
            budgetProgressColor.postValue(R.color.budget_sufficient);
            budgetUsageText.postValue("请先设置预算");
        }
    }
    
    public LiveData<String> getTodayExpense() { return todayExpense; }
    public LiveData<String> getMonthExpense() { return monthExpense; }
    public LiveData<String> getMonthIncome() { return monthIncome; }
    public LiveData<String> getRemainingBudget() { return remainingBudget; }
    public LiveData<Integer> getBudgetProgress() { return budgetProgress; }
    public int getBudgetProgressColor() { return budgetProgressColor.getValue() != null ? budgetProgressColor.getValue() : R.color.budget_sufficient; }
    public LiveData<String> getBudgetUsageText() { return budgetUsageText; }
    public LiveData<Boolean> getHasBudget() { return hasBudget; }
    public LiveData<Boolean> getHasBills() { return hasBills; }
    
    // TODO: 添加业务逻辑方法
}