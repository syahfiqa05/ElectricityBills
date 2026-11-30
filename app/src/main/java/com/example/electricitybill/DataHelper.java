package com.example.electricitybill;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    // Database name and version.
    private static final String DATABASE_NAME = "electricitybill.db";
    private static final int DATABASE_VERSION = 1;

    // Constructor.
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Runs when the database is first created.
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month INTEGER NOT NULL, " +
                "units INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total_millis INTEGER NOT NULL, " +
                "final_sen INTEGER NOT NULL)";

        db.execSQL(sql);

        Log.d("Database", "Bills table created");
    }

    // Used when the database version increases.
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // No migration is needed for version 1.
    }
}