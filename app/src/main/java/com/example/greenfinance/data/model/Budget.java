package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class Budget {
    @SerializedName(value = "id", alternate = {"budgetId"})
    private Long id;
    private Long userId;
    @SerializedName(value = "amount", alternate = {"totalBudget"})
    private Double amount;
    @SerializedName(value = "usedAmount")
    private Double usedAmount;
    @SerializedName(value = "remainingAmount")
    private Double remainingAmount;
    @SerializedName(value = "usageRate")
    private Double usageRate;
    private Integer year;
    private Integer month;

    public Budget() {}

    public Budget(Long id, Long userId, Double amount, Integer year, Integer month) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.year = year;
        this.month = month;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getUsedAmount() {
        return usedAmount;
    }

    public void setUsedAmount(Double usedAmount) {
        this.usedAmount = usedAmount;
    }

    public Double getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(Double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public Double getUsageRate() {
        return usageRate;
    }

    public void setUsageRate(Double usageRate) {
        this.usageRate = usageRate;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }
}
