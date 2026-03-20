package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.AuthResult;
import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.AuthService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.LoginResponse;
import com.example.greenfinance.data.remote.response.RegisterResponse;
import com.example.greenfinance.data.repository.AuthRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 认证仓库实现类
 */
public class AuthRepositoryImpl implements AuthRepository {
    private static final String TAG = "AuthRepositoryImpl";
    
    private final AuthService authService;
    private User currentUser;
    private boolean isLoggedIn = false;

    public AuthRepositoryImpl() {
        this.authService = ApiClient.getAuthService();
        // 初始化时尝试从本地加载已保存的用户信息
        String token = SecurePreferences.getToken();
        long userId = SecurePreferences.getUserId();
        String username = SecurePreferences.getUsername();
        
        if (token != null && userId > 0 && username != null) {
            this.currentUser = new User(userId, username);
            this.isLoggedIn = true;
        }
    }

    @Override
    public LiveData<AuthResult> login(String username, String password, boolean rememberMe) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        
        // 创建登录请求体
        AuthService.LoginRequest loginRequest = new AuthService.LoginRequest(username, password, rememberMe);
        Call<BaseResponse<LoginResponse>> call = authService.login(loginRequest);
        call.enqueue(new Callback<BaseResponse<LoginResponse>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<LoginResponse>> call, @NonNull Response<BaseResponse<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<LoginResponse> baseResponse = response.body();
                    if (baseResponse.isSuccess()) {
                        // 登录成功，创建用户对象
                        LoginResponse loginResponse = baseResponse.getData();
                        currentUser = new User(loginResponse.getUserId(), loginResponse.getUsername());
                        currentUser.setAvatarPath(loginResponse.getAvatarPath());
                        isLoggedIn = true;
                        
                        // 每次登录都保存必要的用户信息和 token
                        if (rememberMe) {
                            SecurePreferences.saveCredentials(loginResponse.getUserId(), username, password, loginResponse.getToken(), true);
                        } else {
                            // 如果不记住我，只保存 token 和用户基本信息，不保存密码
                            SecurePreferences.saveToken(loginResponse.getToken());
                            SecurePreferences.saveUserInfo(loginResponse.getUserId(), loginResponse.getUsername());
                        }
                        
                        result.setValue(new AuthResult(true, "登录成功", currentUser));
                    } else {
                        // 服务端返回错误
                        result.setValue(new AuthResult(false, baseResponse.getMessage(), null));
                    }
                } else {
                    // HTTP错误
                    result.setValue(new AuthResult(false, "登录失败，请稍后重试", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<BaseResponse<LoginResponse>> call, @NonNull Throwable t) {
                Log.e(TAG, "登录请求失败", t);
                result.setValue(new AuthResult(false, "网络连接失败，请检查网络设置", null));
            }
        });
        
        return result;
    }

    @Override
    public LiveData<AuthResult> register(String username, String password) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        
        // 创建注册请求体
        AuthService.RegisterRequest registerRequest = new AuthService.RegisterRequest(username, password);
        Call<BaseResponse<RegisterResponse>> call = authService.register(registerRequest);
        call.enqueue(new Callback<BaseResponse<RegisterResponse>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<RegisterResponse>> call, @NonNull Response<BaseResponse<RegisterResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<RegisterResponse> baseResponse = response.body();
                    if (baseResponse.isSuccess()) {
                        // 注册成功
                        RegisterResponse registerResponse = baseResponse.getData();
                        currentUser = new User(registerResponse.getUserId(), registerResponse.getUsername());
                        isLoggedIn = true;
                        
                        result.setValue(new AuthResult(true, "注册成功", currentUser));
                    } else {
                        // 服务端返回错误
                        result.setValue(new AuthResult(false, baseResponse.getMessage(), null));
                    }
                } else {
                    // HTTP错误
                    result.setValue(new AuthResult(false, "注册失败，请稍后重试", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<BaseResponse<RegisterResponse>> call, @NonNull Throwable t) {
                Log.e(TAG, "注册请求失败", t);
                result.setValue(new AuthResult(false, "网络连接失败，请检查网络设置", null));
            }
        });
        
        return result;
    }

    @Override
    public LiveData<Boolean> logout() {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        // 1. 调用服务器注销
        authService.logout().enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<Object>> call, @NonNull Response<BaseResponse<Object>> response) {
                // 不管服务器返回成功还是失败，本地都要清除
                performLocalLogout(result);
            }

            @Override
            public void onFailure(@NonNull Call<BaseResponse<Object>> call, @NonNull Throwable t) {
                // 网络失败也要执行本地登出
                performLocalLogout(result);
            }
        });
        
        return result;
    }

    private void performLocalLogout(MutableLiveData<Boolean> result) {
        // 清除用户信息
        currentUser = null;
        isLoggedIn = false;
        // 清除保存的凭据
        SecurePreferences.clearCredentials();
        result.setValue(true);
    }

    @Override
    public LiveData<AuthResult> changePassword(String oldPassword, String newPassword) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        AuthService.ChangePasswordRequest request = new AuthService.ChangePasswordRequest(oldPassword, newPassword);
        
        authService.changePassword(request).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<Object>> call, @NonNull Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> baseResponse = response.body();
                    if (baseResponse.isSuccess()) {
                        result.setValue(new AuthResult(true, "修改密码成功", null));
                    } else {
                        result.setValue(new AuthResult(false, baseResponse.getMessage(), null));
                    }
                } else {
                    result.setValue(new AuthResult(false, "修改密码失败，请稍后重试", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<BaseResponse<Object>> call, @NonNull Throwable t) {
                result.setValue(new AuthResult(false, "网络请求失败", null));
            }
        });
        
        return result;
    }

    @Override
    public LiveData<AuthResult> deactivate(String password) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        AuthService.DeactivateRequest request = new AuthService.DeactivateRequest(password);
        
        authService.deactivate(request).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<Object>> call, @NonNull Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> baseResponse = response.body();
                    if (baseResponse.isSuccess()) {
                        // 注销成功后，执行本地登出
                        performLocalLogout(new MutableLiveData<>());
                        result.setValue(new AuthResult(true, "账号注销申请已提交", null));
                    } else {
                        result.setValue(new AuthResult(false, baseResponse.getMessage(), null));
                    }
                } else {
                    result.setValue(new AuthResult(false, "注销请求失败，请稍后重试", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<BaseResponse<Object>> call, @NonNull Throwable t) {
                result.setValue(new AuthResult(false, "网络请求失败", null));
            }
        });
        
        return result;
    }

    @Override
    public LiveData<User> getCurrentUser() {
        MutableLiveData<User> result = new MutableLiveData<>();
        result.setValue(currentUser);
        return result;
    }

    @Override
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    @Override
    public boolean isTokenValid() {
        // 检查token是否过期（7天内有效）
        return !SecurePreferences.isTokenExpired();
    }
    
    @Override
    public String getSavedToken() {
        return SecurePreferences.getToken();
    }
    
    @Override
    public AuthResult getSavedCredentials() {
        // 检查是否有保存的凭据且未过期（7天内有效）
        if (SecurePreferences.isRememberMe() && !SecurePreferences.isCredentialsExpired()) {
            String username = SecurePreferences.getUsername();
            long userId = SecurePreferences.getUserId();
            if (username != null && userId > 0) {
                // 创建一个包含真实ID的用户对象
                User user = new User(userId, username);
                return new AuthResult(true, "使用保存的凭据", user);
            }
        }
        return null;
    }
}