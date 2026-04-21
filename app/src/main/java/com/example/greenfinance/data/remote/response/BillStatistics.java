package com.example.greenfinance.data.remote.response;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 账单统计信息响应模型
 */
@Data
public class BillStatistics {
    /**
     * 今日支出
     */
    private BigDecimal todayExpense;
    
    /**
     * 本月累计收入
     */
    private BigDecimal monthIncome;
    
    /**
     * 本月累计支出
     */
    private BigDecimal monthExpense;
    
    /**
     * 本月预算总额
     */
    private BigDecimal monthBudget;
    
    /**
     * 已使用预算
     */
    private BigDecimal budgetUsed;
    
    /**
     * 平均每日预算
     */
    private BigDecimal dailyBudget;
    
    /**
     * 今日剩余可用预算
     */
    private BigDecimal todayRemaining;
}
