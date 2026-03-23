package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.model.OcrBillParseResult;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AiService {
    @GET("ai/advice")
    Call<BaseResponse<FinancialAdvice>> getFinancialAdvice();

    /**
     * 文本记账（支持普通账单和预计支出）
     */
    @POST("ai/text")
    Call<BaseResponse<Object>> parseText(@Body Map<String, Object> params);

    @POST("ai/ocr")
    Call<BaseResponse<OcrBillParseResult>> parseOcr(@Body List<String> ocrLines);
}
