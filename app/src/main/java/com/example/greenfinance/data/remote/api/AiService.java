package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AiService {
    @GET("ai/advice")
    Call<BaseResponse<FinancialAdvice>> getFinancialAdvice();

    @POST("ai/text")
    Call<BaseResponse<Object>> parseText(@Body Map<String, String> body);

    @POST("ai/ocr")
    Call<BaseResponse<Object>> parseOcr(@Body List<String> ocrLines);
}
