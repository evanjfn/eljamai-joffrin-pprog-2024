package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.dto.ActivityDto
import fr.team92.pprog2024.api.request.CreateActivityRequest
import fr.team92.pprog2024.api.request.UpdateActivityRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ActivitiesApi {
    @GET("activities")
    suspend fun getAll(): List<ActivityDto>

    @POST("activities")
    suspend fun create(@Body req: CreateActivityRequest): ActivityDto

    @PUT("activities/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body req: UpdateActivityRequest
    ): ActivityDto

    @DELETE("activities/{id}")
    suspend fun delete(@Path("id") id: Int)
}