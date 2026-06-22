package com.sembako.inventori.data.local.converter;

import androidx.room.TypeConverter;

import com.sembako.inventori.data.local.entity.TransactionType;


public class Converters {

    
    @TypeConverter
    public static String fromTransactionType(TransactionType type) {
        return type == null ? null : type.name();
    }

    
    @TypeConverter
    public static TransactionType toTransactionType(String value) {
        return value == null ? null : TransactionType.valueOf(value);
    }
}
