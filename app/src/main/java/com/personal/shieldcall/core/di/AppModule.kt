package com.personal.shieldcall.core.di

import android.content.Context
import androidx.room.Room
import com.personal.shieldcall.data.db.ShieldCallDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShieldCallDatabase {
        return Room.databaseBuilder(
            context,
            ShieldCallDatabase::class.java,
            "shieldcall.db"
        ).build()
    }

    @Provides fun provideBlockedCallDao(db: ShieldCallDatabase) = db.blockedCallDao()
    @Provides fun provideSmsHistoryDao(db: ShieldCallDatabase) = db.smsHistoryDao()
    @Provides fun provideWhitelistDao(db: ShieldCallDatabase) = db.whitelistDao()
    @Provides fun provideBlacklistDao(db: ShieldCallDatabase) = db.blacklistDao()
    @Provides fun provideAppSettingsDao(db: ShieldCallDatabase) = db.appSettingsDao()

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(
        @DefaultDispatcher dispatcher: CoroutineDispatcher
    ): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
}
