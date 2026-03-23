package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.OcrBillParseResult;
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


    @Override
    public LiveData<BaseResponse<List<Bill>>> parseText(String text, String billTime, Boolean isExpected) {
        MutableLiveData<BaseResponse<List<Bill>>> liveData = new MutableLiveData<>();
        Map<String, Object> params = new HashMap<>();
        params.put("text", text);
        params.put("billTime", billTime);
        params.put("isExpected", isExpected);
        
        aiService.parseText(params).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(mapBillsResponse(response.body()));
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
        aiService.parseOcr(ocrLines).enqueue(new Callback<BaseResponse<OcrBillParseResult>>() {
            @Override
            public void onResponse(Call<BaseResponse<OcrBillParseResult>> call, Response<BaseResponse<OcrBillParseResult>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<OcrBillParseResult> ocrResponse = response.body();
                    liveData.setValue(mapOcrResponseToBills(ocrResponse));
                } else {
                    Log.e(TAG, "parseOcr failed: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<OcrBillParseResult>> call, Throwable t) {
                Log.e(TAG, "parseOcr error: " + t.getMessage(), t);
                liveData.setValue(null);
            }

        });
        return liveData;
    }

    /**
     * 将 OCR 响应转换为账单列表响应
     * @param ocrResponse OCR 解析结果，包含 billScene、sceneConfidence 和 bills 字段
     * @return 账单列表响应
     */
    private BaseResponse<List<Bill>> mapOcrResponseToBills(BaseResponse<OcrBillParseResult> ocrResponse) {
        if (ocrResponse == null) {
            return null;
        }

        BaseResponse<List<Bill>> result = new BaseResponse<>();
        result.setSuccess(ocrResponse.isSuccess());
        result.setCode(ocrResponse.getCode());
        result.setMessage(ocrResponse.getMessage());

        if (!ocrResponse.isSuccess() || ocrResponse.getData() == null) {
            result.setData(null);
            return result;
        }

        // 从 OcrBillParseResult 的 bills 字段中提取账单列表
        OcrBillParseResult parseResult = ocrResponse.getData();
        List<Bill> bills = parseResult.getBills();
        
        // 记录日志以便调试
        Log.d(TAG, "OCR 识别结果 - billScene: " + parseResult.getBillScene() 
                + ", sceneConfidence: " + parseResult.getSceneConfidence() 
                + ", bills 数量：" + (bills != null ? bills.size() : 0));
        
        result.setData(bills);
        
        if ((bills == null || bills.isEmpty()) && (result.getMessage() == null || result.getMessage().trim().isEmpty())) {
            result.setSuccess(false);
            result.setMessage("未识别到账单，请重试");
        }
        
        return result;
    }

    private BaseResponse<List<Bill>> mapBillsResponse(BaseResponse<Object> raw) {
        if (raw == null) {
            return null;
        }

        // 增加解析结果 Log
        Log.d(TAG, "AI 原始返回数据: " + ApiClient.getGson().toJson(raw));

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
