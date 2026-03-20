package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ExpectedExpenseService {
    @POST("expected-expense")
    Call<BaseResponse<ExpectedExpense>> createExpectedExpense(@Body ExpectedExpense expectedExpense);

    @GET("expected-expense/{id}")
    Call<BaseResponse<ExpectedExpense>> getExpectedExpenseDetail(@Path("id") long id);

    @PUT("expected-expense/{id}")
    Call<BaseResponse<ExpectedExpense>> updateExpectedExpense(@Path("id") long id, @Body ExpectedExpense expectedExpense);

    @GET("expected-expense/list")
    Call<BaseResponse<List<ExpectedExpense>>> getExpectedExpenseList(
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("expected-expense/list")
    Call<BaseResponse<List<ExpectedExpense>>> getExpectedExpenseListByMonth(
            @Query("page") Integer page,
            @Query("size") Integer size,
            @Query("year") Integer year,
            @Query("month") Integer month
    );

    @POST("expected-expense/confirm/{id}")
    Call<BaseResponse<Object>> confirmExpectedExpense(@Path("id") long id);

    @DELETE("expected-expense/{id}")
    Call<BaseResponse<Object>> deleteExpectedExpense(@Path("id") long id);
}
