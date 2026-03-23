package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import lombok.Data;

@Data
public class CategoryExpense {
    @SerializedName(value = "categoryId", alternate = {"id"})
    private Long categoryId;
    @SerializedName(value = "categoryName", alternate = {"name"})
    private String categoryName;
    @SerializedName(value = "amount", alternate = {"expense", "totalExpense", "value", "total"})
    private Double amount;
    @SerializedName(value = "percentage", alternate = {"percent", "ratio"})
    private String percentage;

    /**
     * 获取数值形式的百分比（例如 48.24% 返回 48.24）
     */
    public double getPercentageValue() {
        if (percentage == null || percentage.isEmpty()) {
            return 0.0;
        }
        try {
            String clean = percentage.replace("%", "").trim();
            return Double.parseDouble(clean);
        } catch (Exception e) {
            return 0.0;
        }
    }

}
