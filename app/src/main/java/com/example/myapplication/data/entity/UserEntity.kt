package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(

    @PrimaryKey
    val username: String,

    val password: String,

    val momsName: String,

    val babysName: String,

    val babyGender: String,

    val dueDate: String
)