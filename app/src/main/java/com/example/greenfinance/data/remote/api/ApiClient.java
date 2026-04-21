package com.example.greenfinance.data.remote.api;

import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.presentation.auth.view.LoginActivity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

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
//    private static final String BASE_URL = "http://localhost:8080/api/"; // 配合 adb reverse 使用
//    private static final String BASE_URL = "http://10.0.2.2:8080/api/"; // 模拟器访问本地服务器的地址，必须以/结尾
//    private static final String BASE_URL = "https://mhavgyamspwf.ap-northeast-1.clawcloudrun.com/api/";
    private static final String BASE_URL = "http://10.162.51.165:8080/api/";
    private static final String TAG = "ApiClient";
    private static Retrofit retrofit = null;
    private static Gson gsonInstance = null;

    /**
     * 获取基础 URL
     * @return 基础 URL
     */
    public static String getBaseUrl() {
        return BASE_URL;
    }

    /**
     * 获取全局统一配置的 Gson 实例
     */
    public static Gson getGson() {
        if (gsonInstance == null) {
            MultiFormatDateAdapter dateAdapter = new MultiFormatDateAdapter();
            gsonInstance = new GsonBuilder()
                    .setDateFormat("yyyy-MM-dd HH:mm:ss") // 默认格式保底
                    .registerTypeAdapter(Date.class, dateAdapter)
                    .registerTypeAdapter(java.sql.Timestamp.class, dateAdapter)
                    .registerTypeAdapter(java.sql.Date.class, dateAdapter)
                    .setLenient()
                    .create();
        }
        return gsonInstance;
    }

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

                    // 统一设置 Content-Type 和 Accept 头部，确保使用 UTF-8
                    // 使用 header() 方法覆盖可能存在的旧 header，而不是 addHeader()
                    requestBuilder.header("Accept", "application/json; charset=UTF-8");
                    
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

            // 创建OkHttpClient，延长超时时间以适配 AI 识别接口
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(tokenInterceptor)
                    .addInterceptor(interceptor)
                    .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build();

            // 使用统一的 Gson 实例
            Gson gson = getGson();

            // 创建Retrofit实例
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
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

    public static SubCategoryService getSubCategoryService() {
        return getClient().create(SubCategoryService.class);
    }

    /**
     * 获取账单服务接口
     * @return BillService实例
     */
    public static BillService getBillService() {
        return getClient().create(BillService.class);
    }

    public static AiService getAiService() {
        return getClient().create(AiService.class);
    }

    public static ExpectedExpenseService getExpectedExpenseService() {
        return getClient().create(ExpectedExpenseService.class);
    }

    /**
     * 获取预算服务接口
     * @return BudgetService实例
     */
    public static BudgetService getBudgetService() {
        return getClient().create(BudgetService.class);
    }

    /**
     * 获取报表服务接口
     * @return ReportService实例
     */
    public static ReportService getReportService() {
        return getClient().create(ReportService.class);
    }

    public static SystemConfigService getSystemConfigService() {
        return getClient().create(SystemConfigService.class);
    }

    public static UserService getUserService() {
        return getClient().create(UserService.class);
    }

    public static CategoryKeywordService getCategoryKeywordService() {
        return getClient().create(CategoryKeywordService.class);
    }

    private static final class MultiFormatDateAdapter extends TypeAdapter<Date> {
        private static final String[] PATTERNS = new String[]{
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSSX",
                "yyyy-MM-dd'T'HH:mm:ssX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd",
                "EEE MMM dd HH:mm:ss zzz yyyy" // 增加对后端返回的 CST 格式日期支持
        };

        @Override
        public void write(JsonWriter out, Date value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            format.setTimeZone(TimeZone.getDefault());
            out.value(format.format(value));
        }

        @Override
        public Date read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            
            if (in.peek() == JsonToken.NUMBER) {
                try {
                    return new Date(in.nextLong());
                } catch (Exception ignored) {
                    return null;
                }
            }

            String value = in.nextString();
            if (value == null) {
                return null;
            }
            value = value.trim();
            if (value.isEmpty()) {
                return null;
            }

            for (String pattern : PATTERNS) {
                try {
                    SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                    format.setLenient(true);
                    if (pattern.contains("X")) {
                        format.setTimeZone(TimeZone.getTimeZone("UTC"));
                    }
                    return format.parse(value);
                } catch (ParseException ignored) {
                }
            }
            // 如果所有格式都失败，尝试使用保底解析
            try {
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(value);
            } catch (ParseException e) {
                Log.e("MultiFormatDateAdapter", "Failed to parse date: " + value);
                return null;
            }
        }
    }
}
