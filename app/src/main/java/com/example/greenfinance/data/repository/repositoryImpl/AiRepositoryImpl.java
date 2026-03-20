package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.data.remote.api.AiService;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.response.BaseResponse;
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

    @Override
    public LiveData<BaseResponse<Bill>> parseText(String text, String billTime) {
        MutableLiveData<BaseResponse<Bill>> liveData = new MutableLiveData<>();
        Map<String, String> body = new HashMap<>();
        body.put("text", text != null ? text : "");
        body.put("billTime", billTime != null ? billTime : "");

        aiService.parseText(body).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(mapBillResponse(response.body()));
                } else {
                    Log.e(TAG, "parseText failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "parseText error: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<List<Bill>>> parseOcrLines(List<String> ocrLines) {
        MutableLiveData<BaseResponse<List<Bill>>> liveData = new MutableLiveData<>();
        aiService.parseOcr(ocrLines).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(mapBillsResponse(response.body()));
                } else {
                    Log.e(TAG, "parseOcr failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "parseOcr error: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    private BaseResponse<List<Bill>> mapBillsResponse(BaseResponse<Object> raw) {
        if (raw == null) {
            return null;
        }
        BaseResponse<List<Bill>> out = new BaseResponse<>();
        out.setSuccess(raw.isSuccess());
        out.setCode(raw.getCode());
        out.setMessage(raw.getMessage());

        if (!raw.isSuccess() || raw.getData() == null) {
            out.setData(null);
            return out;
        }

        List<Bill> bills = AiBillMapper.extractBills(raw.getData());
        out.setData(bills);
        if ((bills == null || bills.isEmpty()) && (out.getMessage() == null || out.getMessage().trim().isEmpty())) {
            out.setSuccess(false);
            out.setMessage("解析失败，请重试");
        }
        return out;
    }

    private BaseResponse<Bill> mapBillResponse(BaseResponse<Object> raw) {
        if (raw == null) {
            return null;
        }
        BaseResponse<Bill> out = new BaseResponse<>();
        out.setSuccess(raw.isSuccess());
        out.setCode(raw.getCode());
        out.setMessage(raw.getMessage());

        if (!raw.isSuccess() || raw.getData() == null) {
            out.setData(null);
            return out;
        }

        Bill bill = AiBillMapper.extractFirstBill(raw.getData());
        out.setData(bill);
        if (bill == null && (out.getMessage() == null || out.getMessage().trim().isEmpty())) {
            out.setSuccess(false);
            out.setMessage("解析失败，请重试");
        }
        return out;
    }
}
