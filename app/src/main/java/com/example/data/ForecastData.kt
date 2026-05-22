package com.example.data

data class HourlyForecast(
    val hour: String, // e.g., "12 PM"
    val condition: String, // e.g., "Sunny"
    val rainProb: String, // e.g., "10%"
    val temp: String // e.g., "19°C"
)

data class ForecastData(
    val locationName: String,
    val date: String,
    val conditions: String, // e.g., "EPIC CONDITIONS", "GOOD", "FAIR", "POOR"
    val waveHeight: String, // e.g., "1.2-1.8m"
    val period: String, // e.g., "12s"
    val wind: String, // e.g., "8kt"
    val windDirectionText: String, // e.g., "Offshore"
    val windDirectionDeg: String, // e.g., "NE"
    val waterTemp: String, // e.g., "18°C"
    val wetsuitThickness: String, // e.g., "3/2mm Suit"
    val lowTideHeight: String, // e.g., "0.1M"
    val lowTideTime: String, // e.g., "08:42"
    val highTideHeight: String, // e.g., "1.3M"
    val highTideTime: String, // e.g., "15:10"
    val daylightHours: String, // e.g., "13h 42m of total light"
    val sunrise: String, // e.g., "06:12"
    val sunset: String, // e.g., "19:54"
    val moonPhase: String, // e.g., "Crescente"
    val moonset: String, // e.g., "03:15"
    val moonIllumination: String, // e.g., "1.7%"
    val uvIndex: Int, // e.g., 7
    val uvIndexCategory: String, // e.g., "High"
    val humidity: String, // e.g., "62%"
    val visibility: String, // e.g., "16 km"
    val pressure: String, // e.g., "1014 hPa"
    val hourlyForecast: List<HourlyForecast>,
    val localKnowledge: String // Local forecast analysis notes page
)
