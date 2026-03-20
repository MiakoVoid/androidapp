package com.example.greenfinance.presentation.auth.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.AuthResult;
import com.example.greenfinance.databinding.ActivityLoginBinding;
import com.example.greenfinance.presentation.auth.viewmodel.AuthViewModel;
import com.example.greenfinance.presentation.MainActivity;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private boolean isTokenExpired = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 初始化安全存储
        try {
            SecurePreferences.init(this);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize SecurePreferences", e);
            Toast.makeText(this, "初始化安全存储失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        
        // 使用DataBinding加载布局
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化ViewModel
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // 检查是否是因token过期而跳转过来的
        checkTokenExpired();

        // 检查是否可以自动登录或填充凭据
        checkSavedCredentials();
        
        // 设置点击事件
        setupClickListeners();
    }

    private void checkTokenExpired() {
        // 检查是否因为token过期而跳转到登录页面
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("expired", false)) {
            isTokenExpired = true;
            Toast.makeText(this, "登录状态已过期，请重新登录", Toast.LENGTH_LONG).show();
        }
    }

    private void checkSavedCredentials() {
        try {
            // 检查token是否有效（7天内）
            if (authViewModel.isTokenValid()) {
                // Token有效，检查是否有保存的凭据可以自动登录
                String username = SecurePreferences.getUsername();
                String password = SecurePreferences.getPassword();
                
                // 直接跳转到主页，同时在后台刷新token
                goToMainActivity();
                
                // 在后台执行登录操作以刷新token
                if (username != null && password != null && !SecurePreferences.isCredentialsExpired()) {
                    refreshCredentialsInBackground(username, password);
                }
                return;
            }
            
            // Token无效或过期，检查是否有保存的凭据（记住我）
            if (SecurePreferences.isRememberMe()) {
                String username = SecurePreferences.getUsername();
                String password = SecurePreferences.getPassword();
                
                // 填充保存的用户名（始终填充）
                if (username != null) {
                    binding.usernameInput.setText(username);
                }
                
                // 如果凭据未过期（7天内），填充密码
                if (password != null && !SecurePreferences.isCredentialsExpired()) {
                    binding.passwordInput.setText(password);
                    binding.rememberMeCheckbox.setChecked(true);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error during saved credentials check", e);
        }
    }

    private void refreshCredentialsInBackground(String username, String password) {
        try {
            // 在后台调用ViewModel进行登录以刷新token，不显示任何UI反馈
            androidx.lifecycle.LiveData<AuthResult> loginResult = 
                authViewModel.login(username, password, true);
            
            loginResult.observe(this, result -> {
                try {
                    if (result.isSuccess()) {
                        Log.d(TAG, "Background credentials refresh successful");
                    } else {
                        Log.d(TAG, "Background credentials refresh failed: " + result.getMessage());
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error handling background credentials refresh result", e);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error initiating background credentials refresh", e);
        }
    }

    private void setupClickListeners() {
        try {
            // 登录按钮点击事件
            binding.loginButton.setOnClickListener(v -> attemptLogin());

            // 跳转到注册页面
            binding.toRegisterButton.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
            Toast.makeText(this, "界面初始化失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void attemptLogin() {
        try {
            // 获取输入的用户名和密码
            String username = Objects.requireNonNull(binding.usernameInput.getText()).toString().trim();
            String password = Objects.requireNonNull(binding.passwordInput.getText()).toString().trim();

            // 验证输入
            if (TextUtils.isEmpty(username)) {
                binding.usernameInputLayout.setError("请输入用户名");
                return;
            } else {
                binding.usernameInputLayout.setError(null);
            }

            if (TextUtils.isEmpty(password)) {
                binding.passwordInputLayout.setError("请输入密码");
                return;
            } else {
                binding.passwordInputLayout.setError(null);
            }

            // 显示登录进度
            binding.loginButton.setText("登录中...");
            binding.loginButton.setEnabled(false);

            // 调用ViewModel进行登录
            boolean rememberMe = binding.rememberMeCheckbox.isChecked();
            androidx.lifecycle.LiveData<AuthResult> loginResult = authViewModel.login(username, password, rememberMe);
            
            loginResult.observe(this, result -> {
                try {
                    binding.loginButton.setText("登录");
                    binding.loginButton.setEnabled(true);

                    if (result.isSuccess()) {
                        // 登录成功，跳转到主页
                        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else {
                        // 登录失败，显示错误信息
                        // 如果之前有token过期提示，再次显示
                        if (isTokenExpired) {
                            Toast.makeText(LoginActivity.this, "登录状态已过期，请重新登录", Toast.LENGTH_LONG).show();
                            isTokenExpired = false; // 重置标记
                        }
                        Toast.makeText(LoginActivity.this, result.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error handling login result", e);
                    binding.loginButton.setText("登录");
                    binding.loginButton.setEnabled(true);
                    binding.loadingIndicator.setVisibility(android.view.View.GONE);
                    // 如果之前有token过期提示，再次显示
                    if (isTokenExpired) {
                        Toast.makeText(LoginActivity.this, "登录状态已过期，请重新登录", Toast.LENGTH_LONG).show();
                        isTokenExpired = false; // 重置标记
                    }
                    Toast.makeText(LoginActivity.this, "登录结果处理失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error attempting login", e);
            binding.loginButton.setText("登录");
            binding.loginButton.setEnabled(true);
            // 如果之前有token过期提示，再次显示
            if (isTokenExpired) {
                Toast.makeText(this, "登录状态已过期，请重新登录", Toast.LENGTH_LONG).show();
                isTokenExpired = false; // 重置标记
            }
            Toast.makeText(this, "登录处理失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void goToMainActivity() {
        try {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to main activity", e);
            Toast.makeText(this, "跳转主页失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

}