package com.example.greenfinance.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.greenfinance.data.local.dao.BillDao;
import com.example.greenfinance.data.local.dao.ExpectedExpenseDao;
import com.example.greenfinance.data.local.dao.FinancialAdviceDao;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.model.FinancialAdvice;

@Database(entities = {FinancialAdvice.class, Bill.class, ExpectedExpense.class}, version = 5, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract FinancialAdviceDao financialAdviceDao();
    public abstract BillDao billDao();
    public abstract ExpectedExpenseDao expectedExpenseDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "greenfinance_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
