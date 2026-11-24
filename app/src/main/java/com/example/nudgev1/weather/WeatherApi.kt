package com.example.nudgev1.weather

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherResponse(
    val name: String,
    val main: MainData,
    val weather: List<WeatherCondition>,
    val wind: WindData
)

data class MainData(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int,
    val temp_min: Double? = null,
    val temp_max: Double? = null
)

data class WeatherCondition(val id: Int, val main: String, val description: String, val icon: String)
data class WindData(val speed: Double)

data class ForecastResponse(val list: List<ForecastItem>, val city: ForecastCity?)
data class ForecastItem(val dt: Long, val main: MainData, val weather: List<WeatherCondition>, val pop: Double?)
data class ForecastCity(val name: String?)

interface WeatherApiService {
    @GET("weather")
    suspend fun getWeatherByCity(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherResponse

    @GET("forecast")
    suspend fun getForecastByCity(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): ForecastResponse
}

object WeatherApi {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    val service: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}
