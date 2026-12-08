package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class WeatherData(
  val location: String = "Semarang",
  val temperature: Double,
  val condition: String,
  val isRainy: Boolean,
  val icon: String,
  val recommendation: String,
)

object WeatherRepository {
  private const val URL_API =
    "https://api.open-meteo.com/v1/forecast?latitude=-6.9932&longitude=110.4203&current_weather=true"

  suspend fun fetchWeather(): WeatherData = withContext(Dispatchers.IO) {
    try {
      val url = URL(URL_API)
      val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5000
        readTimeout = 5000
      }

      if (connection.responseCode == 200) {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val currentWeather = json.getJSONObject("current_weather")
        val temp = currentWeather.getDouble("temperature")
        val code = currentWeather.optInt("weathercode", 0)

        val condition: String
        val isRainy: Boolean
        val icon: String
        val recommendation: String

        if (code in 0..1) {
          condition = "Cerah"
          isRainy = false
          icon = "☀️"
          recommendation = "☀️ Hari ini cerah! Waktu yang tepat untuk pesan Cuci + Setrika."
        } else if (code in 2..3) {
          condition = "Cerah Berawan"
          isRainy = false
          icon = "⛅"
          recommendation = "⛅ Cuaca berawan. Laundry Anda tetap aman & rapi bersama LaundryGo."
        } else if (code in 51..67 || code in 80..82 || code >= 95) {
          condition = "Hujan"
          isRainy = true
          icon = "🌧️"
          recommendation = "🌧️ Hari ini hujan! Gunakan layanan Express agar pakaian cepat kering."
        } else {
          condition = "Mendung"
          isRainy = false
          icon = "☁️"
          recommendation = "☁️ Cuaca mendung. Cucian Anda dijamin wangi dan higienis."
        }

        WeatherData(
          location = "Semarang",
          temperature = temp,
          condition = condition,
          isRainy = isRainy,
          icon = icon,
          recommendation = recommendation,
        )
      } else {
        fallback()
      }
    } catch (_: Exception) {
      fallback()
    }
  }

  fun fallback() = WeatherData(
    location = "Semarang",
    temperature = 31.0,
    condition = "Cerah",
    isRainy = false,
    icon = "☀️",
    recommendation = "☀️ Hari ini cerah! Waktu yang tepat untuk pesan Cuci + Setrika.",
  )
}
