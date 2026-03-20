package com.example.greenfinance.common.event;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一刷新调度中心
 * 支持页面级、模块级、组件级三级刷新粒度
 */
public class RefreshManager {
    private static final RefreshManager instance = new RefreshManager();
    
    // 全局/页面级刷新信号
    public static final String SCOPE_GLOBAL = "global";
    // 模块级刷新信号 (如: 账单模块, 预算模块)
    public static final String SCOPE_BILL = "bill";
    public static final String SCOPE_BUDGET = "budget";
    // 组件级刷新信号 (如: 某个特定的卡片)
    public static final String SCOPE_CARD = "card";

    private final Map<String, MutableLiveData<RefreshSignal>> signals = new HashMap<>();

    private RefreshManager() {}

    public static RefreshManager getInstance() {
        return instance;
    }

    public synchronized LiveData<RefreshSignal> getSignal(String scope) {
        if (!signals.containsKey(scope)) {
            signals.put(scope, new MutableLiveData<>());
        }
        return signals.get(scope);
    }

    /**
     * 发送刷新通知
     * @param scope 刷新范围
     */
    public void notifyRefresh(String scope) {
        notifyRefresh(scope, null);
    }

    /**
     * 发送带参数的刷新通知
     * @param scope 刷新范围
     * @param params 刷新参数 (如: 指定ID)
     */
    public void notifyRefresh(String scope, Map<String, Object> params) {
        MutableLiveData<RefreshSignal> signal = signals.get(scope);
        if (signal == null) {
            signal = new MutableLiveData<>();
            signals.put(scope, signal);
        }
        signal.postValue(new RefreshSignal(scope, params));
    }

    public static class RefreshSignal {
        private final String scope;
        private final long timestamp;
        private final Map<String, Object> params;

        public RefreshSignal(String scope, Map<String, Object> params) {
            this.scope = scope;
            this.timestamp = System.currentTimeMillis();
            this.params = params;
        }

        public String getScope() { return scope; }
        public long getTimestamp() { return timestamp; }
        public Map<String, Object> getParams() { return params; }
    }
}
