package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

public class DailyExpense {
    @SerializedName(value = "date", alternate = {"day", "statDate"})
    private String date;
    
    // 优先使用 expense 字段，但兼容 amount, out
    @SerializedName(value = "expense", alternate = {"expenseAmount", "out", "amount"})
    private Double expense = 0.0;

    // 增加收入字段，支持 income, in
    @SerializedName(value = "income", alternate = {"incomeAmount", "in"})
    private Double income = 0.0;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    // 兼容旧版本 API，返回 expense 值
    public Double getAmount() {
        return expense;
    }

    // 兼容旧版本 API，设置 expense 值
    public void setAmount(Double amount) {
        this.expense = amount;
    }

    public Double getExpense() {
        return expense != null ? expense : 0.0;
    }

    public void setExpense(Double expense) {
        this.expense = expense;
    }

    public Double getIncome() {
        return income != null ? income : 0.0;
    }

    public void setIncome(Double income) {
        this.income = income;
    }
}
