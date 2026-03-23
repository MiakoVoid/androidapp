package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.api.AuthService;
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
    private final AuthService authService;

    private UserRepositoryImpl() {
        service = ApiClient.getUserService();
        authService = ApiClient.getAuthService();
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

    public LiveData<BaseResponse<Void>> updateNickname(String nickname) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        User user = new User();
        user.setUsername(nickname);
        service.updateProfile(user).enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                BaseResponse<Void> res = new BaseResponse<>();
                if (response.isSuccessful() && response.body() != null) {
                    res.setSuccess(response.body().isSuccess());
                    res.setMessage(response.body().getMessage());
                } else {
                    res.setSuccess(false);
                    res.setMessage("更新失败");
                }
                liveData.setValue(res);
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                BaseResponse<Void> res = new BaseResponse<>();
                res.setSuccess(false);
                res.setMessage("网络错误");
                liveData.setValue(res);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> changePassword(String oldPwd, String newPwd) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        authService.changePassword(new AuthService.ChangePasswordRequest(oldPwd, newPwd)).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                BaseResponse<Void> res = new BaseResponse<>();
                if (response.isSuccessful() && response.body() != null) {
                    res.setSuccess(response.body().isSuccess());
                    res.setMessage(response.body().getMessage());
                } else {
                    res.setSuccess(false);
                    res.setMessage("修改失败");
                }
                liveData.setValue(res);
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                BaseResponse<Void> res = new BaseResponse<>();
                res.setSuccess(false);
                res.setMessage("网络错误");
                liveData.setValue(res);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> deactivate(String password) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        AuthService.DeactivateRequest req = new AuthService.DeactivateRequest(password);
        authService.deactivate(req).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                BaseResponse<Void> res = new BaseResponse<>();
                if (response.isSuccessful() && response.body() != null) {
                    res.setSuccess(response.body().isSuccess());
                    res.setMessage(response.body().getMessage());
                } else {
                    res.setSuccess(false);
                    res.setMessage("注销失败");
                }
                liveData.setValue(res);
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                BaseResponse<Void> res = new BaseResponse<>();
                res.setSuccess(false);
                res.setMessage("网络错误");
                liveData.setValue(res);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Object>> logout() {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        authService.logout().enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful()) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    public void uploadAvatar(Context context, Uri uri, Long userId, Callback<BaseResponse<String>> callback) {
        // 头像上传逻辑（原有逻辑）
    }
}
