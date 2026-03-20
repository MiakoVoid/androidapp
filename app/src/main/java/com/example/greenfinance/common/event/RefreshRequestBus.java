package com.example.greenfinance.common.event;

import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public final class RefreshRequestBus {
    private static final RefreshRequestBus INSTANCE = new RefreshRequestBus();

    private final MutableLiveData<RefreshRequest> request = new MutableLiveData<>(null);

    private RefreshRequestBus() {
    }

    public static LiveData<RefreshRequest> request() {
        return INSTANCE.request;
    }

    public static void requestBills(String source) {
        INSTANCE.request.postValue(new RefreshRequest(RefreshRequest.Target.BILLS, source, SystemClock.elapsedRealtime()));
    }
}

