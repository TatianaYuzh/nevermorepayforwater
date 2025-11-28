package com.smallangrycoders.nevermorepayforwater;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;

public class DBCities {
    private static final String DATABASE_NAME = "cities.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_NAME = "cities";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_TEMPR = "tempr";
    private static final String COLUMN_LAT = "lat";
    private static final String COLUMN_LON = "lon";
    private static final String COLUMN_FLAG2 = "flag2";
    private static final String COLUMN_SYNCDATE = "syncdate";

    // heat table columns
    private static final String TABLE_HEAT = "heat";
    private static final String COLUMN_HEAT_ID = "hid";
    private static final String COLUMN_HEAT_DATE = "hdate"; // ISO date
    private static final String COLUMN_HEAT_RAD_TEMP = "rad_temp"; // radiator temperature (°C)
    private static final String COLUMN_HEAT_WATER_TEMP = "water_temp"; // source water temperature (°C)
    private static final String COLUMN_HEAT_VOLUME = "volume_l"; // optional daily water volume in liters

    private static final int NUM_COLUMN_ID = 0;
    private static final int NUM_COLUMN_NAME = 1;
    private static final int NUM_COLUMN_TEMPR = 2;
    private static final int NUM_COLUMN_LAT = 3;
    private static final int NUM_COLUMN_LON = 4;
    private static final int NUM_COLUMN_FLAG2 = 5;
    private static final int NUM_COLUMN_SYNCDATE = 6;

    // heat columns index constants
    private static final int NUM_HEAT_ID = 0;
    private static final int NUM_HEAT_DATE = 1;
    private static final int NUM_HEAT_RAD_TEMP = 2;
    private static final int NUM_HEAT_WATER_TEMP = 3;
    private static final int NUM_HEAT_VOLUME = 4;

    private static SQLiteDatabase stcDataBase;

    public DBCities(Context context) {
        OpenHelper mOpenHelper = new OpenHelper(context);
        stcDataBase = mOpenHelper.getWritableDatabase();
    }


    //methods
    public static void insert(String name, String temp, String lat, String lon, int flag, LocalDateTime syncDate) {
        ContentValues cv=new ContentValues();
        cv.put(COLUMN_NAME, name);
        cv.put(COLUMN_TEMPR, temp);
        cv.put(COLUMN_LAT, lat);
        cv.put(COLUMN_LON,lon);
        cv.put(COLUMN_FLAG2, flag);
        cv.put(COLUMN_SYNCDATE, String.valueOf(syncDate));
        stcDataBase.insert(TABLE_NAME, null, cv);
    }

    public int update(StCity stc) {
        ContentValues cv=new ContentValues();
        cv.put(COLUMN_NAME, stc.getName());
        cv.put(COLUMN_TEMPR, stc.getTemp());
        cv.put(COLUMN_LAT, stc.getStrLat());
        cv.put(COLUMN_LON,stc.getStrLon());
        cv.put(COLUMN_FLAG2, stc.getFlagResource());
        cv.put(COLUMN_SYNCDATE,stc.getSyncDate().toString());

        return stcDataBase.update(TABLE_NAME, cv, COLUMN_ID + " = ?",new String[] { String.valueOf(stc.getId())});
    }

    public int deleteCity(long id) {
        return stcDataBase.delete(TABLE_NAME, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteAll() {
        stcDataBase.delete(TABLE_NAME, null, null);
    }

    // Heat table methods
    public long insertHeat(String isoDate, double radiatorTemp, double waterTemp, Double volumeLiters) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_HEAT_DATE, isoDate);
        cv.put(COLUMN_HEAT_RAD_TEMP, radiatorTemp);
        cv.put(COLUMN_HEAT_WATER_TEMP, waterTemp);
        if (volumeLiters != null) cv.put(COLUMN_HEAT_VOLUME, volumeLiters);
        return stcDataBase.insert(TABLE_HEAT, null, cv);
    }

    public int updateHeat(long id, String isoDate, double radiatorTemp, double waterTemp, Double volumeLiters){
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_HEAT_DATE, isoDate);
        cv.put(COLUMN_HEAT_RAD_TEMP, radiatorTemp);
        cv.put(COLUMN_HEAT_WATER_TEMP, waterTemp);
        if (volumeLiters != null) cv.put(COLUMN_HEAT_VOLUME, volumeLiters); else cv.putNull(COLUMN_HEAT_VOLUME);
        return stcDataBase.update(TABLE_HEAT, cv, COLUMN_HEAT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteHeat(long id){
        return stcDataBase.delete(TABLE_HEAT, COLUMN_HEAT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Select heat entries for given month in YYYY-MM format (e.g. 2025-10)
     */
    public ArrayList<com.smallangrycoders.nevermorepayforwater.StHeat> selectHeatByMonth(String yyyyMM){
        ArrayList<com.smallangrycoders.nevermorepayforwater.StHeat> arr = new ArrayList<>();
        Cursor mCursor = stcDataBase.rawQuery("SELECT * FROM " + TABLE_HEAT + " WHERE substr("+COLUMN_HEAT_DATE+",1,7)=? ORDER BY "+COLUMN_HEAT_DATE+" DESC", new String[]{yyyyMM});
        if (mCursor != null && mCursor.moveToFirst()){
            do{
                long id = mCursor.getLong(NUM_HEAT_ID);
                String date = mCursor.getString(NUM_HEAT_DATE);
                double rad = mCursor.getDouble(NUM_HEAT_RAD_TEMP);
                double water = mCursor.getDouble(NUM_HEAT_WATER_TEMP);
                Double vol = null;
                if (!mCursor.isNull(NUM_HEAT_VOLUME)) vol = mCursor.getDouble(NUM_HEAT_VOLUME);
                arr.add(new com.smallangrycoders.nevermorepayforwater.StHeat(id, date, rad, water, vol));
            } while (mCursor.moveToNext());
        }
        if (mCursor != null) mCursor.close();
        return arr;
    }

    public void deleteAllHeat(){
        stcDataBase.delete(TABLE_HEAT, null, null);
    }

    public ArrayList<com.smallangrycoders.nevermorepayforwater.StHeat> selectHeatAll(){
        Cursor mCursor = stcDataBase.query(TABLE_HEAT, null, null, null, null, null, COLUMN_HEAT_DATE + " DESC");
        ArrayList<com.smallangrycoders.nevermorepayforwater.StHeat> arr = new ArrayList<>();
        mCursor.moveToFirst();
        if (!mCursor.isAfterLast()) {
            do {
                long id = mCursor.getLong(NUM_HEAT_ID);
                String date = mCursor.getString(NUM_HEAT_DATE);
                double rad = mCursor.getDouble(NUM_HEAT_RAD_TEMP);
                double water = mCursor.getDouble(NUM_HEAT_WATER_TEMP);
                Double vol = null;
                if (!mCursor.isNull(NUM_HEAT_VOLUME)) vol = mCursor.getDouble(NUM_HEAT_VOLUME);
                arr.add(new com.smallangrycoders.nevermorepayforwater.StHeat(id, date, rad, water, vol));
            } while (mCursor.moveToNext());
        }
        mCursor.close();
        return arr;
    }

    public ArrayList<StCity> selectAll() {
        Cursor mCursor = stcDataBase.query(TABLE_NAME, null, null, null, null, null, null);

        ArrayList<StCity> arr = new ArrayList<StCity>();
        if (mCursor != null && mCursor.moveToFirst()) {
            do {
                long id = mCursor.getLong(NUM_COLUMN_ID);
                String name = mCursor.getString(NUM_COLUMN_NAME);
                String temp = mCursor.getString(NUM_COLUMN_TEMPR);
                String lat = mCursor.getString(NUM_COLUMN_LAT);
                String lon = mCursor.getString(NUM_COLUMN_LON);
                int flag = mCursor.getInt(NUM_COLUMN_FLAG2);
                LocalDateTime syncDate = null;
                if (!Objects.equals(mCursor.getString(NUM_COLUMN_SYNCDATE), "null")) {
                    syncDate = LocalDateTime.parse(mCursor.getString(NUM_COLUMN_SYNCDATE));
                }
                arr.add(new StCity(id,  name,  temp,  lat , lon ,  flag,  syncDate));
            } while (mCursor.moveToNext());
        }
        if (mCursor != null) mCursor.close();
        return arr;
    }
    private class OpenHelper extends SQLiteOpenHelper {

        OpenHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }
        @Override
        public void onCreate(SQLiteDatabase db) {
            String query = "CREATE TABLE " + TABLE_NAME + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME+ " TEXT, " +
                    COLUMN_TEMPR + " TEXT, " +
                    COLUMN_LAT + " TEXT,"+
                    COLUMN_LON + " TEXT,"+
                    COLUMN_FLAG2 + " INT,"+
            COLUMN_SYNCDATE+" TEXT);";
            db.execSQL(query);

        // create heat table
        String heatQuery = "CREATE TABLE " + TABLE_HEAT + " (" +
            COLUMN_HEAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_HEAT_DATE + " TEXT, " +
            COLUMN_HEAT_RAD_TEMP + " REAL, " +
            COLUMN_HEAT_WATER_TEMP + " REAL, " +
            COLUMN_HEAT_VOLUME + " REAL" +
            ");";
        db.execSQL(heatQuery);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // If upgrading from version 1 -> 2, only add the heat table to avoid losing existing city data.
            if (oldVersion < 2) {
                String heatQuery = "CREATE TABLE IF NOT EXISTS " + TABLE_HEAT + " (" +
                        COLUMN_HEAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_HEAT_DATE + " TEXT, " +
                        COLUMN_HEAT_RAD_TEMP + " REAL, " +
                        COLUMN_HEAT_WATER_TEMP + " REAL, " +
                        COLUMN_HEAT_VOLUME + " REAL" +
                        ");";
                db.execSQL(heatQuery);
            }
        }
    }

}

