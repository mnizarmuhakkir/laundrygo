import 'dart:convert';
import 'package:http/http.dart' as http;

class WeatherInfo {
  final String location;
  final double temperature;
  final String condition;
  final bool isRainy;
  final String icon;
  final String recommendation;

  WeatherInfo({
    required this.location,
    required this.temperature,
    required this.condition,
    required this.isRainy,
    required this.icon,
    required this.recommendation,
  });

  factory WeatherInfo.fallback() {
    return WeatherInfo(
      location: 'Semarang',
      temperature: 31.0,
      condition: 'Cerah',
      isRainy: false,
      icon: '☀️',
      recommendation: '☀️ Hari ini cerah! Waktu yang tepat untuk pesan Cuci + Setrika.',
    );
  }
}

class WeatherService {
  // Koordinat Semarang (UIN Walisongo / Sekitarnya)
  static const String _url =
      'https://api.open-meteo.com/v1/forecast?latitude=-6.9932&longitude=110.4203&current_weather=true';

  static Future<WeatherInfo> fetchWeather() async {
    try {
      final response = await http
          .get(Uri.parse(_url))
          .timeout(const Duration(seconds: 6));

      if (response.statusCode == 200) {
        final data = json.decode(response.body);
        final currentWeather = data['current_weather'];
        final double temp = (currentWeather['temperature'] as num).toDouble();
        final int weatherCode = currentWeather['weathercode'] ?? 0;

        String condition;
        bool isRainy = false;
        String icon;
        String recommendation;

        // Interpretasi WMO Weather Code
        if (weatherCode == 0 || weatherCode == 1) {
          condition = 'Cerah';
          icon = '☀️';
          recommendation =
              '☀️ Hari ini cerah! Waktu yang tepat untuk pesan Cuci + Setrika.';
        } else if (weatherCode == 2 || weatherCode == 3) {
          condition = 'Cerah Berawan';
          icon = '⛅';
          recommendation =
              '⛅ Cuaca berawan. Laundry Anda tetap aman & rapi bersama LaundryGo.';
        } else if (weatherCode >= 51 && weatherCode <= 67 ||
            weatherCode >= 80 && weatherCode <= 82 ||
            weatherCode >= 95) {
          condition = 'Hujan';
          isRainy = true;
          icon = '🌧️';
          recommendation =
              '🌧️ Hari ini hujan! Gunakan layanan Express agar pakaian cepat kering.';
        } else {
          condition = 'Mendung';
          icon = '☁️';
          recommendation =
              '☁️ Cuaca mendung. Cucian Anda dijamin wangi dan higienis.';
        }

        return WeatherInfo(
          location: 'Semarang',
          temperature: temp,
          condition: condition,
          isRainy: isRainy,
          icon: icon,
          recommendation: recommendation,
        );
      } else {
        return WeatherInfo.fallback();
      }
    } catch (e) {
      // Jika offline atau gagal request, gunakan data fallback ramah pengguna
      return WeatherInfo.fallback();
    }
  }
}
