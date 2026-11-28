package com.nexus.core.database.di

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.nexus.core.database.datastore.DataStoreAppPreferencesRepository
import com.nexus.core.database.datastore.NexusDataStoreKeys
import com.nexus.core.database.preferences.NexusSharedPreferences
import com.nexus.core.database.preferences.SharedPrefsUserProfileRepository
import com.nexus.core.database.repository.PersistentNexusOverviewRepository
import com.nexus.core.database.room.NexusDatabase
import com.nexus.core.database.room.PairedDeviceDao
import com.nexus.core.database.room.RoomPairedDeviceRepository
import com.nexus.core.domain.repository.AppPreferencesRepository
import com.nexus.core.domain.repository.NexusOverviewRepository
import com.nexus.core.domain.repository.PairedDeviceRepository
import com.nexus.core.domain.repository.UserProfilePreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseProvidersModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences = context.getSharedPreferences(
        NexusSharedPreferences.PREFS_FILE_NAME,
        Context.MODE_PRIVATE
    )

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = {
            context.preferencesDataStoreFile(NexusDataStoreKeys.DATASTORE_FILE_NAME)
        }
    )

    @Provides
    @Singleton
    fun provideNexusDatabase(
        @ApplicationContext context: Context
    ): NexusDatabase = Room.databaseBuilder(
        context,
        NexusDatabase::class.java,
        NexusDatabase.DATABASE_NAME
    ).build()

    @Provides
    fun providePairedDeviceDao(database: NexusDatabase): PairedDeviceDao =
        database.pairedDeviceDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseBindingsModule {

    @Binds
    @Singleton
    abstract fun bindUserProfilePreferencesRepository(
        impl: SharedPrefsUserProfileRepository
    ): UserProfilePreferencesRepository

    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(
        impl: DataStoreAppPreferencesRepository
    ): AppPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPairedDeviceRepository(
        impl: RoomPairedDeviceRepository
    ): PairedDeviceRepository

    @Binds
    @Singleton
    abstract fun bindNexusOverviewRepository(
        impl: PersistentNexusOverviewRepository
    ): NexusOverviewRepository
}
