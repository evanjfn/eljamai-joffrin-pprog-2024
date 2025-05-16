package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.LangueDto
import fr.team92.pprog2024.api.request.CreateLangueRequest
import fr.team92.pprog2024.api.request.UpdateLangueRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface LanguesApi {
    @GET("langues")
    suspend fun getAll(): List<LangueDto>

    @POST("langues")
    suspend fun create(@Body req: CreateLangueRequest): LangueDto

    @PUT("langues/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: UpdateLangueRequest
    ): LangueDto

    @DELETE("langues/{id}")
    suspend fun delete(@Path("id") id: Int)
}