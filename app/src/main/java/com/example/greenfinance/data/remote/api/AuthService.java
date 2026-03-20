package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.LoginResponse;
import com.example.greenfinance.data.remote.response.RegisterResponse;

import lombok.Data;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * 认证相关API接口
 */
public interface AuthService {
    /**
     * 用户登录
     * @param loginRequest 登录请求体
     * @return 登录响应
     */
    @POST("auth/login")
    Call<BaseResponse<LoginResponse>> login(@Body LoginRequest loginRequest);

    /**
     * 用户注册
     * @param registerRequest 注册请求体
     * @return 注册响应
     */
    @POST("auth/register")
    Call<BaseResponse<RegisterResponse>> register(@Body RegisterRequest registerRequest);
    
    /**
     * 用户登出
     * @return 登出响应
     */
    @POST("auth/logout")
    Call<BaseResponse<Object>> logout();

    /**
     * 修改密码
     * @param changePasswordRequest 修改密码请求体
     * @return 修改密码响应
     */
    @POST("auth/change-password")
    Call<BaseResponse<Object>> changePassword(@Body ChangePasswordRequest changePasswordRequest);

    /**
     * 注销账号
     * @param password 验证密码请求体
     * @return 注销账号响应
     */
    @POST("auth/deactivate")
    Call<BaseResponse<Object>> deactivate(@Body DeactivateRequest password);
    
    /**
     * 登录请求体
     */
    @Data
    class LoginRequest {
        private String username;
        private String password;
        private boolean rememberMe;
        public LoginRequest(String username, String password, boolean rememberMe) {
            this.username = username;
            this.password = password;
            this.rememberMe = rememberMe;
        }
    }

    /**
     * 注册请求体
     */
    @Data
    class RegisterRequest {
        private String username;
        private String password;
        public RegisterRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    /**
     * 修改密码请求体
     */
    @Data
    class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        public ChangePasswordRequest(String oldPassword, String newPassword) {
            this.oldPassword = oldPassword;
            this.newPassword = newPassword;
        }
    }

    /**
     * 注销账号请求体
     */
    @Data
    class DeactivateRequest {
        private String password;
        public DeactivateRequest(String password) {
            this.password = password;
        }
    }
}