package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.Date;
import java.util.List;

/**
 * 预计支出 Repository 接口
 */
public interface ExpectedExpenseRepository {
    
    /**
     * 获取预计支出列表
     */
    LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenses(Integer page, Integer size);

    /**
     * 按月份获取预计支出列表
     */
    LiveData<BaseResponse<List<ExpectedExpense>>> getExpectedExpenseListByMonth(int page, int size, int year, int month);
    
    /**
     * 获取预计支出详情
     */
    LiveData<BaseResponse<ExpectedExpense>> getExpectedExpenseDetail(long id);
    
    /**
     * 创建预计支出
     */
    LiveData<BaseResponse<ExpectedExpense>> createExpectedExpense(ExpectedExpense expectedExpense);
    
    /**
     * 更新预计支出
     */
    LiveData<BaseResponse<ExpectedExpense>> updateExpectedExpense(long id, ExpectedExpense expectedExpense);
    
    /**
     * 删除预计支出
     */
    LiveData<BaseResponse<Object>> deleteExpectedExpense(long id);
    
    /**
     * 确认预计支出，创建实际支出
     */
    LiveData<BaseResponse<Object>> confirmExpectedExpense(long id);

    /**
     * 确认预计支出 (别名)
     */
    LiveData<BaseResponse<Object>> confirm(long id);

    /**
     * 删除预计支出 (别名)
     */
    LiveData<BaseResponse<Object>> delete(long id);
}
