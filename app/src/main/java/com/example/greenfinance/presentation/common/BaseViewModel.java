package com.example.greenfinance.presentation.common;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.remote.response.BaseResponse;

public abstract class BaseViewModel extends AndroidViewModel {

    protected final MutableLiveData<Boolean> _loading = new MutableLiveData<>(false);
    public final LiveData<Boolean> loading = _loading;

    protected final MutableLiveData<String> _error = new MutableLiveData<>(null);
    public final LiveData<String> error = _error;

    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = this::refresh;

    private final Observer<Long> refreshObserver = signal -> {
        if (signal != null && signal > 0) {
            // Debounce refresh signals: cancel any pending refresh and schedule a new one in 100ms
            refreshHandler.removeCallbacks(refreshRunnable);
            refreshHandler.postDelayed(refreshRunnable, 100);
        }
    };

    public BaseViewModel(@NonNull Application application) {
        super(application);
        DataRefreshBus.signal().observeForever(refreshObserver);
    }

    public abstract void refresh();

    protected <T> void handleResponse(BaseResponse<T> response, OnSuccessAction<T> action) {
        _loading.setValue(false);
        if (response != null && response.isSuccess()) {
            _error.setValue(null);
            if (action != null) {
                action.run(response.getData());
            }
        } else {
            String msg = response != null ? response.getMessage() : "网络请求失败，请检查连接";
            _error.setValue(msg);
        }
    }

    protected <T> void observeOnce(LiveData<T> liveData, Observer<T> observer) {
        if (liveData == null || observer == null) {
            return;
        }
        liveData.observeForever(new Observer<T>() {
            @Override
            public void onChanged(T t) {
                observer.onChanged(t);
                liveData.removeObserver(this);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        refreshHandler.removeCallbacks(refreshRunnable);
        DataRefreshBus.signal().removeObserver(refreshObserver);
    }

    public interface OnSuccessAction<T> {
        void run(T data);
    }
}
