package com.example.greenfinance.common.event;

import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public final class DataRefreshBus {
    private static final DataRefreshBus INSTANCE = new DataRefreshBus();

    private final MutableLiveData<Long> signal = new MutableLiveData<>(0L);

    private DataRefreshBus() {
    }

    public static LiveData<Long> signal() {
        return INSTANCE.signal;
    }

    public static void notifyChanged() {
        INSTANCE.signal.postValue(SystemClock.elapsedRealtime());
    }
}

