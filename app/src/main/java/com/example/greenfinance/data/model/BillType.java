package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import lombok.Getter;

/**
 * 账单类型枚举
 * 1 表示支出 (EXPENSE)
 * 2 表示收入 (INCOME)
 */
@Getter
public enum BillType {
    @SerializedName("1")
    EXPENSE(1, "支出"),
    
    @SerializedName("2")
    INCOME(2, "收入");

    private final int value;
    private final String label;

    BillType(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public static BillType fromInt(Integer value) {
        if (value == null) return EXPENSE;
        for (BillType type : BillType.values()) {
            if (type.value == value) {
                return type;
            }
        }
        return EXPENSE;
    }
}
