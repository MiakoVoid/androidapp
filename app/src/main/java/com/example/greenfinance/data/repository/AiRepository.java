package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

public interface AiRepository {
    LiveData<BaseResponse<FinancialAdvice>> getFinancialAdvice();

    LiveData<BaseResponse<Bill>> parseText(String text, String billTime);

    LiveData<BaseResponse<List<Bill>>> parseOcrLines(List<String> ocrLines);
}
