package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.CategoryExpense;
import com.example.greenfinance.data.model.DailyExpense;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ReportService {
    @GET("report/category-expense")
    Call<BaseResponse<List<CategoryExpense>>> getCategoryExpenses(@Query("startDate") String startDate, @Query("endDate") String endDate);

    @GET("report/daily-trend")
    Call<BaseResponse<List<DailyExpense>>> getDailyExpenses(@Query("startDate") String startDate, @Query("endDate") String endDate);

    @GET("report/advice")
    Call<BaseResponse<FinancialAdvice>> getFinancialAdvice();

    @GET("report/expected-expense")
    Call<BaseResponse<List<ExpectedExpense>>> getExpectedExpenses();
}
