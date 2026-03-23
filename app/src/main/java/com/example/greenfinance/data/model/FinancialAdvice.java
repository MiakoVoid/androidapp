package com.example.greenfinance.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import lombok.Data;

@Entity(tableName = "financial_advice")
@Data
public class FinancialAdvice {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    
    private Integer year;
    private Integer month;
    
    @SerializedName("localAdvice")
    private String localAdvice;
    
    @SerializedName("aiAdvice")
    private String aiAdvice;
    
    @SerializedName("totalExpense")
    private String totalExpense;
    
    @SerializedName("topCategory")
    private String topCategory;

    @Ignore
    @SerializedName("categoryExpenseList")
    private List<CategoryExpense> categoryExpenseList;

    @Ignore
    @SerializedName("dailyTrendList")
    private List<DailyExpense> dailyTrendList;

    @Ignore
    @SerializedName("expectedExpenseList")
    private List<ExpectedExpense> expectedExpenseList;


}

