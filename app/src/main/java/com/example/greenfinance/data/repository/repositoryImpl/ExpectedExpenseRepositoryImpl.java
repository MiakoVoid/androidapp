package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.Context;
import android.icu.text.SimpleDateFormat;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.local.AppDatabase;
import com.example.greenfinance.data.local.dao.ExpectedExpenseDao;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.ExpectedExpenseService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.ExpectedExpenseRepository;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExpectedExpenseRepositoryImpl implements ExpectedExpenseRepository {
    private static final String TAG = "ExpectedExpenseRepo";
    private static ExpectedExpenseRepositoryImpl instance;
    private final ExpectedExpenseService service;
    private final ExpectedExpenseDao expectedExpenseDao;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private ExpectedExpenseRepositoryImpl(Context context) {
        service = ApiClient.getExpectedExpenseService();
        expectedExpenseDao = AppDatabase.getInstance(context).expectedExpenseDao();
    }

    public static synchronized ExpectedExpenseRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new ExpectedExpenseRepositoryImpl(context);
        }
        return instance;
    }

    public LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenseList(int page, int size) {
        return getExpectedExpenses(page, size);
    }

    @Override
    public LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenses(Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 20;
        MutableLiveData<BaseResponse<List<ExpectedExpense>>> liveData = new MutableLiveData<>();
        service.getExpectedExpenseList(page, size, null, null).enqueue(new Callback<BaseResponse<List<ExpectedExpense>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<ExpectedExpense>>> call, Response<BaseResponse<List<ExpectedExpense>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<List<ExpectedExpense>> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess() && body.getData() != null) {
                        executor.execute(() -> expectedExpenseDao.insertExpectedExpenses(body.getData()));
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "getExpectedExpenseList failed: " + errorMsg);
                    fallbackToLocal(liveData);
                }
            }
    
            @Override
            public void onFailure(Call<BaseResponse<List<ExpectedExpense>>> call, Throwable t) {
                Log.e(TAG, "getExpectedExpenseList error: " + t.getMessage(), t);
                fallbackToLocal(liveData);
            }
        });
        return liveData;
    }

    private void fallbackToLocal(MutableLiveData<BaseResponse<List<ExpectedExpense>>> liveData) {
        expectedExpenseDao.getAllExpectedExpenses().observeForever(expenses -> {
            BaseResponse<List<ExpectedExpense>> localResponse = new BaseResponse<>();
            localResponse.setSuccess(true);
            if (expenses != null && !expenses.isEmpty()) {
                localResponse.setMessage("已加载本地缓存数据");
                localResponse.setData(expenses);
            } else {
                localResponse.setMessage("暂无数据");
                localResponse.setData(new java.util.ArrayList<>());
            }
            liveData.setValue(localResponse);
        });
    }
    
    @Override
    public LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenseListByMonth(int page, int size, int year, int month) {
        MutableLiveData<BaseResponse<List<ExpectedExpense>>> liveData = new MutableLiveData<>();
        service.getExpectedExpenseList(page, size, year, month).enqueue(new Callback<BaseResponse<List<ExpectedExpense>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<ExpectedExpense>>> call, Response<BaseResponse<List<ExpectedExpense>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<List<ExpectedExpense>> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess() && body.getData() != null) {
                        executor.execute(() -> expectedExpenseDao.insertExpectedExpenses(body.getData()));
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "getExpectedExpenseListByMonth failed: " + errorMsg);
                    fallbackToLocalByMonth(year, month, liveData);
                }
            }
    
            @Override
            public void onFailure(Call<BaseResponse<List<ExpectedExpense>>> call, Throwable t) {
                Log.e(TAG, "getExpectedExpenseListByMonth error: " + t.getMessage(), t);
                fallbackToLocalByMonth(year, month, liveData);
            }
        });
        return liveData;
    }

    private void fallbackToLocalByMonth(int year, int month, MutableLiveData<BaseResponse<List<ExpectedExpense>>> liveData) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(year, month - 1, 1, 0, 0, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();
        
        cal.add(java.util.Calendar.MONTH, 1);
        long end = cal.getTimeInMillis();

        expectedExpenseDao.getExpectedExpensesByTimeRange(start, end).observeForever(expenses -> {
            BaseResponse<List<ExpectedExpense>> localResponse = new BaseResponse<>();
            localResponse.setSuccess(true);
            if (expenses != null && !expenses.isEmpty()) {
                localResponse.setMessage("已加载本地缓存数据");
                localResponse.setData(expenses);
            } else {
                localResponse.setMessage("暂无数据");
                localResponse.setData(new java.util.ArrayList<>());
            }
            liveData.setValue(localResponse);
        });
    }

    @Override
    public LiveData<BaseResponse<ExpectedExpense>> createExpectedExpense(ExpectedExpense expectedExpense) {
        MutableLiveData<BaseResponse<ExpectedExpense>> liveData = new MutableLiveData<>();
        service.createExpectedExpense(expectedExpense).enqueue(new Callback<BaseResponse<ExpectedExpense>>() {
            @Override
            public void onResponse(Call<BaseResponse<ExpectedExpense>> call, Response<BaseResponse<ExpectedExpense>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<ExpectedExpense> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "createExpectedExpense failed: " + errorMsg);
                    BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("保存失败: " + errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<ExpectedExpense>> call, Throwable t) {
                Log.e(TAG, "createExpectedExpense error: " + t.getMessage(), t);
                BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("保存失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<ExpectedExpense>> getExpectedExpenseDetail(long id) {
        MutableLiveData<BaseResponse<ExpectedExpense>> liveData = new MutableLiveData<>();
        service.getExpectedExpenseDetail(id).enqueue(new Callback<BaseResponse<ExpectedExpense>>() {
            @Override
            public void onResponse(Call<BaseResponse<ExpectedExpense>> call, Response<BaseResponse<ExpectedExpense>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "getExpectedExpenseDetail failed: " + errorMsg);
                    BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("获取详情失败: " + errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<ExpectedExpense>> call, Throwable t) {
                Log.e(TAG, "getExpectedExpenseDetail error: " + t.getMessage(), t);
                BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("获取详情失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<ExpectedExpense>> updateExpectedExpense(long id, ExpectedExpense expectedExpense) {
        MutableLiveData<BaseResponse<ExpectedExpense>> liveData = new MutableLiveData<>();
        service.updateExpectedExpense(id, expectedExpense).enqueue(new Callback<BaseResponse<ExpectedExpense>>() {
            @Override
            public void onResponse(Call<BaseResponse<ExpectedExpense>> call, Response<BaseResponse<ExpectedExpense>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<ExpectedExpense> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "updateExpectedExpense failed: " + errorMsg);
                    BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("更新失败: " + errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<ExpectedExpense>> call, Throwable t) {
                Log.e(TAG, "updateExpectedExpense error: " + t.getMessage(), t);
                BaseResponse<ExpectedExpense> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("更新失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> confirm(long id) {
        return confirmExpectedExpense(id);
    }

    @Override
    public LiveData<BaseResponse<Object>> confirmExpectedExpense(long id) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        service.confirmExpectedExpense(id).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "confirm failed: " + errorMsg);
                    BaseResponse<Object> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage(errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "confirm error: " + t.getMessage(), t);
                BaseResponse<Object> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("确认失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> delete(long id) {
        return deleteExpectedExpense(id);
    }

    @Override
    public LiveData<BaseResponse<Object>> deleteExpectedExpense(long id) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        service.deleteExpectedExpense(id).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    String errorMsg = parseError(response);
                    Log.e(TAG, "delete failed: " + errorMsg);
                    BaseResponse<Object> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage(errorMsg);
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "delete error: " + t.getMessage(), t);
                BaseResponse<Object> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("删除失败，请检查网络");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                BaseResponse<?> errorResponse = ApiClient.getGson().fromJson(errorJson, BaseResponse.class);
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
