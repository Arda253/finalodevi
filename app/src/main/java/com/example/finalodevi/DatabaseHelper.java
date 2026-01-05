package com.example.finalodevi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {


    public DatabaseHelper(Context context) {
        super(context, "StokProDB", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE stores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "city TEXT, " +
                "district TEXT, " +
                "reg_no TEXT UNIQUE)");


        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "store_id INTEGER, " +
                "name TEXT, " +
                "quantity INTEGER, " +
                "price REAL, " +
                "total_value REAL, " +  // <-- YENİ SÜTUN
                "created_date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS stores");
        db.execSQL("DROP TABLE IF EXISTS products");
        onCreate(db);
    }



    public boolean registerStore(String name, String city, String district, String regNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("city", city);
        values.put("district", district);
        values.put("reg_no", regNo);

        long result = db.insert("stores", null, values);
        return result != -1;
    }

    public int loginStore(String regNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM stores WHERE reg_no=?", new String[]{regNo});

        int storeId = -1;
        if (cursor.moveToFirst()) {
            storeId = cursor.getInt(0);
        }
        cursor.close();
        return storeId;
    }

    public String getStoreName(int storeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM stores WHERE id=?", new String[]{String.valueOf(storeId)});
        String name = "";
        if(cursor.moveToFirst()){
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }



    public void addProduct(int storeId, String name, int quantity, double price) {
        SQLiteDatabase db = this.getWritableDatabase();

        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());


        double totalValue = quantity * price;

        ContentValues values = new ContentValues();
        values.put("store_id", storeId);
        values.put("name", name);
        values.put("quantity", quantity);
        values.put("price", price);
        values.put("total_value", totalValue);
        values.put("created_date", currentDate);

        db.insert("products", null, values);
    }

    public ArrayList<Product> getProductsByStore(int storeId) {
        ArrayList<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM products WHERE store_id=?", new String[]{String.valueOf(storeId)});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(2);
                int quantity = cursor.getInt(3);
                double price = cursor.getDouble(4);
                String date = cursor.getString(6);

                list.add(new Product(id, name, quantity, price, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("products", "id=?", new String[]{String.valueOf(id)});
    }

    public void updateProduct(int id, String name, int quantity, double price) {
        SQLiteDatabase db = this.getWritableDatabase();


        double totalValue = quantity * price;

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("quantity", quantity);
        values.put("price", price);
        values.put("total_value", totalValue);

        db.update("products", values, "id=?", new String[]{String.valueOf(id)});
    }

    public double getTotalValue(int storeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(total_value) FROM products WHERE store_id=?", new String[]{String.valueOf(storeId)});
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }
}