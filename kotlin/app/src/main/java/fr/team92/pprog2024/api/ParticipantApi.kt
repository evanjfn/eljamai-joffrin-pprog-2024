package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.ParticipantDto
import fr.team92.pprog2024.api.request.ParticipantRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ParticipantApi {
    @GET("participants")
    suspend fun getAll(): List<ParticipantDto>

    @POST("participants")
    suspend fun create(@Body req: ParticipantRequest): ParticipantDto

    @PUT("participants/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: ParticipantRequest
    ): ParticipantDto

    @DELETE("participants/{id}")
    suspend fun delete(@Path("id") id: Int)
}