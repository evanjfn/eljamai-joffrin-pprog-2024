package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.RegimeDto
import fr.team92.pprog2024.api.request.CreateRegimeRequest
import fr.team92.pprog2024.api.request.UpdateRegimeRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RegimesApi {
    @GET("regimes")
    suspend fun getAll(): List<RegimeDto>

    @POST("regimes")
    suspend fun create(@Body req: CreateRegimeRequest): RegimeDto

    @PUT("regimes/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: UpdateRegimeRequest
    ): RegimeDto

    @DELETE("regimes/{id}")
    suspend fun delete(@Path("id") id: Int)
}