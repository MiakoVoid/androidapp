package com.example.greenfinance.data.model;

import java.math.BigDecimal;

public class BillHeader {
    private String dateText; // 例如："10 月 25 日 周三"
    private BigDecimal income; // 该日期的收入总额
    private BigDecimal expense; // 该日期的支出总额

    public BillHeader(String dateText) {
        this.dateText = dateText;
        this.income = BigDecimal.ZERO;
        this.expense = BigDecimal.ZERO;
    }

    public BillHeader(String dateText, BigDecimal income, BigDecimal expense) {
        this.dateText = dateText;
        this.income = income != null ? income : BigDecimal.ZERO;
        this.expense = expense != null ? expense : BigDecimal.ZERO;
    }

    public String getDateText() {
        return dateText;
    }

    public void setDateText(String dateText) {
        this.dateText = dateText;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public void setExpense(BigDecimal expense) {
        this.expense = expense;
    }
}