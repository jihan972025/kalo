package com.kalo.util

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.kalo.model.FoodEntry
import java.util.Calendar

class FoodDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "kalo.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_FOOD_ENTRIES = "food_entries"
        private const val COLUMN_ID = "id"
        private const val COLUMN_FOOD_NAME = "food_name"
        private const val COLUMN_CALORIES = "calories"
        private const val COLUMN_PROTEIN = "protein"
        private const val COLUMN_CARBS = "carbs"
        private const val COLUMN_FAT = "fat"
        private const val COLUMN_TIMESTAMP = "timestamp"
        private const val COLUMN_IMAGE_URI = "image_uri"
        private const val COLUMN_LATITUDE = "latitude"
        private const val COLUMN_LONGITUDE = "longitude"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_FOOD_ENTRIES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FOOD_NAME TEXT NOT NULL,
                $COLUMN_CALORIES INTEGER NOT NULL,
                $COLUMN_PROTEIN INTEGER NOT NULL,
                $COLUMN_CARBS INTEGER NOT NULL,
                $COLUMN_FAT INTEGER NOT NULL,
                $COLUMN_TIMESTAMP INTEGER NOT NULL,
                $COLUMN_IMAGE_URI TEXT,
                $COLUMN_LATITUDE REAL,
                $COLUMN_LONGITUDE REAL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOOD_ENTRIES")
        onCreate(db)
    }

    fun insertFoodEntry(entry: FoodEntry): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FOOD_NAME, entry.foodName)
            put(COLUMN_CALORIES, entry.calories)
            put(COLUMN_PROTEIN, entry.protein)
            put(COLUMN_CARBS, entry.carbs)
            put(COLUMN_FAT, entry.fat)
            put(COLUMN_TIMESTAMP, entry.timestamp)
            put(COLUMN_IMAGE_URI, entry.imageUri)
            entry.latitude?.let { put(COLUMN_LATITUDE, it) }
            entry.longitude?.let { put(COLUMN_LONGITUDE, it) }
        }
        return db.insert(TABLE_FOOD_ENTRIES, null, values)
    }

    fun getTodayEntries(): List<FoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        return getEntriesBetween(startOfDay, System.currentTimeMillis())
    }

    fun getWeekEntries(): List<FoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis

        return getEntriesBetween(startOfWeek, System.currentTimeMillis())
    }

    fun getMonthEntries(): List<FoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        return getEntriesBetween(startOfMonth, System.currentTimeMillis())
    }

    fun getEntriesBetween(startTime: Long, endTime: Long): List<FoodEntry> {
        val entries = mutableListOf<FoodEntry>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_FOOD_ENTRIES,
            null,
            "$COLUMN_TIMESTAMP BETWEEN ? AND ?",
            arrayOf(startTime.toString(), endTime.toString()),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                entries.add(
                    FoodEntry(
                        id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                        foodName = it.getString(it.getColumnIndexOrThrow(COLUMN_FOOD_NAME)),
                        calories = it.getInt(it.getColumnIndexOrThrow(COLUMN_CALORIES)),
                        protein = it.getInt(it.getColumnIndexOrThrow(COLUMN_PROTEIN)),
                        carbs = it.getInt(it.getColumnIndexOrThrow(COLUMN_CARBS)),
                        fat = it.getInt(it.getColumnIndexOrThrow(COLUMN_FAT)),
                        timestamp = it.getLong(it.getColumnIndexOrThrow(COLUMN_TIMESTAMP)),
                        imageUri = it.getString(it.getColumnIndexOrThrow(COLUMN_IMAGE_URI)),
                        latitude = if (it.isNull(it.getColumnIndexOrThrow(COLUMN_LATITUDE))) null
                                  else it.getDouble(it.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                        longitude = if (it.isNull(it.getColumnIndexOrThrow(COLUMN_LONGITUDE))) null
                                   else it.getDouble(it.getColumnIndexOrThrow(COLUMN_LONGITUDE))
                    )
                )
            }
        }

        return entries
    }

    fun getDailyStats(startTime: Long, endTime: Long): DailyStats {
        val entries = getEntriesBetween(startTime, endTime)
        val totalCalories = entries.sumOf { it.calories }
        val totalProtein = entries.sumOf { it.protein }
        val totalCarbs = entries.sumOf { it.carbs }
        val totalFat = entries.sumOf { it.fat }

        return DailyStats(
            totalCalories = totalCalories,
            totalProtein = totalProtein,
            totalCarbs = totalCarbs,
            totalFat = totalFat,
            mealCount = entries.size
        )
    }

    fun getFoodEntryByImagePath(imagePath: String): FoodEntry? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FOOD_ENTRIES,
            null,
            "$COLUMN_IMAGE_URI = ?",
            arrayOf(imagePath),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC",
            "1"
        )

        cursor.use {
            if (it.moveToFirst()) {
                return FoodEntry(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    foodName = it.getString(it.getColumnIndexOrThrow(COLUMN_FOOD_NAME)),
                    calories = it.getInt(it.getColumnIndexOrThrow(COLUMN_CALORIES)),
                    protein = it.getInt(it.getColumnIndexOrThrow(COLUMN_PROTEIN)),
                    carbs = it.getInt(it.getColumnIndexOrThrow(COLUMN_CARBS)),
                    fat = it.getInt(it.getColumnIndexOrThrow(COLUMN_FAT)),
                    timestamp = it.getLong(it.getColumnIndexOrThrow(COLUMN_TIMESTAMP)),
                    imageUri = it.getString(it.getColumnIndexOrThrow(COLUMN_IMAGE_URI)),
                    latitude = if (it.isNull(it.getColumnIndexOrThrow(COLUMN_LATITUDE))) null
                              else it.getDouble(it.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                    longitude = if (it.isNull(it.getColumnIndexOrThrow(COLUMN_LONGITUDE))) null
                               else it.getDouble(it.getColumnIndexOrThrow(COLUMN_LONGITUDE))
                )
            }
        }

        return null
    }
}

data class DailyStats(
    val totalCalories: Int,
    val totalProtein: Int,
    val totalCarbs: Int,
    val totalFat: Int,
    val mealCount: Int
)
