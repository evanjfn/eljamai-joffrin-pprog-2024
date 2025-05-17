package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.ModeTransportDto
import fr.team92.pprog2024.api.request.ModeTransportRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ModesTransportApi {
    @GET("modesTransport")
    suspend fun getAll(): List<ModeTransportDto>

    @POST("modesTransport")
    suspend fun create(@Body req: ModeTransportRequest): ModeTransportDto

    @PUT("modesTransport/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: ModeTransportRequest
    ): ModeTransportDto

    @DELETE("modesTransport/{id}")
    suspend fun delete(@Path("id") id: Int)
}