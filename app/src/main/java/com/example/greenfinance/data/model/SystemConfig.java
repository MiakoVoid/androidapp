package com.example.greenfinance.data.model;

import lombok.Data;

@Data
public class SystemConfig {
    private Long id;
    private Long userId;
    private String configKey;
    private String configValue;
    private String remark;
    private String createTime;
    private String updateTime;
}

