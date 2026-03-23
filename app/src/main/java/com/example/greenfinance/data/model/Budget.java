package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import lombok.Data;

@Data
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

}
