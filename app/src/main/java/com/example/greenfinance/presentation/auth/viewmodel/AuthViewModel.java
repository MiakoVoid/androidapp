package com.example.greenfinance.presentation.auth.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.greenfinance.data.model.AuthResult;
import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.repository.repositoryImpl.AuthRepositoryImpl;
import com.example.greenfinance.data.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    // 登录注册相关的 ViewModel 逻辑
    
    private final AuthRepository authRepository;
    
    public AuthViewModel() {
        // 初始化仓库
        authRepository = new AuthRepositoryImpl();
    }
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @param rememberMe 记住我
     */
    public LiveData<AuthResult> login(String username, String password, boolean rememberMe) {
        try {
            // 数据验证
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }

            if (password == null || password.length() < 6) {
                throw new IllegalArgumentException("密码长度不能少于 6 位");
            }

            return authRepository.login(username, password, rememberMe);
        } catch (IllegalArgumentException e) {
            // 创建一个立即返回错误的 LiveData
            androidx.lifecycle.MutableLiveData<AuthResult> errorResult = new androidx.lifecycle.MutableLiveData<>();
            errorResult.setValue(new AuthResult(false, e.getMessage(), null));
            return errorResult;
        }
    }
    
    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @param confirmPassword 确认密码
     */
    public LiveData<AuthResult> register(String username, String password, String confirmPassword) {
        try {
            // 数据验证
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }
    
            if (username.length() < 3 || username.length() > 20) {
                throw new IllegalArgumentException("用户名长度必须在 3-20 位之间");
            }
    
            if (!username.matches("^[a-zA-Z0-9_]+$")) {
                throw new IllegalArgumentException("用户名只能包含字母、数字和下划线");
            }
    
            if (password == null || password.length() < 6 || password.length() > 20) {
                throw new IllegalArgumentException("密码长度必须在 6-20 位之间");
            }
    
            if (!password.matches("^(?=.*[a-zA-Z])(?=.*\\d).+$")) {
                throw new IllegalArgumentException("密码必须包含字母和数字");
            }
    
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("两次输入的密码不一致");
            }
    
            return authRepository.register(username, password);
        } catch (IllegalArgumentException e) {
            // 创建一个立即返回错误的 LiveData
            androidx.lifecycle.MutableLiveData<AuthResult> errorResult = new androidx.lifecycle.MutableLiveData<>();
            errorResult.setValue(new AuthResult(false, e.getMessage(), null));
            return errorResult;
        }
    }
    
    /**
     * 获取当前用户
     * @return 当前用户
     */
    public LiveData<User> getCurrentUser() {
        return authRepository.getCurrentUser();
    }
    
    /**
     * 检查是否已登录
     * @return 是否已登录
     */
    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }
    
    /**
     * 用户登出
     * @return 登出结果
     */
    public LiveData<Boolean> logout() {
        return authRepository.logout();
    }
    
    /**
     * 修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    public LiveData<AuthResult> changePassword(String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.isEmpty()) {
            androidx.lifecycle.MutableLiveData<AuthResult> result = new androidx.lifecycle.MutableLiveData<>();
            result.setValue(new AuthResult(false, "旧密码不能为空", null));
            return result;
        }
        if (newPassword == null || newPassword.length() < 6) {
            androidx.lifecycle.MutableLiveData<AuthResult> result = new androidx.lifecycle.MutableLiveData<>();
            result.setValue(new AuthResult(false, "新密码长度不能少于 6 位", null));
            return result;
        }
        return authRepository.changePassword(oldPassword, newPassword);
    }
    
    /**
     * 注销账号
     * @param password 验证密码
     * @return 注销结果
     */
    public LiveData<AuthResult> deactivate(String password) {
        if (password == null || password.isEmpty()) {
            androidx.lifecycle.MutableLiveData<AuthResult> result = new androidx.lifecycle.MutableLiveData<>();
            result.setValue(new AuthResult(false, "密码不能为空", null));
            return result;
        }
        return authRepository.deactivate(password);
    }
    
    /**
     * 检查 token 是否有效
     * @return token 是否有效
     */
    public boolean isTokenValid() {
        // 检查 token 是否有效（7 天内）
        return authRepository.isTokenValid();
    }
    
    /**
     * 获取保存的凭据
     * @return 保存的凭据
     */
    public AuthResult getSavedCredentials() {
        return authRepository.getSavedCredentials();
    }
}