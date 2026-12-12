package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Pangkalan data tempatan (SQLite), sama konsep dengan Lab 3.
 * Menyimpan SEMUA input (month, unit, rebate) dan SEMUA output (total, final cost).
 */
public class DataHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricitybill.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILL = "bill";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNIT = "unit";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "final_cost";

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Dipanggil SEKALI sahaja, semasa pangkalan data mula-mula dicipta
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILL + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNIT + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)";
        db.execSQL(sql);
    }

    // Dipanggil bila DATABASE_VERSION dinaikkan (struktur jadual berubah)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL);
        onCreate(db);
    }

    // ---------- CREATE ----------
    public long insertBill(String month, int unit, double total, int rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL, total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);
        return db.insert(TABLE_BILL, null, values);   // pulangkan id baru, atau -1 jika gagal
    }

    // ---------- READ (semua rekod, terbaru di atas) ----------
    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, null, null, null, null, COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    // ---------- READ (satu rekod ikut id) ----------
    public Bill getBill(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Bill bill = null;
        if (c.moveToFirst()) {
            bill = fromCursor(c);
        }
        c.close();
        return bill;
    }

    // ---------- UPDATE ----------
    public int updateBill(long id, String month, int unit, double total, int rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL, total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);
        return db.update(TABLE_BILL, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ---------- DELETE ----------
    public int deleteBill(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BILL, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Tukar baris semasa Cursor kepada objek Bill
    private Bill fromCursor(Cursor c) {
        return new Bill(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                c.getInt(c.getColumnIndexOrThrow(COL_UNIT)),
                c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                c.getInt(c.getColumnIndexOrThrow(COL_REBATE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_FINAL)));
    }
}