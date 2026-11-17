package com.example.aquacheck.model.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Proveedor Singleton de clientes Retrofit y configuración de red para AquaCheck.
 *
 * Administra la conexión hacia:
 * 1. El backend propio de Spring Boot 3 (`http://10.0.2.2:8080/api/` para emulador, o IP LAN).
 * 2. La API Externa de Meteorología Marítima Open-Meteo.
 */
object RetrofitClient {

    /**
     * URL base del backend Spring Boot.
     * `10.0.2.2` apunta al localhost del equipo anfitrión desde el emulador Android de Google.
     */
    var backendBaseUrl: String = "http://10.0.2.2:8080/api/"

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private var retrofitInstance: Retrofit? = null

    /**
     * Retorna o inicializa la instancia de Retrofit configurada para el backend Spring Boot.
     */
    fun getAquaCheckRetrofit(): Retrofit {
        if (retrofitInstance == null) {
            retrofitInstance = Retrofit.Builder()
                .baseUrl(backendBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofitInstance!!
    }

    /**
     * Servicio de la API de AquaCheck.
     */
    val aquaCheckApi: AquaCheckApiService by lazy {
        getAquaCheckRetrofit().create(AquaCheckApiService::class.java)
    }

    /**
     * Permite reconfigurar dinámicamente la IP base durante la defensa en caso de usar teléfono físico por Wi-Fi.
     */
    fun updateBaseUrl(newBaseUrl: String) {
        val sanitized = if (newBaseUrl.endsWith("/")) newBaseUrl else "$newBaseUrl/"
        backendBaseUrl = sanitized
        retrofitInstance = Retrofit.Builder()
            .baseUrl(sanitized)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
