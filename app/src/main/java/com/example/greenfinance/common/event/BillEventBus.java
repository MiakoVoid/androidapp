package com.example.greenfinance.common.event;

import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public final class BillEventBus {
    private static final BillEventBus INSTANCE = new BillEventBus();

    private final MutableLiveData<BillChangeEvent> event = new MutableLiveData<>(null);
    private final MutableLiveData<Long> version = new MutableLiveData<>(0L);

    private BillEventBus() {
    }

    public static LiveData<BillChangeEvent> event() {
        return INSTANCE.event;
    }

    public static LiveData<Long> version() {
        return INSTANCE.version;
    }

    public static void post(BillChangeEvent e) {
        INSTANCE.event.postValue(e);
        INSTANCE.version.postValue(SystemClock.elapsedRealtime());
    }
}

