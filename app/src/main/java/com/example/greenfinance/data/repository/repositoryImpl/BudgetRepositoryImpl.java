package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.BudgetService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BudgetListResponse;
import com.example.greenfinance.data.repository.BudgetRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class BudgetRepositoryImpl implements BudgetRepository {
    private static final String TAG = "BudgetRepositoryImpl";
    private static BudgetRepositoryImpl instance;
    private final BudgetService budgetService;

    private BudgetRepositoryImpl() {
        budgetService = ApiClient.getBudgetService();
    }

    public static BudgetRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new BudgetRepositoryImpl();
        }
        return instance;
    }

    @Override
    public LiveData<BaseResponse<Budget>> getBudget(int year, int month) {
        MutableLiveData<BaseResponse<Budget>> liveData = new MutableLiveData<>();
        budgetService.getBudgetList(1, 1, year, month).enqueue(new Callback<BaseResponse<BudgetListResponse>>() {
            @Override
            public void onResponse(Call<BaseResponse<BudgetListResponse>> call, Response<BaseResponse<BudgetListResponse>> response) {
                BaseResponse<Budget> mapped = new BaseResponse<>();
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<BudgetListResponse> body = response.body();
                    mapped.setSuccess(body.isSuccess());
                    mapped.setCode(body.getCode());
                    mapped.setMessage(body.getMessage());
                    Budget budget = null;
                    BudgetListResponse data = body.getData();
                    if (body.isSuccess() && data != null) {
                        List<Budget> records = data.getRecords();
                        if (records != null && !records.isEmpty()) {
                            budget = records.get(0);
                        }
                    }
                    mapped.setData(budget);
                    liveData.setValue(mapped);
                    return;
                }
                String errorMsg = parseError(response);
                Log.e(TAG, "getBudget failed: " + errorMsg);
                mapped.setSuccess(false);
                mapped.setMessage("获取预算失败: " + errorMsg);
                liveData.setValue(mapped);
            }
            @Override
            public void onFailure(Call<BaseResponse<BudgetListResponse>> call, Throwable t) {
                Log.e(TAG, "getBudget error: " + t.getMessage(), t);
                BaseResponse<Budget> mapped = new BaseResponse<>();
                mapped.setSuccess(false);
                mapped.setMessage("获取预算失败，请检查网络");
                liveData.setValue(mapped);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Budget>> setBudget(Budget budget) {
        MutableLiveData<BaseResponse<Budget>> liveData = new MutableLiveData<>();
        Call<BaseResponse<Budget>> call;
        if (budget != null && budget.getId() != null && budget.getId() > 0) {
            call = budgetService.updateBudget(budget);
        } else {
            call = budgetService.createBudget(budget);
        }
        call.enqueue(new Callback<BaseResponse<Budget>>() {
            @Override
            public void onResponse(Call<BaseResponse<Budget>> call, Response<BaseResponse<Budget>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Budget> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "setBudget failed: " + errorMsg);
                    BaseResponse<Budget> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("保存预算失败: " + errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Budget>> call, Throwable t) {
                Log.e(TAG, "setBudget error: " + t.getMessage(), t);
                BaseResponse<Budget> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("保存预算失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                BaseResponse<?> errorResponse = new com.google.gson.Gson().fromJson(errorJson, BaseResponse.class);
                if (errorResponse != null && errorResponse.getMessage() != null) {
                    return errorResponse.getMessage();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing error body", e);
        }
        return response.message();
    }
}
