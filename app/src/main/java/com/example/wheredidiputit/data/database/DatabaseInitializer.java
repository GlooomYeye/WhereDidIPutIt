package com.example.wheredidiputit.data.database;

import android.content.Context;
import android.util.Log;

import com.example.wheredidiputit.data.entity.Location;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class DatabaseInitializer {
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void initializeDatabase(Context context) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(context);
            ensureDefaultLocationExists(db);
        });
    }

    private static void ensureDefaultLocationExists(AppDatabase db) {
        try {
            int count = db.locationDao().countLocations();
            if (count == 0) {
                Location defaultLocation = new Location(
                        "Что-то где-то", "Корневое место для хранения вещей", null,null
                );
                db.locationDao().insert(defaultLocation);
            }
        } catch (Exception e) {
            Log.e("DatabaseInitializer", "Error ensuring default location exists", e);
        }
    }

    public static void clearAllData(Context context) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(context);
            try {
                db.clearAllTables();
                ensureDefaultLocationExists(db);
            } catch (Exception e) {
                Log.e("DatabaseInitializer", "Error clearing database", e);
            }
        });
    }
}

