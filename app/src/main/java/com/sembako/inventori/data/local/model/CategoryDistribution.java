package com.sembako.inventori.data.local.model;

import androidx.room.ColumnInfo;


public class CategoryDistribution {

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "count")
    public int count;
}
