package com.example.greenfinance.data.local;

import androidx.room.TypeConverter;

import com.example.greenfinance.data.model.BillType;

import java.math.BigDecimal;
import java.util.Date;

public class Converters {
    @TypeConverter
    public static BillType fromInt(Integer value) {
        return value == null ? null : BillType.fromInt(value);
    }

    @TypeConverter
    public static Integer billTypeToInt(BillType type) {
        return type == null ? null : type.getValue();
    }

    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static BigDecimal fromString(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    @TypeConverter
    public static String bigDecimalToString(BigDecimal value) {
        return value == null ? null : value.toString();
    }
}
