package org.delcom.scorelog.ui.screen.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.delcom.scorelog.data.model.Match
import org.delcom.scorelog.data.model.MatchRequest
import org.delcom.scorelog.data.model.PlayerStat
import org.delcom.scorelog.data.model.PlayerStatRequest
import org.delcom.scorelog.data.network.ApiService
import org.delcom.scorelog.data.preferences.UserPreferences
import javax.inject.Inject

data class MatchUiState(
    val isLoading: Boolean = false,
    val matches: List<Match> = emptyList(),
    val selectedMatch: Match? = null,
    val playerStats: List<PlayerStat> = emptyList(),
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchUiState())
    val uiState: StateFlow<MatchUiState> = _uiState

    private fun token() = prefs.getAuthToken()

    // ================= MATCH =================

    fun loadMatches() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = api.getMatches(token())
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        matches = response.body()?.data ?: emptyList()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat data"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun loadMatchDetail(matchId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val matchResponse = api.getMatchById(token(), matchId)
                val statsResponse = api.getStatsByMatch(token(), matchId)

                if (matchResponse.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedMatch = matchResponse.body()?.data,
                        playerStats = statsResponse.body()?.data ?: emptyList()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Pertandingan tidak ditemukan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun createMatch(request: MatchRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = api.createMatch(token(), request)
                if (response.isSuccessful) {
                    loadMatches()
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal menyimpan pertandingan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun updateMatch(matchId: String, request: MatchRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = api.updateMatch(token(), matchId, request)
                if (response.isSuccessful) {
                    loadMatches()
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal mengupdate pertandingan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun deleteMatch(matchId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = api.deleteMatch(token(), matchId)
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal menghapus pertandingan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    // ================= PLAYER STATS =================

    fun createStat(matchId: String, request: PlayerStatRequest) {
        viewModelScope.launch {
            try {
                val response = api.createStat(token(), matchId, request)
                if (response.isSuccessful) {
                    loadMatchDetail(matchId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Gagal menambah statistik"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun updateStat(statId: String, matchId: String, request: PlayerStatRequest) {
        viewModelScope.launch {
            try {
                val response = api.updateStat(token(), statId, request)
                if (response.isSuccessful) {
                    loadMatchDetail(matchId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Gagal mengupdate statistik"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun deleteStat(statId: String, matchId: String) {
        viewModelScope.launch {
            try {
                val response = api.deleteStat(token(), statId)
                if (response.isSuccessful) {
                    loadMatchDetail(matchId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Gagal menghapus statistik"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    // ================= UTIL =================

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    fun resetError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}