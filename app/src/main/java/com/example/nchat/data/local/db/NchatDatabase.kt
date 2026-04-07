package com.example.nchat.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.dao.MessageDao
import com.example.nchat.data.local.dao.UserDao
import com.example.nchat.data.local.entity.ContactEntity
import com.example.nchat.data.local.entity.MessageEntity
import com.example.nchat.data.local.entity.UserEntity

@Database(
    entities = [
        MessageEntity::class,
        ContactEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NchatDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun contactDao(): ContactDao
    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "nchat_database"
    }
}
