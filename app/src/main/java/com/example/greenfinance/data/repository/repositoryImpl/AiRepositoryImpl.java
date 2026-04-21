package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.api.AiService;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.response.AnalyzedTransactionVo;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.OcrResponseVo;
import com.example.greenfinance.data.repository.AiRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiRepositoryImpl implements AiRepository {
    private static final String TAG = "AiRepository";
    private static AiRepositoryImpl instance;
    private final AiService aiService;

    private AiRepositoryImpl() {
        aiService = ApiClient.getAiService();
    }

    public static synchronized AiRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new AiRepositoryImpl();
        }
        return instance;
    }

    @Override
    public LiveData<BaseResponse<List<AnalyzedTransactionVo>>> parseText(String text, String billTime) {
        MutableLiveData<BaseResponse<List<AnalyzedTransactionVo>>> liveData = new MutableLiveData<>();
        Map<String, Object> params = new HashMap<>();
        params.put("text", text);
        if (billTime != null) {
            params.put("billtime", billTime);
        }
        
        aiService.parseText(params).enqueue(new Callback<BaseResponse<List<AnalyzedTransactionVo>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<AnalyzedTransactionVo>>> call, Response<BaseResponse<List<AnalyzedTransactionVo>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "parseText failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<List<AnalyzedTransactionVo>>> call, Throwable t) {
                Log.e(TAG, "parseText error: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<OcrResponseVo>> parseOcrLines(List<String> ocrLines) {
        MutableLiveData<BaseResponse<OcrResponseVo>> liveData = new MutableLiveData<>();
        aiService.parseOcr(ocrLines).enqueue(new Callback<BaseResponse<OcrResponseVo>>() {
            @Override
            public void onResponse(Call<BaseResponse<OcrResponseVo>> call, Response<BaseResponse<OcrResponseVo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "parseOcr failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<OcrResponseVo>> call, Throwable t) {
                Log.e(TAG, "parseOcr error: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<FinancialAdvice>> getFinancialAdvice() {
        MutableLiveData<BaseResponse<FinancialAdvice>> liveData = new MutableLiveData<>();
        aiService.getFinancialAdvice().enqueue(new Callback<BaseResponse<FinancialAdvice>>() {
            @Override
            public void onResponse(Call<BaseResponse<FinancialAdvice>> call, Response<BaseResponse<FinancialAdvice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "getFinancialAdvice failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<FinancialAdvice>> call, Throwable t) {
                Log.e(TAG, "getFinancialAdvice error: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }
}
