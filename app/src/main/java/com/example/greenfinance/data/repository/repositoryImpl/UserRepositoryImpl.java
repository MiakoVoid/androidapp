package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.UserService;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepositoryImpl {
    private static final String TAG = "UserRepository";
    private static UserRepositoryImpl instance;
    private final UserService service;

    private UserRepositoryImpl() {
        service = ApiClient.getUserService();
    }

    public static synchronized UserRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new UserRepositoryImpl();
        }
        return instance;
    }

    public LiveData<BaseResponse<User>> getProfile() {
        MutableLiveData<BaseResponse<User>> liveData = new MutableLiveData<>();
        service.getProfile().enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "获取用户信息失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                Log.e(TAG, "获取用户信息网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<User>> updateProfile(User user) {
        MutableLiveData<BaseResponse<User>> liveData = new MutableLiveData<>();
        service.updateProfile(user).enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "更新用户信息失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                Log.e(TAG, "更新用户信息网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }
}
