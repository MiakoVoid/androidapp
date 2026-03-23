package com.example.greenfinance.common.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * 安全偏好设置工具类
 * 使用EncryptedSharedPreferences存储敏感信息
 */
public class SecurePreferences {

    private static final String PREF_NAME = "secure_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_AVATAR_URI = "avatar_uri";
    private static final String KEY_AVATAR_LOCAL_PATH = "avatar_local_path";
    private static final String KEY_AVATAR_REMOTE_PATH = "avatar_remote_path";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_CREDENTIALS_TIMESTAMP = "credentials_timestamp";
    private static final long TOKEN_EXPIRED_TIME = 7 * 24 * 60 * 60 * 1000L; // Token和凭据7天过期时间
    
    // Calendar Settings
    private static final String KEY_CALENDAR_WEEK_START = "calendar_week_start";
    private static final String KEY_CALENDAR_SHOW_LUNAR = "calendar_show_lunar";
    private static final String KEY_BILL_MONTH_START_DAY = "bill_month_start_day";
    private static final String KEY_CHECK_BEFORE_BILLING = "check_before_billing";
    
    private static SharedPreferences sharedPreferences;
    private static Context appContext;

    public static void init(Context context) {
        appContext = context.getApplicationContext();
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            Log.e("SecurePreferences", "Error initializing EncryptedSharedPreferences", e);
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }
    
    public static Context getAppContext() {
        return appContext;
    }

    public static void saveToken(String token) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(KEY_TOKEN, token).apply();
        }
    }

    public static String getToken() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_TOKEN, null) : null;
    }

    public static void saveUserInfo(long userId, String username) {
        if (sharedPreferences != null) {
            sharedPreferences.edit()
                    .putLong(KEY_USER_ID, userId)
                    .putString(KEY_USERNAME, username)
                    .apply();
        }
    }

    public static long getUserId() {
        return sharedPreferences != null ? sharedPreferences.getLong(KEY_USER_ID, -1) : -1;
    }

    public static String getUsername() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_USERNAME, null) : null;
    }

    public static void clearCredentials() {
        if (sharedPreferences != null) {
            sharedPreferences.edit()
                    .remove(KEY_TOKEN)
                    .remove(KEY_USER_ID)
                    .remove(KEY_USERNAME)
                    .remove(KEY_PASSWORD)
                    .remove(KEY_CREDENTIALS_TIMESTAMP)
                    .apply();
        }
    }
    
    public static void setRememberMe(boolean remember) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean(KEY_REMEMBER_ME, remember).apply();
        }
    }
    
    public static boolean isRememberMe() {
        return sharedPreferences != null && sharedPreferences.getBoolean(KEY_REMEMBER_ME, false);
    }
    
    public static void saveAvatarUri(String uri) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(KEY_AVATAR_URI, uri).apply();
        }
    }
    
    public static String getAvatarUri() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_AVATAR_URI, null) : null;
    }

    public static void saveAvatarLocalPath(String absolutePath) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(KEY_AVATAR_LOCAL_PATH, absolutePath).apply();
        }
    }

    public static String getAvatarLocalPath() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_AVATAR_LOCAL_PATH, null) : null;
    }

    public static void saveAvatarRemotePath(String remotePath) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(KEY_AVATAR_REMOTE_PATH, remotePath).apply();
        }
    }

    public static String getAvatarRemotePath() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_AVATAR_REMOTE_PATH, null) : null;
    }
    
    public static boolean isTokenExpired() {
        return getToken() == null;
    }
    
    public static void saveCredentials(long userId, String username, String password, String token, boolean rememberMe) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong(KEY_USER_ID, userId);
            editor.putString(KEY_USERNAME, username);
            editor.putString(KEY_PASSWORD, password);
            editor.putString(KEY_TOKEN, token);
            editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
            editor.putLong(KEY_CREDENTIALS_TIMESTAMP, System.currentTimeMillis());
            editor.apply();
        }
    }
    
    public static String getPassword() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_PASSWORD, null) : null;
    }
    
    public static boolean isCredentialsExpired() {
        if (sharedPreferences != null) {
            long timestamp = sharedPreferences.getLong(KEY_CREDENTIALS_TIMESTAMP, 0);
            return (System.currentTimeMillis() - timestamp) > TOKEN_EXPIRED_TIME;
        }
        return true;
    }

    // Calendar Settings Methods
    public static void setWeekStartDay(int day) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(KEY_CALENDAR_WEEK_START, day).apply();
        }
    }

    public static int getWeekStartDay() {
        return sharedPreferences != null ? sharedPreferences.getInt(KEY_CALENDAR_WEEK_START, java.util.Calendar.SUNDAY) : java.util.Calendar.SUNDAY;
    }

    public static void setShowLunar(boolean show) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean(KEY_CALENDAR_SHOW_LUNAR, show).apply();
        }
    }

    public static boolean isShowLunar() {
        return sharedPreferences != null && sharedPreferences.getBoolean(KEY_CALENDAR_SHOW_LUNAR, true);
    }
    
    public static void setBillMonthStartDay(int day) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(KEY_BILL_MONTH_START_DAY, day).apply();
        }
    }
    
    public static int getBillMonthStartDay() {
        return sharedPreferences != null ? sharedPreferences.getInt(KEY_BILL_MONTH_START_DAY, 1) : 1;
    }

    /**
     * 设置记账前是否校验（check配置）
     * @param check 1表示开启校验（跳转确认页），0或其他表示关闭
     */
    public static void setCheckBeforeBilling(String check) {
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(KEY_CHECK_BEFORE_BILLING, check).apply();
        }
    }

    /**
     * 获取记账前是否校验的配置
     * @return 默认返回"1"（开启校验）
     */
    public static String getCheckBeforeBilling() {
        return sharedPreferences != null ? sharedPreferences.getString(KEY_CHECK_BEFORE_BILLING, "1") : "1";
    }
}
