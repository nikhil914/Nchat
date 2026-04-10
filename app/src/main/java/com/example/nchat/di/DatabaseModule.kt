package com.example.nchat.di

import android.content.Context
import androidx.room.Room
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.dao.MessageDao
import com.example.nchat.data.local.dao.UserDao
import com.example.nchat.data.local.db.NchatDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NchatDatabase {
        return Room.databaseBuilder(
            context,
            NchatDatabase::class.java,
            NchatDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideMessageDao(database: NchatDatabase): MessageDao {
        return database.messageDao()
    }

    @Provides
    fun provideContactDao(database: NchatDatabase): ContactDao {
        return database.contactDao()
    }

    @Provides
    fun provideUserDao(database: NchatDatabase): UserDao {
        return database.userDao()
    }
}
