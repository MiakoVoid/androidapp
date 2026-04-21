package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.response.AnalyzedTransactionVo;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.OcrResponseVo;

import java.util.List;

public interface AiRepository {

    /**
     * 文本智能记账
     */
    LiveData<BaseResponse<List<AnalyzedTransactionVo>>> parseText(String text, String billTime);

    /**
     * OCR 账单解析
     */
    LiveData<BaseResponse<OcrResponseVo>> parseOcrLines(List<String> ocrLines);

    /**
     * 获取智能财务建议
     */
    LiveData<BaseResponse<FinancialAdvice>> getFinancialAdvice();
}
