package com.example.todoapp.data

import android.content.Context
import androidx.room.*

@TypeConverters(Converters::class)
@Database(
    entities = [SpecialTask::class, DailyChore::class, DailyChoreCompletion::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun specialTaskDao(): SpecialTaskDao
    abstract fun dailyChoreDao(): DailyChoreDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todoapp.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)
}
