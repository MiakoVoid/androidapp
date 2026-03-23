package com.example.greenfinance.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.greenfinance.data.model.Bill;

import java.util.List;

@Dao
public interface BillDao {
    @Query("SELECT * FROM bills ORDER BY billTime DESC")
    LiveData<List<Bill>> getAllBills();

    @Query("SELECT * FROM bills WHERE billTime BETWEEN :startTime AND :endTime ORDER BY billTime DESC")
    LiveData<List<Bill>> getBillsByTimeRange(long startTime, long endTime);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBills(List<Bill> bills);

    @Query("DELETE FROM bills WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM bills")
    void deleteAll();
}
