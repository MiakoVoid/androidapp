package com.example.greenfinance.presentation.calendar.model;

import java.math.BigDecimal;

public class MonthlySummaryResult {
    private boolean success;
    private int billStartDay;
    private BigDecimal income = BigDecimal.ZERO;
    private BigDecimal expense = BigDecimal.ZERO;
    private BigDecimal balance = BigDecimal.ZERO;
    private String message;
    private java.util.Set<String> billDates = new java.util.HashSet<>();

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getBillStartDay() {
        return billStartDay;
    }

    public void setBillStartDay(int billStartDay) {
        this.billStartDay = billStartDay;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public java.util.Set<String> getBillDates() {
        return billDates;
    }

    public void setBillDates(java.util.Set<String> billDates) {
        this.billDates = billDates;
    }
}

