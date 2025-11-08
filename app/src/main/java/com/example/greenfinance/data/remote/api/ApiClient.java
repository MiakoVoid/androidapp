package com.example.greenfinance.data.remote.api;

import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.presentation.auth.view.LoginActivity;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * API客户端配置类
 */
public class ApiClient {
//    private static final String BASE_URL = "http://192.168.0.102:8080/api/";
    private static final String BASE_URL = "http://10.0.2.2:8080/api/"; // 模拟器访问本地服务器的地址，必须以/结尾
    private static final String TAG = "ApiClient";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            // 添加日志拦截器，方便调试
            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // 创建token拦截器
            Interceptor tokenInterceptor = new Interceptor() {
                @NonNull
                @Override
                public Response intercept(@NonNull Chain chain) throws IOException {
                    Request originalRequest = chain.request();
                    Request.Builder requestBuilder = originalRequest.newBuilder();
                    
                    // 获取token
                    String token = SecurePreferences.getToken();
                    
                    // 为除了注册和登录之外的所有请求添加token
                    String url = originalRequest.url().toString();
                    if (token != null && !url.endsWith("/auth/login") && !url.endsWith("/auth/register")) {
                        Log.d(TAG, "Adding token to request: " + url);
                        requestBuilder.addHeader("Authorization", "Bearer " + token);
                    }
                    
                    Request newRequest = requestBuilder.build();
                    Response response = chain.proceed(newRequest);
                    
                    // 检查401响应（未授权）
                    if (response.code() == 401) {
                        Log.d(TAG, "Received 401 Unauthorized response");
                        // 清除过期的凭据
                        SecurePreferences.clearCredentials();
                        
                        // 如果有上下文，发送广播或启动登录Activity
                        if (SecurePreferences.getAppContext() != null) {
                            Intent intent = new Intent(SecurePreferences.getAppContext(), LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            intent.putExtra("expired", true);
                            SecurePreferences.getAppContext().startActivity(intent);
                        }
                    }
                    
                    return response;
                }
            };

            // 创建OkHttpClient
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(tokenInterceptor)
                    .addInterceptor(interceptor)
                    .build();

            // 创建Retrofit实例
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /**
     * 获取认证服务接口
     * @return AuthService实例
     */
    public static AuthService getAuthService() {
        return getClient().create(AuthService.class);
    }

    /**
     * 获取分类服务接口
     * @return CategoryService实例
     */
    public static CategoryService getCategoryService() {
        return getClient().create(CategoryService.class);
    }

    /**
     * 获取账单服务接口
     * @return BillService实例
     */
    public static BillService getBillService() {
        return getClient().create(BillService.class);
    }
}