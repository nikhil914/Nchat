package com.example.nchat.di

import com.example.nchat.data.repository.AuthRepositoryImpl
import com.example.nchat.data.repository.ContactRepositoryImpl
import com.example.nchat.data.repository.DemoAuthRepositoryImpl
import com.example.nchat.data.repository.DemoMessageRepositoryImpl
import com.example.nchat.data.repository.MessageRepositoryImpl
import com.example.nchat.domain.repository.AuthRepository
import com.example.nchat.domain.repository.ContactRepository
import com.example.nchat.domain.repository.MessageRepository
import com.example.nchat.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository bindings — switches between Demo and Production implementations
 * based on [Constants.DEMO_MODE].
 *
 * DEMO_MODE = true  → offline mock data, no server needed
 * DEMO_MODE = false → real server (REST API + XMPP)
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        demoImpl: DemoAuthRepositoryImpl,
        realImpl: AuthRepositoryImpl
    ): AuthRepository {
        return if (Constants.DEMO_MODE) demoImpl else realImpl
    }

    @Provides
    @Singleton
    fun provideMessageRepository(
        demoImpl: DemoMessageRepositoryImpl,
        realImpl: MessageRepositoryImpl
    ): MessageRepository {
        return if (Constants.DEMO_MODE) demoImpl else realImpl
    }

    @Provides
    @Singleton
    fun provideContactRepository(
        impl: ContactRepositoryImpl
    ): ContactRepository {
        return impl
    }
}

