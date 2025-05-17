package fr.team92.pprog2024.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitBuilder {
    private const val BASE_URL = "http://dev.intra.team92.fr:60002/api/v1/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val languesApi: LanguesApi = retrofit.create(LanguesApi::class.java)
    val allergiesApi: AllergiesApi = retrofit.create(AllergiesApi::class.java)
    val modesTransportApi: ModesTransportApi = retrofit.create(ModesTransportApi::class.java)
    val regimesApi: RegimesApi = retrofit.create(RegimesApi::class.java)
    val activitiesApi: ActivitiesApi = retrofit.create(ActivitiesApi::class.java)
    val participantApi: ParticipantApi = retrofit.create(ParticipantApi::class.java)
}