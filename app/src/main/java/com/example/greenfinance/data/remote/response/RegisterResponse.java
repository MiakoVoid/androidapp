package com.example.greenfinance.data.remote.response;

import lombok.Data;

/**
 * 注册响应类
 */
public class RegisterResponse {
    private long userId;
    private String username;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}