package org.delcom.scorelog.data.network

import org.delcom.scorelog.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<DataResponse<AuthResponse>>

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<DataResponse<AuthResponse>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<DataResponse<AuthResponse>>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<DataResponse<Unit>>

    // ── Matches ───────────────────────────────────────────────────
    @GET("matches")
    suspend fun getMatches(@Header("Authorization") token: String): Response<DataResponse<List<Match>>>

    @GET("matches/{id}")
    suspend fun getMatchById(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DataResponse<Match>>

    @POST("matches")
    suspend fun createMatch(
        @Header("Authorization") token: String,
        @Body request: MatchRequest
    ): Response<DataResponse<Match>>

    @PUT("matches/{id}")
    suspend fun updateMatch(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: MatchRequest
    ): Response<DataResponse<Match>>

    @DELETE("matches/{id}")
    suspend fun deleteMatch(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DataResponse<Unit>>

    // ── Player Stats ──────────────────────────────────────────────
    @GET("matches/{matchId}/stats")
    suspend fun getStatsByMatch(
        @Header("Authorization") token: String,
        @Path("matchId") matchId: String
    ): Response<DataResponse<List<PlayerStat>>>

    @POST("matches/{matchId}/stats")
    suspend fun createStat(
        @Header("Authorization") token: String,
        @Path("matchId") matchId: String,
        @Body request: PlayerStatRequest
    ): Response<DataResponse<PlayerStat>>

    @PUT("stats/{id}")
    suspend fun updateStat(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: PlayerStatRequest
    ): Response<DataResponse<PlayerStat>>

    @DELETE("stats/{id}")
    suspend fun deleteStat(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DataResponse<Unit>>
}
