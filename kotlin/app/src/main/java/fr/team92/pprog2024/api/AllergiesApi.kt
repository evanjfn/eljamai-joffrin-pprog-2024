package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.AllergieDto
import fr.team92.pprog2024.api.request.AllergieRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AllergiesApi {
    @GET("allergies")
    suspend fun getAll(): List<AllergieDto>

    @POST("allergies")
    suspend fun create(@Body req: AllergieRequest): AllergieDto

    @PUT("allergies/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: AllergieRequest
    ): AllergieDto

    @DELETE("allergies/{id}")
    suspend fun delete(@Path("id") id: Int)
}