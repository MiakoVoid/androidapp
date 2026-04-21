package com.example.greenfinance.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.greenfinance.data.local.dao.BillDao;
import com.example.greenfinance.data.local.dao.ExpectedExpenseDao;
import com.example.greenfinance.data.local.dao.FinancialAdviceDao;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.model.FinancialAdvice;

@Database(entities = {FinancialAdvice.class, Bill.class, ExpectedExpense.class}, version = 7, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    /**
     * 数据库迁移逻辑：从版本 5 迁移到版本 6
     * 处理 Bill 和 ExpectedExpense 实体类新增字段的问题
     */
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // 安全地为 bills 表添加新增字段（如果不存在则添加）
            addColumnIfNotExists(database, "bills", "orderNumber", "TEXT");
            addColumnIfNotExists(database, "bills", "categoryIcon", "TEXT");
            addColumnIfNotExists(database, "bills", "originalAmount", "TEXT");
            addColumnIfNotExists(database, "bills", "refundAmount", "TEXT");

            // 安全地为 expected_expenses 表添加新增字段
            addColumnIfNotExists(database, "expected_expenses", "paymentStatus", "TEXT");
            addColumnIfNotExists(database, "expected_expenses", "categoryName", "TEXT");
            addColumnIfNotExists(database, "expected_expenses", "categoryIcon", "TEXT");
        }
    };

    /**
     * 辅助方法：检查列是否存在，不存在则添加
     */
    private static void addColumnIfNotExists(SupportSQLiteDatabase database, String tableName, String columnName, String columnType) {
        try (android.database.Cursor cursor = database.query("PRAGMA table_info(" + tableName + ")")) {
            boolean exists = false;
            while (cursor.moveToNext()) {
                int nameIndex = cursor.getColumnIndex("name");
                if (nameIndex != -1 && columnName.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                database.execSQL("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnType);
            }
        }
    }

    public abstract FinancialAdviceDao financialAdviceDao();
    public abstract BillDao billDao();
    public abstract ExpectedExpenseDao expectedExpenseDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "greenfinance_db")
                            .addMigrations(MIGRATION_5_6)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
