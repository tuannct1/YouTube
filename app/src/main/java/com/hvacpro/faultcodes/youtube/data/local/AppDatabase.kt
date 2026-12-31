package com.hvacpro.faultcodes.youtube.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteDriver

@Database(
    entities = [VideoRoomEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase(){
    abstract fun videoDao(): VideoDao

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                INSTANCE ?: Room.databaseBuilder<AppDatabase>(context.applicationContext,"youtube.db")
                    .build().also { INSTANCE = it }
            }
        }
    }
}