package com.example.greenfinance.common.event;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;

import java.util.List;

/**
 * OCR 识别结果通信总线
 * 用于在 FloatingCaptureService 与 OcrLoadingActivity 之间传递解析后的账单数据
 */
public final class OcrResultBus {
    private static final OcrResultBus INSTANCE = new OcrResultBus();

    private final MutableLiveData<List<Bill>> result = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private OcrResultBus() {}

    public static LiveData<List<Bill>> result() {
        return INSTANCE.result;
    }

    public static LiveData<String> error() {
        return INSTANCE.error;
    }

    public static void postResult(List<Bill> bills) {
        // 先清除错误状态，确保只有一种状态
        INSTANCE.error.postValue(null);
        INSTANCE.result.postValue(bills);
    }

    public static void postError(String msg) {
        // 先清除结果状态，确保只有一种状态
        INSTANCE.result.postValue(null);
        INSTANCE.error.postValue(msg);
    }
    
    public static void clear() {
        // 使用 setValue 在主线程同步清理
        // 如果不在主线程，使用 postValue
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            INSTANCE.result.setValue(null);
            INSTANCE.error.setValue(null);
        } else {
            INSTANCE.result.postValue(null);
            INSTANCE.error.postValue(null);
        }
    }
}
