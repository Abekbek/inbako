package com.sembako.inventori.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.sembako.inventori.data.local.converter.Converters;
import com.sembako.inventori.data.local.dao.ProductDao;
import com.sembako.inventori.data.local.dao.TransactionDao;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.data.local.entity.Transaction;


@Database(
    entities = {Product.class, Transaction.class},
    version = 1,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    
    
    

    
    public abstract ProductDao productDao();

    
    public abstract TransactionDao transactionDao();

    
    
    

    
    private static volatile AppDatabase INSTANCE;

    
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "inventori_sembako_db"  
                    )
                    .fallbackToDestructiveMigration()  
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
