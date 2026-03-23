package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

public interface AiRepository {

    LiveData<BaseResponse<List<Bill>>> parseText(String text, String billTime, Boolean isExpected);

    LiveData<BaseResponse<List<Bill>>> parseOcrLines(List<String> ocrLines);
}
