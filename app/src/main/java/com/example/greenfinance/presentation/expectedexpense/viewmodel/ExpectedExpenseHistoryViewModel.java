package com.example.greenfinance.presentation.expectedexpense.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.repository.ExpectedExpenseRepository;
import com.example.greenfinance.data.repository.repositoryImpl.ExpectedExpenseRepositoryImpl;

import java.util.List;

/**
 * 预计支出历史 ViewModel
 */
public class ExpectedExpenseHistoryViewModel extends AndroidViewModel {

    private final ExpectedExpenseRepository repository;
    private final MutableLiveData<List<ExpectedExpense>> history = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isEmpty = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    private int year;
    private int month;

    // 内存缓存：Key 为 "yyyy-MM"
    private final java.util.Map<String, List<ExpectedExpense>> cache = new java.util.HashMap<>();

    public ExpectedExpenseHistoryViewModel(@NonNull Application application) {
        super(application);
        this.repository = ExpectedExpenseRepositoryImpl.getInstance(application);
        
        java.util.Calendar cal = java.util.Calendar.getInstance();
        this.year = cal.get(java.util.Calendar.YEAR);
        this.month = cal.get(java.util.Calendar.MONTH) + 1;

        // 监听数据刷新信号
        com.example.greenfinance.common.event.DataRefreshBus.signal().observeForever(signal -> {
            if (signal != null && signal > 0) {
                cache.clear(); // 刷新时清除缓存
                loadHistory();
            }
        });
        
        // 初次加载
        loadHistory();
    }

    public void setYearMonth(int year, int month) {
        if (this.year == year && this.month == month) return;
        this.year = year;
        this.month = month;
        loadHistory();
    }

    public void loadHistory() {
        String cacheKey = String.format(java.util.Locale.US, "%04d-%02d", year, month);
        if (cache.containsKey(cacheKey)) {
            List<ExpectedExpense> cachedData = cache.get(cacheKey);
            history.setValue(cachedData);
            isEmpty.setValue(cachedData == null || cachedData.isEmpty());
            errorMessage.setValue(null);
            return;
        }

        isLoading.setValue(true);
        errorMessage.setValue(null);
        isEmpty.setValue(false);

        // 调用带日期筛选的接口
        repository.getExpectedExpenseListByMonth(1, 100, year, month).observeForever(response -> {
            isLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                List<ExpectedExpense> list = response.getData();
                if (list != null) {
                    // 按照创建时间倒序排列 (createdAt desc)
                    list.sort((e1, e2) -> {
                        if (e1.getCreateTime() == null || e2.getCreateTime() == null) return 0;
                        return e2.getCreateTime().compareTo(e1.getCreateTime());
                    });
                } else {
                    list = new java.util.ArrayList<>();
                }
                cache.put(cacheKey, list);
                history.setValue(list);
                isEmpty.setValue(list.isEmpty());
            } else {
                errorMessage.setValue(response != null ? response.getMessage() : "加载历史失败，请重试");
            }
        });
    }

    public int getYear() { return year; }
    public int getMonth() { return month; }

    public LiveData<List<ExpectedExpense>> getHistory() { return history; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getIsEmpty() { return isEmpty; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
