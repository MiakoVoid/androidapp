package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

public interface SystemConfigRepository {
    LiveData<BaseResponse<String>> getConfigValue(String configKey);

    LiveData<BaseResponse<Object>> setConfigValue(String configKey, String configValue);

    LiveData<BaseResponse<Integer>> getFirstDayOfMonth();

    LiveData<BaseResponse<Object>> setFirstDayOfMonth(int day);
}

