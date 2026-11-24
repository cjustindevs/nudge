package com.example.nudgev1.weather

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nudgev1.BuildConfig
import com.example.nudgev1.data.ClassSchedule
import com.example.nudgev1.meetsOn
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

data class HourSlot(val time: Long, val temp: Int, val icon: String, val pop: Int, val rainy: Boolean)

private const val SLOT_MS = 3 * 60 * 60_000L

fun rainDuringClass(
    slots: List<HourSlot>,
    classes: List<ClassSchedule>,
    today: LocalDate,
    zone: ZoneId
): Pair<HourSlot, ClassSchedule>? {
    val todays = classes.filter { it.meetsOn(today.dayOfWeek) }.sortedBy { it.startMinutes }
    for (c in todays) {
        val start = today.atStartOfDay(zone).plusMinutes(c.startMinutes.toLong()).toInstant().toEpochMilli()
        val end = today.atStartOfDay(zone).plusMinutes(c.endMinutes.toLong()).toInstant().toEpochMilli()
        val hit = slots.firstOrNull { it.rainy && it.time < end && it.time + SLOT_MS > start }
        if (hit != null) return hit to c
    }
    return null
}

data class DaySlot(val date: LocalDate, val min: Int, val max: Int, val icon: String, val pop: Int)

fun weatherEmoji(icon: String): String {
    val night = icon.endsWith("n")
    return when (icon.take(2)) {
        "01" -> if (night) "🌙" else "☀️"
        "02" -> if (night) "☁️" else "⛅"
        "03", "04" -> "☁️"
        "09" -> "🌧️"
        "10" -> if (night) "🌧️" else "🌦️"
        "11" -> "⛈️"
        "13" -> "❄️"
        "50" -> "🌫️"
        else -> "🌤️"
    }
}

fun isRainy(conditionId: Int?, pop: Int): Boolean =
    (conditionId != null && conditionId in 200..599) || pop >= 50

data class WeatherUiState(
    val city: String = "",
    val temp: Int? = null,
    val feelsLike: Int? = null,
    val condition: String = "",
    val humidity: Int? = null,
    val windKmh: Int? = null,
    val icon: String = "02d",
    val hourly: List<HourSlot> = emptyList(),
    val daily: List<DaySlot> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val missingKey: Boolean = false,
    val updatedAt: Long? = null
) {
    val hasData: Boolean get() = temp != null
    val nextRain: HourSlot? get() = hourly.firstOrNull { it.rainy }
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val apiKey = BuildConfig.OPENWEATHER_API_KEY

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun fetchWeatherForCity(cityName: String, force: Boolean = false) {
        val city = cityName.trim()
        if (city.isBlank()) return
        if (apiKey.isBlank()) {
            _uiState.value = WeatherUiState(city = city, missingKey = true)
            return
        }
        val current = _uiState.value
        val fresh = current.updatedAt != null && System.currentTimeMillis() - current.updatedAt < 10 * 60_000L
        if (!force && current.city.equals(city, ignoreCase = true) && (current.isLoading || (fresh && current.hasData))) return

        _uiState.value = current.copy(city = city, isLoading = true, error = null, missingKey = false)
        viewModelScope.launch {
            try {
                val nowCall = async { WeatherApi.service.getWeatherByCity(city, apiKey) }
                val forecastCall = async { WeatherApi.service.getForecastByCity(city, apiKey) }
                val now = nowCall.await()
                val forecast = forecastCall.await()
                val zone = ZoneId.systemDefault()

                val slots = forecast.list.map { item ->
                    val pop = ((item.pop ?: 0.0) * 100).roundToInt()
                    val cond = item.weather.firstOrNull()
                    HourSlot(
                        time = item.dt * 1000,
                        temp = item.main.temp.roundToInt(),
                        icon = cond?.icon ?: "02d",
                        pop = pop,
                        rainy = isRainy(cond?.id, pop)
                    )
                }
                val today = LocalDate.now(zone)
                val daily = slots.groupBy { Instant.ofEpochMilli(it.time).atZone(zone).toLocalDate() }
                    .filterKeys { !it.isBefore(today) }
                    .toSortedMap()
                    .map { (date, daySlots) ->
                        val noon = daySlots.minBy { kotlin.math.abs(Instant.ofEpochMilli(it.time).atZone(zone).hour - 12) }
                        DaySlot(
                            date = date,
                            min = daySlots.minOf { it.temp },
                            max = daySlots.maxOf { it.temp },
                            icon = noon.icon,
                            pop = daySlots.maxOf { it.pop }
                        )
                    }
                    .take(5)

                val cond = now.weather.firstOrNull()
                _uiState.value = WeatherUiState(
                    city = now.name.ifBlank { city },
                    temp = now.main.temp.roundToInt(),
                    feelsLike = now.main.feels_like.roundToInt(),
                    condition = cond?.description?.replaceFirstChar { it.uppercase() } ?: "Clear",
                    humidity = now.main.humidity,
                    windKmh = (now.wind.speed * 3.6).roundToInt(),
                    icon = cond?.icon ?: "02d",
                    hourly = slots.filter { it.time + 3 * 60 * 60_000L > System.currentTimeMillis() }.take(8),
                    daily = daily,
                    isLoading = false,
                    updatedAt = System.currentTimeMillis()
                )
            } catch (e: HttpException) {
                val msg = when (e.code()) {
                    401 -> "Your OpenWeather key isn't working yet. New keys can take up to an hour to activate."
                    404 -> "We couldn't find \"$city\". Try a nearby city name in Me → Edit name & city."
                    else -> "The weather service had a problem (${e.code()}). Try again in a bit."
                }
                _uiState.value = _uiState.value.copy(isLoading = false, error = msg)
            } catch (_: IOException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "No internet connection. Check your data or Wi-Fi.")
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Something went wrong while loading the weather.")
            }
        }
    }
}
