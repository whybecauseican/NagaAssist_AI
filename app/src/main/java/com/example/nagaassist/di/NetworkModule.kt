package com.example.nagaassist.di

import com.example.nagaassist.BuildConfig
import com.example.nagaassist.data.remote.AiService
import com.example.nagaassist.data.remote.NominatimApi
import com.example.nagaassist.data.remote.OsrmApi
import com.example.nagaassist.data.repository.NominatimRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideAiService(): AiService {
        val apiKey = BuildConfig.OPENAI_API_KEY
        if (apiKey.isEmpty()) {
            throw IllegalStateException("OpenAI API key not configured. Please set OPENAI_API_KEY in local.properties")
        }
        return AiService(apiKey)
    }
    
    @Provides
    @Singleton
    fun provideOsrmApi(): OsrmApi {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://router.project-osrm.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        return retrofit.create(OsrmApi::class.java)
    }
    
    @Provides
    @Singleton
    fun provideNominatimApi(): NominatimApi {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                // Nominatim requires User-Agent header
                val request = chain.request().newBuilder()
                    .addHeader("User-Agent", "NagaAssist/1.0")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        return retrofit.create(NominatimApi::class.java)
    }
    
    @Provides
    @Singleton
    fun provideNominatimRepository(
        nominatimApi: NominatimApi
    ): NominatimRepository {
        return NominatimRepository(nominatimApi)
    }
}

