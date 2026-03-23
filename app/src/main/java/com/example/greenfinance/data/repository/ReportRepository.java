package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;
import com.example.greenfinance.data.model.CategoryExpense;
import com.example.greenfinance.data.model.DailyExpense;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;
import java.util.List;

public interface ReportRepository {
    LiveData<BaseResponse<List<CategoryExpense>>> getCategoryExpenses(String startDate, String endDate);
    LiveData<BaseResponse<List<DailyExpense>>> getDailyExpenses(String startDate, String endDate);
    LiveData<BaseResponse<FinancialAdvice>> getFinancialAdvice();
    LiveData<FinancialAdvice> getFinancialAdviceFromLocal(int year, int month);
    void saveFinancialAdviceToLocal(FinancialAdvice advice);
    LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenses();
}
