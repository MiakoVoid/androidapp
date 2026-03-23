package com.example.greenfinance.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.greenfinance.data.model.FinancialAdvice;

import java.util.List;

@Dao
public interface FinancialAdviceDao {
    @Query("SELECT * FROM financial_advice WHERE year = :year AND month = :month LIMIT 1")
    LiveData<FinancialAdvice> getAdviceByMonth(int year, int month);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAdvice(FinancialAdvice advice);

    @Query("DELETE FROM financial_advice")
    void deleteAll();
}
