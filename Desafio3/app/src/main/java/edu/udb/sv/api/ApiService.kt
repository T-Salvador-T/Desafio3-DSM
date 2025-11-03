package edu.udb.sv.api

import edu.udb.sv.model.Resource
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {
    @GET("recuros")
    suspend fun getResources(): List<Resource>

    @GET("recuros/{id}")
    suspend fun getResourceById(@Path("id") id: String): Resource

    @POST("recuros")
    suspend fun createResource(@Body resource: Resource): Resource

    @PUT("recuros/{id}")
    suspend fun updateResource(@Path("id") id: String, @Body resource: Resource): Resource

    @DELETE("recuros/{id}")
    suspend fun deleteResource(@Path("id") id: String): Resource

    @GET("recuros")
    suspend fun searchResources(@Query("titulo") query: String): List<Resource>
}

object RetrofitClient {
    private const val BASE_URL = "https://68363a32664e72d28e40343a.mockapi.io/API/v1/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}