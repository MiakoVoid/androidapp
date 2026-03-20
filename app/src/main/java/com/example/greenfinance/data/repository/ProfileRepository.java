package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

public interface ProfileRepository {
    boolean isAiEnabled();
    void setAiEnabled(boolean enabled);

    boolean isAutoCreateCategoryEnabled();
    void setAutoCreateCategoryEnabled(boolean enabled);

    int getFirstDayOfMonth();
    void setFirstDayOfMonth(int day);

    int getWeekStartDay();
    void setWeekStartDay(int day);

    String getNickname();
    void setNickname(String nickname);

    boolean hasAiKey();
    void saveAiKey(String key);
}
