package com.example.greenfinance.common.event;

public final class RefreshRequest {
    public enum Target {
        BILLS
    }

    private final Target target;
    private final String source;
    private final long ts;

    public RefreshRequest(Target target, String source, long ts) {
        this.target = target;
        this.source = source;
        this.ts = ts;
    }

    public Target getTarget() {
        return target;
    }

    public String getSource() {
        return source;
    }

    public long getTs() {
        return ts;
    }
}

