package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

public class CategoryExpense {
    @SerializedName(value = "categoryId", alternate = {"id"})
    private Long categoryId;
    @SerializedName(value = "categoryName", alternate = {"name"})
    private String categoryName;
    @SerializedName(value = "amount", alternate = {"expense", "totalExpense", "value", "total"})
    private Double amount;
    @SerializedName(value = "percentage", alternate = {"percent", "ratio"})
    private Double percentage;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}
