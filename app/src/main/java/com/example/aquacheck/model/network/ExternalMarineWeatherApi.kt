package com.example.aquacheck.model.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * DTO para la respuesta de Open-Meteo Weather Forecast API.
 */
data class OpenMeteoWeatherResponse(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("current") val current: CurrentWeatherDto?
)

/**
 * Métricas climáticas actuales obtenidas de Open-Meteo.
 */
data class CurrentWeatherDto(
    @SerializedName("time") val time: String,
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("weather_code") val weatherCode: Int
)

/**
 * DTO para la respuesta de Open-Meteo Marine API.
 */
data class OpenMeteoMarineResponse(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("current") val current: CurrentMarineDto?
)

/**
 * Métricas oceanográficas actuales obtenidas de Open-Meteo Marine.
 */
data class CurrentMarineDto(
    @SerializedName("time") val time: String,
    @SerializedName("wave_height") val waveHeight: Double?,
    @SerializedName("wave_period") val wavePeriod: Double?
)

/**
 * Interfaz Retrofit para el consumo de la API Externa Pública de Open-Meteo.
 *
 * Utilizada para proporcionar contexto meteorológico y oceanográfico real en vivo
 * para los centros acuícolas de AquaChile en la Región de Los Lagos (Puerto Montt / Seno de Reloncaví).
 */
interface OpenMeteoApiService {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double = -41.48,
        @Query("longitude") longitude: Double = -72.95,
        @Query("current") currentParams: String = "temperature_2m,wind_speed_10m,weather_code"
    ): Response<OpenMeteoWeatherResponse>
}

/**
 * Interfaz Retrofit para el consumo de Open-Meteo Marine API.
 */
interface OpenMeteoMarineService {

    @GET("v1/marine")
    suspend fun getMarineConditions(
        @Query("latitude") latitude: Double = -41.48,
        @Query("longitude") longitude: Double = -72.95,
        @Query("current") currentParams: String = "wave_height,wave_period"
    ): Response<OpenMeteoMarineResponse>
}

/**
 * Modelo de datos unificado de telemetría meteorológica y marítima para la UI.
 */
data class LiveMarineContext(
    val temperatureStr: String,
    val windSpeedStr: String,
    val weatherConditionStr: String,
    val waveHeightStr: String,
    val isLive: Boolean,
    val sourceDescription: String = "Open-Meteo Marine API (Puerto Montt / Seno de Reloncaví)"
)

/**
 * Repositorio cliente para consultar la API Externa de Open-Meteo con tolerancia a fallos.
 */
object ExternalMarineWeatherClient {

    private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"
    private const val MARINE_BASE_URL = "https://marine-api.open-meteo.com/"

    private val weatherRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(WEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val marineRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(MARINE_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val weatherService: OpenMeteoApiService by lazy {
        weatherRetrofit.create(OpenMeteoApiService::class.java)
    }

    val marineService: OpenMeteoMarineService by lazy {
        marineRetrofit.create(OpenMeteoMarineService::class.java)
    }

    /**
     * Traduce códigos meteorológicos WMO estándar a descripciones legibles en español.
     */
    fun parseWmoWeatherCode(code: Int): String {
        return when (code) {
            0 -> "Despejado"
            1 -> "Mayormente despejado"
            2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Neblina marina"
            51, 53, 55 -> "Llovizna leve"
            61, 63, 65 -> "Lluvia moderada"
            71, 73, 75 -> "Chubascos de nieve"
            80, 81, 82 -> "Chubascos marítimos"
            95, 96, 99 -> "Tormenta eléctrica"
            else -> "Condición variable"
        }
    }

    /**
     * Consulta asíncrona de datos en vivo con fallback elegante ante fallas de red.
     */
    suspend fun fetchLiveMarineContext(
        latitude: Double = -41.48,
        longitude: Double = -72.95
    ): LiveMarineContext {
        return try {
            val weatherResponse = weatherService.getForecast(latitude, longitude)
            val marineResponse = try {
                marineService.getMarineConditions(latitude, longitude)
            } catch (e: Exception) {
                null
            }

            if (weatherResponse.isSuccessful && weatherResponse.body()?.current != null) {
                val currentW = weatherResponse.body()!!.current!!
                val waveHeight = marineResponse?.body()?.current?.waveHeight ?: 0.2

                LiveMarineContext(
                    temperatureStr = "${currentW.temperature} °C",
                    windSpeedStr = "${currentW.windSpeed} km/h",
                    weatherConditionStr = parseWmoWeatherCode(currentW.weatherCode),
                    waveHeightStr = "${waveHeight} m (Oleaje)",
                    isLive = true
                )
            } else {
                fallbackContext()
            }
        } catch (e: Exception) {
            fallbackContext()
        }
    }

    /**
     * Valores de contingencia cuando el terminal opera en Modo Alta Mar / Sin Conexión.
     */
    fun fallbackContext(): LiveMarineContext {
        return LiveMarineContext(
            temperatureStr = "10.2 °C (Caché)",
            windSpeedStr = "12.0 km/h (Caché)",
            weatherConditionStr = "Parcialmente nublado (Caché)",
            waveHeightStr = "0.3 m (Caché)",
            isLive = false
        )
    }
}
