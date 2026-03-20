package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.greenfinance.data.repository.ProfileRepository;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class ProfileRepositoryImpl implements ProfileRepository {
    private static ProfileRepositoryImpl instance;
    private final SharedPreferences configPrefs;
    private SharedPreferences encryptedPrefs;

    private ProfileRepositoryImpl(Context context) {
        configPrefs = context.getApplicationContext().getSharedPreferences("app_config", Context.MODE_PRIVATE);
        
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            encryptedPrefs = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    "secret_shared_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            // Fallback (for dev/test only, or handle gracefully)
            encryptedPrefs = configPrefs;
        }
    }

    public static synchronized ProfileRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new ProfileRepositoryImpl(context);
        }
        return instance;
    }

    @Override
    public boolean isAiEnabled() {
        return configPrefs.getBoolean("ai_recognition_enabled", false);
    }

    @Override
    public void setAiEnabled(boolean enabled) {
        configPrefs.edit().putBoolean("ai_recognition_enabled", enabled).apply();
    }

    @Override
    public boolean isAutoCreateCategoryEnabled() {
        return configPrefs.getBoolean("autoCreateCategory", false);
    }

    @Override
    public void setAutoCreateCategoryEnabled(boolean enabled) {
        configPrefs.edit().putBoolean("autoCreateCategory", enabled).apply();
    }

    @Override
    public int getFirstDayOfMonth() {
        return configPrefs.getInt("first_day_of_month", 1);
    }

    @Override
    public void setFirstDayOfMonth(int day) {
        configPrefs.edit().putInt("first_day_of_month", day).apply();
    }

    @Override
    public int getWeekStartDay() {
        return configPrefs.getInt("week_start_day", java.util.Calendar.MONDAY);
    }

    @Override
    public void setWeekStartDay(int day) {
        configPrefs.edit().putInt("week_start_day", day).apply();
    }

    @Override
    public String getNickname() {
        return configPrefs.getString("nickname", "GreenUser");
    }

    @Override
    public void setNickname(String nickname) {
        configPrefs.edit().putString("nickname", nickname).apply();
    }

    @Override
    public boolean hasAiKey() {
        return encryptedPrefs.contains("ai_key");
    }

    @Override
    public void saveAiKey(String key) {
        encryptedPrefs.edit().putString("ai_key", key).apply();
    }
}
