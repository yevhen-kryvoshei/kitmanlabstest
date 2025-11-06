package com.ekryvoshey.kitmanlabstest.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers

interface SportService {

    @Headers("Content-Type: application/json")
    @GET("session.json")
    suspend fun getSession(): Response<SessionRemote>

    @Headers("Content-Type: application/json")
    @GET("athletes.json")
    suspend fun getAthletes(): Response<List<AthleteRemote>>

    @Headers("Content-Type: application/json")
    @GET("squads.json")
    suspend fun getSquads(): Response<List<AthleteRemote>>
}

data class SessionRemote(
    @SerializedName("status") val status: String? = null
)

data class AthleteRemote(
    @SerializedName("id") val id: Int,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("image") val image: AthleteImage,
    @SerializedName("username") val username: String,
    @SerializedName("squad_ids") val squadIds: List<Int>,
)

data class AthleteImage(
    @SerializedName("url") val url: String,
)

data class SquadRemote(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("organisation_id") val organisationId: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
)
