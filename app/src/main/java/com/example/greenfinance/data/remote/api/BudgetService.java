package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BudgetListResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface BudgetService {
    @GET("budget")
    Call<BaseResponse<BudgetListResponse>> getBudgetList(
            @Query("page") int page,
            @Query("size") int size,
            @Query("year") Integer year,
            @Query("month") Integer month
    );

    @GET("budget/statistics")
    Call<BaseResponse<Budget>> getBudgetStatistics(@Query("year") int year, @Query("month") int month);

    @POST("budget")
    Call<BaseResponse<Budget>> createBudget(@Body Budget budget);

    @PUT("budget")
    Call<BaseResponse<Budget>> updateBudget(@Body Budget budget);
}
