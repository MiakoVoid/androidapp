package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.response.AnalyzedTransactionVo;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.OcrResponseVo;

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
     * 文本智能记账
     */
    @POST("ai/text")
    Call<BaseResponse<List<AnalyzedTransactionVo>>> parseText(@Body Map<String, Object> params);

    /**
     * OCR 账单解析
     */
    @POST("ai/ocr")
    Call<BaseResponse<OcrResponseVo>> parseOcr(@Body List<String> ocrLines);
}
