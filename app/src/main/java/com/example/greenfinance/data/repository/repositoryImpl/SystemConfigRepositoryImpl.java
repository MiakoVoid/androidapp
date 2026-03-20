package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.SystemConfig;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.SystemConfigService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.SystemConfigRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SystemConfigRepositoryImpl implements SystemConfigRepository {
    private static final String TAG = "SystemConfigRepository";
    private static SystemConfigRepositoryImpl instance;
    private final SystemConfigService service;

    private SystemConfigRepositoryImpl() {
        service = ApiClient.getSystemConfigService();
    }

    public static SystemConfigRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new SystemConfigRepositoryImpl();
        }
        return instance;
    }

    public LiveData<BaseResponse<String>> getConfigValue(String configKey) {
        MutableLiveData<BaseResponse<String>> liveData = new MutableLiveData<>();
        service.getConfigValue(configKey).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> raw = response.body();
                    BaseResponse<String> mapped = new BaseResponse<>();
                    mapped.setSuccess(raw.isSuccess());
                    mapped.setCode(raw.getCode());
                    mapped.setMessage(raw.getMessage());
                    Object data = raw.getData();
                    mapped.setData(data == null ? null : String.valueOf(data));
                    liveData.setValue(mapped);
                } else {
                    Log.e(TAG, "获取系统配置失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "获取系统配置网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Object>> setConfigValue(String configKey, String configValue) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();

        SystemConfig bo = new SystemConfig();
        bo.setConfigKey(configKey);
        bo.setConfigValue(configValue);

        service.updateSystemConfig(bo).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    service.createSystemConfig(bo).enqueue(new Callback<BaseResponse<Object>>() {
                        @Override
                        public void onResponse(Call<BaseResponse<Object>> call2, Response<BaseResponse<Object>> response2) {
                            if (response2.isSuccessful() && response2.body() != null) {
                                liveData.setValue(response2.body());
                            } else {
                                Log.e(TAG, "更新系统配置失败: " + response2.message());
                                liveData.setValue(null);
                            }
                        }

                        @Override
                        public void onFailure(Call<BaseResponse<Object>> call2, Throwable t) {
                            Log.e(TAG, "更新系统配置网络错误: " + t.getMessage(), t);
                            liveData.setValue(null);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "更新系统配置网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });

        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Integer>> getFirstDayOfMonth() {
        MutableLiveData<BaseResponse<Integer>> liveData = new MutableLiveData<>();
        service.getConfigValue("first_day_of_month").enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> raw = response.body();
                    BaseResponse<Integer> mapped = new BaseResponse<>();
                    mapped.setSuccess(raw.isSuccess());
                    mapped.setCode(raw.getCode());
                    mapped.setMessage(raw.getMessage());
                    Integer day = null;
                    Object data = raw.getData();
                    if (data != null) {
                        try {
                            day = Integer.parseInt(String.valueOf(data).trim());
                        } catch (Exception ignored) {
                        }
                    }
                    mapped.setData(day);
                    liveData.setValue(mapped);
                } else {
                    Log.e(TAG, "获取first_day_of_month失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                Log.e(TAG, "获取first_day_of_month网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> setFirstDayOfMonth(int day) {
        return setConfigValue("first_day_of_month", String.valueOf(day));
    }
}
