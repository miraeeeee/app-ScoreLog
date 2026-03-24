package org.delcom.scorelog.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ── Auth ─────────────────────────────────────────────────────────
@Serializable
data class AuthRequest(
    val username: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val username: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refreshToken") val refreshToken: String
)

@Serializable
data class UserResponse(
    val id: String,
    val name: String,
    val username: String
)

@Serializable
data class AuthResponse(
    val user: UserResponse,
    val accessToken: String,
    val refreshToken: String
)

// ── Match ─────────────────────────────────────────────────────────
@Serializable
data class MatchRequest(
    val opponent: String,
    val matchDate: String,   // YYYY-MM-DD
    val ourScore: Int,
    val opponentScore: Int,
    val notes: String? = null
)

@Serializable
data class Match(
    val id: String,
    val userId: String,
    val opponent: String,
    val matchDate: String,
    val ourScore: Int,
    val opponentScore: Int,
    val result: String? = null,  // FIX: nullable karena API kadang tidak mengirim field ini
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String
)

// ── Player Stat ───────────────────────────────────────────────────
@Serializable
data class PlayerStatRequest(
    val playerName: String,
    val points: Int = 0,
    val assists: Int = 0,
    val fouls: Int = 0
)

@Serializable
data class PlayerStat(
    val id: String,
    val matchId: String,
    val playerName: String,
    val points: Int,
    val assists: Int,
    val fouls: Int,
    val createdAt: String,
    val updatedAt: String
)

// ── Generic Response ──────────────────────────────────────────────
@Serializable
data class DataResponse<T>(
    val status: Boolean,
    val message: String,
    val data: T? = null
)