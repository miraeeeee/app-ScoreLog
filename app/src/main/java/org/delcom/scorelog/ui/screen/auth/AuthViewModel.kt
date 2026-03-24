package org.delcom.scorelog.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.delcom.scorelog.data.model.AuthRequest
import org.delcom.scorelog.data.model.RegisterRequest
import org.delcom.scorelog.data.network.ApiService
import org.delcom.scorelog.data.preferences.UserPreferences
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun isLoggedIn() = prefs.isLoggedIn()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = api.login(AuthRequest(username, password))
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    if (data != null) {
                        prefs.saveAuthToken("Bearer ${data.accessToken}")
                        prefs.saveRefreshToken(data.refreshToken)
                        prefs.saveUserId(data.user.id)
                        prefs.saveName(data.user.name)
                        _uiState.value = AuthUiState(isSuccess = true)
                    } else {
                        _uiState.value = AuthUiState(errorMessage = response.body()?.message ?: "Login gagal")
                    }
                } else {
                    _uiState.value = AuthUiState(errorMessage = "Username atau password salah")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = "Tidak dapat terhubung ke server")
            }
        }
    }

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = api.register(RegisterRequest(name, username, password))
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    if (data != null) {
                        prefs.saveAuthToken("Bearer ${data.accessToken}")
                        prefs.saveRefreshToken(data.refreshToken)
                        prefs.saveUserId(data.user.id)
                        prefs.saveName(data.user.name)
                        _uiState.value = AuthUiState(isSuccess = true)
                    } else {
                        _uiState.value = AuthUiState(errorMessage = "Registrasi gagal")
                    }
                } else {
                    _uiState.value = AuthUiState(errorMessage = "Username sudah digunakan")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = "Tidak dapat terhubung ke server")
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                api.logout(prefs.getAuthToken())
            } catch (_: Exception) {}
            prefs.clearAll()
            onDone()
        }
    }

    fun resetState() { _uiState.value = AuthUiState() }
}
