package com.example.myapplication.data.api

import com.google.gson.JsonElement
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class PlantIdHealthRequest(
    val images: List<String>,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val similar_images: Boolean = true
)

data class PlantIdHealthResponse(
    val result: PlantIdResult
)

data class PlantIdResult(
    val is_plant: PlantIdIsPlant? = null,
    val is_healthy: PlantIdIsHealthy? = null,
    val disease: PlantIdDiseaseSuggestions? = null,
    val classification: PlantIdClassificationSuggestions? = null
)

data class PlantIdIsPlant(
    val binary: Boolean? = null,
    val probability: Double? = null,
    val threshold: Double? = null
)

data class PlantIdIsHealthy(
    val binary: Boolean? = null,
    val probability: Double? = null,
    val threshold: Double? = null
)

data class PlantIdDiseaseSuggestions(
    val suggestions: List<PlantIdSuggestion>
)

data class PlantIdClassificationSuggestions(
    val suggestions: List<PlantIdSuggestion>
)

data class PlantIdSuggestion(
    val id: String? = null,
    val name: String,
    val probability: Double? = null,
    val details: PlantIdDetails? = null,
    val similar_images: List<PlantIdSimilarImage>? = null
)

data class PlantIdSimilarImage(
    val url: String,
    val license_name: String? = null,
    val license_url: String? = null
)

data class PlantIdDetails(
    val treatment: PlantIdTreatment? = null,
    val description: JsonElement? = null,
    val common_names: List<String>? = null,
    val watering: PlantIdWatering? = null,
    val sunlight: PlantIdSunlight? = null,
    val fertilizing: PlantIdFertilizing? = null,
    val pruning: PlantIdPruning? = null
)

data class PlantIdFertilizing(
    val description: String? = null
)

data class PlantIdPruning(
    val description: String? = null
)

data class PlantIdWatering(
    val max: Int? = null,
    val min: Int? = null,
    val unit: String? = null,
    val description: String? = null
)

data class PlantIdSunlight(
    val description: String? = null
)

data class PlantIdTreatment(
    val biological: List<String>? = null,
    val chemical: List<String>? = null,
    val prevention: List<String>? = null
)

interface PlantIdService {
    @POST("health_assessment")
    suspend fun healthAssessment(
        @Header("Api-Key") apiKey: String,
        @Query("details") details: String = "description,treatment,common_names,watering,sunlight,fertilizing,pruning",
        @Query("language") language: String = "en",
        @Body request: PlantIdHealthRequest
    ): PlantIdHealthResponse

    @POST("identification")
    suspend fun identification(
        @Header("Api-Key") apiKey: String,
        @Query("details") details: String = "description,common_names,watering,sunlight,fertilizing,pruning",
        @Query("language") language: String = "en",
        @Body request: PlantIdHealthRequest
    ): PlantIdHealthResponse
}

object PlantIdApi {
    // Osnovna adresa API-ja za komunikaciju sa serverom
    private const val BASE_URL = "https://api.plant.id/v3/"
    // Jedinstveni ključ za autorizaciju vaših zahtjeva
    private const val API_KEY = "Nuzs0KdOFMWgoExwQTtKJS1HhecU5vZhQQGeUcf5eWx7Xdknj5"

    // Logger koji nam pomaže vidjeti što se šalje i prima tijekom razvoja (u Logcat-u)
    private val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    
    // Konfiguracija HTTP klijenta s postavkama vremena čekanja (timeout)
    private val client = OkHttpClient.Builder()
        .addInterceptor(logger)
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    // Retrofit objekt koji spaja bazni URL i HTTP klijent te pretvara JSON odgovore u Kotlin objekte
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()

    // Servis koji sadrži konkretne metode (identification, healthAssessment) definirane u sučelju
    val service: PlantIdService = retrofit.create(PlantIdService::class.java)

    fun getApiKey() = API_KEY
}
