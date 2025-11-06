package com.ekryvoshey.kitmanlabstest.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.ekryvoshey.kitmanlabstest.data.SportRepository
import com.ekryvoshey.kitmanlabstest.data.SportRepositoryImpl
import com.ekryvoshey.kitmanlabstest.data.remote.SportService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://kitmanlabs.github.io/mobile-tech-challenge/api/"

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "com.ekryvoshey.kitmantest"
)

@Module(includes = [AbstractModule::class])
@InstallIn(SingletonComponent::class)
object HiltModules {

    @Provides
    fun provideRetrofitService(): SportService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SportService::class.java)
    }

    @Provides
    fun provideDataStore(
        @ApplicationContext applicationContext: Context
    ): DataStore<Preferences> {
        return applicationContext.userDataStore
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AbstractModule {

    @Binds
    abstract fun provideSportRepository(
        sportRepositoryImpl: SportRepositoryImpl
    ): SportRepository
}
