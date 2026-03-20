package com.example.greenfinance.presentation.common.analytics;

import android.util.Log;

public class AnalyticsTracker {
    private static final String TAG = "Analytics";

    public static void trackEvent(String eventName) {
        if (eventName == null || eventName.trim().isEmpty()) {
            return;
        }
        Log.d(TAG, eventName);
    }
}

