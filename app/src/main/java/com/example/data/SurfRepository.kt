package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SurfRepository(private val context: Context, private val dao: SurfSpotDao) {

    val allSpotsFlow: Flow<List<SurfSpot>> = dao.getAllSpotsFlow()
    val recentSpotsFlow: Flow<List<SurfSpot>> = dao.getRecentSpotsFlow()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun populateInitialSpots() = withContext(Dispatchers.IO) {
        // Prepopulate with spots matching the screenshots
        val initialSpots = listOf(
            SurfSpot(
                id = "huntington_beach",
                name = "Huntington Beach",
                locationName = "Huntington Beach, CA",
                latitude = 33.6595,
                longitude = -117.9988,
                condition = "Good",
                waveHeight = "2-3m",
                wavePeriod = "13s",
                distanceKm = 4.2,
                imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
                isRecent = false,
                isFavorite = false
            ),
            SurfSpot(
                id = "newport_beach",
                name = "Newport Beach",
                locationName = "Newport Beach, CA",
                latitude = 33.6189,
                longitude = -117.9298,
                condition = "Fair",
                waveHeight = "1.5-2m",
                wavePeriod = "11s",
                distanceKm = 8.7,
                imageUrl = "https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=800&q=80",
                isRecent = false,
                isFavorite = false
            ),
            SurfSpot(
                id = "malibu_pier",
                name = "Malibu Pier",
                locationName = "Malibu Point, CA",
                latitude = 34.0375,
                longitude = -118.6791,
                condition = "Epic",
                waveHeight = "1.2-1.8m",
                wavePeriod = "12s",
                distanceKm = 24.5,
                imageUrl = "https://images.unsplash.com/photo-1502680390469-be75c86b636f?auto=format&fit=crop&w=800&q=80",
                isRecent = true,
                isFavorite = false
            ),
            SurfSpot(
                id = "zuma_beach",
                name = "Zuma Beach",
                locationName = "Zuma Beach, CA",
                latitude = 34.0222,
                longitude = -118.8236,
                condition = "Good",
                waveHeight = "2-3ft",
                wavePeriod = "10s",
                distanceKm = 31.2,
                imageUrl = "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=800&q=80",
                isRecent = true,
                isFavorite = false
            ),
            SurfSpot(
                id = "leo_carrillo",
                name = "Leo Carrillo",
                locationName = "Leo Carrillo Beach, CA",
                latitude = 34.0450,
                longitude = -118.9351,
                condition = "Fair",
                waveHeight = "3-4ft",
                wavePeriod = "11s",
                distanceKm = 42.0,
                imageUrl = "https://images.unsplash.com/photo-1471922687909-6a7290fc9aba?auto=format&fit=crop&w=800&q=80",
                isRecent = true,
                isFavorite = false
            )
        )
        dao.insertSpots(initialSpots)
    }

    suspend fun saveSpot(spot: SurfSpot) = withContext(Dispatchers.IO) {
        dao.insertSpot(spot)
    }

    suspend fun markSpotAsRecent(spotId: String) = withContext(Dispatchers.IO) {
        dao.markSpotAsRecent(spotId, System.currentTimeMillis())
    }

    suspend fun getForecast(location: String, date: String): ForecastData {
        return withContext(Dispatchers.IO) {
            val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
            
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
                Log.d("SurfRepository", "Google AI API Key not found or template placeholder. Falling back to local forecast generation engine.")
                return@withContext generateFallbackForecast(location, date)
            }

            var responseBody: String? = null
            var errorOccurred = false
            try {
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
                
                val prompt = """
                    You are a highly advanced coastal oceanographer and marine meteorologist AI engine.
                    Provide a detailed UK English surf and coastal weather forecast for: $location and date: $date.
                    You MUST format your output as a SINGLE VALID JSON OBJECT with the following keys, and nothing else (no backticks, no markdown, no comments, just raw JSON). If you cannot find real data, simulate extremely realistic calculations based on historical coastal characteristics of this area.
                    
                    The response MUST contain EXACTLY these JSON keys:
                    {
                      "locationName": "Full descriptive location name, e.g., 'Malibu Point, CA'",
                      "date": "Specified date, e.g., '$date'",
                      "conditions": "EPIC CONDITIONS" or "GOOD" or "FAIR" or "POOR",
                      "waveHeight": "Wave height string, e.g., '1.2-1.8m'",
                      "period": "Wave period string, e.g., '12s'",
                      "wind": "Wind speed in kt, e.g., '8kt'",
                      "windDirectionText": "Offshore" or "Onshore" or "Crossshore",
                      "windDirectionDeg": "Compass direction, e.g., 'NE'",
                      "waterTemp": "Water temperature in Celsius, e.g., '18°C'",
                      "wetsuitThickness": "Wetsuit thickness indication based on waterTemp, e.g., '3/2mm Suit' (wetsuit standard guide: under 13°C: '5/4mm Hooded', 13-17°C: '4/3mm Suit', 17-21°C: '3/2mm Suit', 21°C+: 'Shorties/Boardshorts/Bikini')",
                      "lowTideHeight": "Low tide water height, e.g., '0.1 m'",
                      "lowTideTime": "Low tide hour, e.g., '08:42'",
                      "highTideHeight": "High tide water height, e.g., '1.3 m'",
                      "highTideTime": "High tide hour, e.g., '15:10'",
                      "daylightHours": "Total light hours description with exact terminology, e.g., '13h 42m of total light'",
                      "sunrise": "Sunrise hour, e.g., '06:12'",
                      "sunset": "Sunset hour, e.g., '19:54'",
                      "moonPhase": "Moon phase translated, e.g., 'Waxing Crescent', 'New Moon', 'Full Moon', 'Waning Gibbous'",
                      "moonset": "Moonset hour, e.g., '03:15'",
                      "moonIllumination": "Moon illumination percentage EXACTLY, e.g. '1.7%'",
                      "uvIndex": Int value (e.g. 7),
                      "uvIndexCategory": e.g., "High", "Low", "Moderate", "Very High",
                      "humidity": "Humidity percentage, e.g. '62%'",
                      "visibility": "Visibility distance, e.g. '16 km'",
                      "pressure": "Pressure, e.g. '1014 hPa'",
                      "hourlyForecast": [
                         {"hour": "12 PM", "condition": "Sunny", "rainProb": "10%", "temp": "19°C"},
                         {"hour": "1 PM", "condition": "Partly Cloudy", "rainProb": "15%", "temp": "20°C"},
                         {"hour": "2 PM", "condition": "Overcast", "rainProb": "20%", "temp": "20°C"},
                         {"hour": "3 PM", "condition": "Rain", "rainProb": "80%", "temp": "18°C"}
                      ],
                      "localKnowledge": "Detailed surf insights about how the break behaves with wind and swell directions."
                    }
                    
                    Keep response in UK English (with UK spelling and terminology preferred), precise and absolutely valid JSON.
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    put("contents", JSONArray().put(
                        JSONObject().put("parts", JSONArray().put(
                            JSONObject().put("text", prompt)
                        ))
                    ))
                    put("generationConfig", JSONObject().apply {
                        put("responseMimeType", "application/json")
                    })
                }

                val request = Request.Builder()
                    .url(endpoint)
                    .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        responseBody = response.body?.string()
                    } else {
                        Log.e("SurfRepository", "Gemini API HTTP Error code ${response.code}")
                        errorOccurred = true
                    }
                }
            } catch (e: Exception) {
                Log.e("SurfRepository", "Exception calling Gemini API: ${e.message}", e)
                errorOccurred = true
            }

            val body = responseBody
            if (errorOccurred || body == null) {
                return@withContext generateFallbackForecast(location, date)
            }

            try {
                val responseJson = JSONObject(body)
                val candidates = responseJson.getJSONArray("candidates")
                val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                val text = parts.getJSONObject(0).getString("text")

                val dataJson = JSONObject(text)
                
                val hourlyList = mutableListOf<HourlyForecast>()
                val hourlyArray = dataJson.optJSONArray("hourlyForecast") ?: JSONArray()
                for (i in 0 until hourlyArray.length()) {
                    val hObj = hourlyArray.getJSONObject(i)
                    hourlyList.add(
                        HourlyForecast(
                            hour = hObj.optString("hour", "${i + 8}:00"),
                            condition = hObj.optString("condition", "Sunny"),
                            rainProb = hObj.optString("rainProb", "0%"),
                            temp = hObj.optString("temp", "21°C")
                        )
                    )
                }

                ForecastData(
                    locationName = dataJson.optString("locationName", location),
                    date = dataJson.optString("date", date),
                    conditions = dataJson.optString("conditions", "GOOD"),
                    waveHeight = dataJson.optString("waveHeight", "1.5m"),
                    period = dataJson.optString("period", "11s"),
                    wind = dataJson.optString("wind", "10kt"),
                    windDirectionText = dataJson.optString("windDirectionText", "Offshore"),
                    windDirectionDeg = dataJson.optString("windDirectionDeg", "WNW"),
                    waterTemp = dataJson.optString("waterTemp", "17°C"),
                    wetsuitThickness = dataJson.optString("wetsuitThickness", "3/2mm Suit"),
                    lowTideHeight = dataJson.optString("lowTideHeight", "0.2 M"),
                    lowTideTime = dataJson.optString("lowTideTime", "08:15"),
                    highTideHeight = dataJson.optString("highTideHeight", "1.4 M"),
                    highTideTime = dataJson.optString("highTideTime", "14:45"),
                    daylightHours = dataJson.optString("daylightHours", "12h 30m of total light"),
                    sunrise = dataJson.optString("sunrise", "06:05"),
                    sunset = dataJson.optString("sunset", "18:40"),
                    moonPhase = dataJson.optString("moonPhase", "Waxing Crescent"),
                    moonset = dataJson.optString("moonset", "04:10"),
                    moonIllumination = dataJson.optString("moonIllumination", "1.7%"),
                    uvIndex = dataJson.optInt("uvIndex", 6),
                    uvIndexCategory = dataJson.optString("uvIndexCategory", "Moderate"),
                    humidity = dataJson.optString("humidity", "55%"),
                    visibility = dataJson.optString("visibility", "10 km"),
                    pressure = dataJson.optString("pressure", "1013 hPa"),
                    hourlyForecast = hourlyList,
                    localKnowledge = dataJson.optString("localKnowledge", "The break is working perfectly today. Clean Southern swell with light offshore wind. Ideal conditions for shortboards and longboards.")
                )
            } catch (e: Exception) {
                Log.e("SurfRepository", "Exception parsing Gemini response: ${e.message}", e)
                generateFallbackForecast(location, date)
            }
        }
    }

    private fun generateFallbackForecast(location: String, date: String): ForecastData {
        // High fidelity simulated dynamic mock generator when API key is missing or internet is off
        val normalized = location.lowercase()
        val isMalibu = normalized.contains("malibu")
        val isHuntington = normalized.contains("huntington")
        val isZuma = normalized.contains("zuma")

        val title = if (isMalibu) "Malibu Point, CA"
                    else if (isHuntington) "Huntington Beach, CA"
                    else if (isZuma) "Zuma Beach, CA"
                    else "$location, CA"

        val condStr = if (isMalibu) "EPIC CONDITIONS"
                      else if (isHuntington) "GOOD"
                      else "FAIR"

        val wave = if (isMalibu) "1.2-1.8m"
                   else if (isHuntington) "2-3m"
                   else "1.5-2.2m"

        val period = if (isMalibu) "12s" else "13s"
        val tempWater = if (isMalibu) "18°C" else "17°C"
        val wetsuit = if (isMalibu) "3/2mm Suit" else "4/3mm Suit"

        val localAdvice = if (isMalibu) {
            "Crowds are currently light but expected to build around high tide. The point is working best for longboards and twins on this swell angle."
        } else if (isHuntington) {
            "Excellent shape at the Pier. Heavy beach break bars are holding beautifully with the secondary ground swell. Best around incoming mid-tide to avoid walling up."
        } else {
            "Slight cross-shore breeze is texturing the corners. Rapid peaks are fast and hollow. Use caution near the rock outcrops on low tide."
        }

        return ForecastData(
            locationName = title,
            date = date,
            conditions = condStr,
            waveHeight = wave,
            period = period,
            wind = "8kt",
            windDirectionText = "Offshore",
            windDirectionDeg = "NE",
            waterTemp = tempWater,
            wetsuitThickness = wetsuit,
            lowTideHeight = "0.1 M",
            lowTideTime = "08:42",
            highTideHeight = "1.3 M",
            highTideTime = "15:10",
            daylightHours = "13h 42m",
            sunrise = "06:12",
            sunset = "19:54",
            moonPhase = "Waning Crescent",
            moonset = "03:15",
            moonIllumination = "1.7%",
            uvIndex = 7,
            uvIndexCategory = "High",
            humidity = "62%",
            visibility = "16 km",
            pressure = "1014 hPa",
            hourlyForecast = listOf(
                HourlyForecast("12 PM", "Sunny", "0%", "19°C"),
                HourlyForecast("1 PM", "Sunny", "5%", "20°C"),
                HourlyForecast("2 PM", "Sunny", "10%", "20°C"),
                HourlyForecast("3 PM", "Partly Cloudy", "15%", "18°C"),
                HourlyForecast("4 PM", "Overcast, Light Rain", "30%", "17°C")
            ),
            localKnowledge = localAdvice
        )
    }
}
