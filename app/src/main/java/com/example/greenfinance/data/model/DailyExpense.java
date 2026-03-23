package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import lombok.Data;

@Data
public class DailyExpense {
    @SerializedName(value = "date", alternate = {"day", "statDate"})
    private String date;
    
    // 优先使用 expense 字段，但兼容 amount, out
    @SerializedName(value = "expense", alternate = {"expenseAmount", "out", "amount"})
    private Double expense = 0.0;

    // 增加收入字段，支持 income, in
    @SerializedName(value = "income", alternate = {"incomeAmount", "in"})
    private Double income = 0.0;

}
