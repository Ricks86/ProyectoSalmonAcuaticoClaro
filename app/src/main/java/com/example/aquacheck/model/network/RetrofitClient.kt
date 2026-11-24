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
     * Apunta a la IP LAN del equipo anfitrión para pruebas en red Wi-Fi desde teléfono físico
     * (configurable en tiempo de ejecución vía [updateBaseUrl]).
     */
    var backendBaseUrl: String = "http://192.168.1.26:8080/api/"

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

    private var apiServiceInstance: AquaCheckApiService? = null

    /**
     * Servicio de la API de AquaCheck. Se actualiza automáticamente si cambia [backendBaseUrl].
     */
    val aquaCheckApi: AquaCheckApiService
        get() {
            if (apiServiceInstance == null) {
                apiServiceInstance = getAquaCheckRetrofit().create(AquaCheckApiService::class.java)
            }
            return apiServiceInstance!!
        }

    /**
     * Normaliza una IP o URL ingresada por el usuario (ej. `192.168.43.100`)
     * al formato completo `http://<ip>:8080/api/`.
     */
    fun normalizeBackendUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return backendBaseUrl
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        val withoutTrailing = withScheme.trimEnd('/')
        val withPort = if (withoutTrailing.substringAfter("://").contains(":")) {
            withoutTrailing
        } else {
            "$withoutTrailing:8080"
        }
        return if (withPort.endsWith("/api")) "$withPort/" else "$withPort/api/"
    }

    /**
     * Permite reconfigurar dinámicamente la IP base durante la defensa en caso de usar teléfono físico por Wi-Fi.
     */
    fun updateBaseUrl(newBaseUrl: String) {
        val sanitized = normalizeBackendUrl(newBaseUrl)
        backendBaseUrl = sanitized
        retrofitInstance = Retrofit.Builder()
            .baseUrl(sanitized)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiServiceInstance = retrofitInstance!!.create(AquaCheckApiService::class.java)
    }
}
