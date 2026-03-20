package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.remote.response.BaseResponse;

public interface BudgetRepository {
    LiveData<BaseResponse<Budget>> getBudget(int year, int month);
    LiveData<BaseResponse<Budget>> setBudget(Budget budget);
}
