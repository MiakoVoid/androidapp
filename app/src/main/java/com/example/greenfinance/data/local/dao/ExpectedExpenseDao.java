package com.example.greenfinance.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.greenfinance.data.model.ExpectedExpense;

import java.util.List;

@Dao
public interface ExpectedExpenseDao {
    @Query("SELECT * FROM expected_expenses ORDER BY dueDate ASC")
    LiveData<List<ExpectedExpense>> getAllExpectedExpenses();

    @Query("SELECT * FROM expected_expenses WHERE dueDate BETWEEN :startTime AND :endTime ORDER BY dueDate ASC")
    LiveData<List<ExpectedExpense>> getExpectedExpensesByTimeRange(long startTime, long endTime);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExpectedExpenses(List<ExpectedExpense> expenses);

    @Query("DELETE FROM expected_expenses")
    void deleteAll();
}
