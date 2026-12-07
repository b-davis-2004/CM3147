package com.example.myapplication.data
import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.entity.UserEntity

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
}
