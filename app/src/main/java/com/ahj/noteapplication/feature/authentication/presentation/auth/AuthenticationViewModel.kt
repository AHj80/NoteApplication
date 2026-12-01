package com.ahj.noteapplication.feature.authentication.presentation.auth



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahj.noteapplication.feature.authentication.domain.repository.AuthenticationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val repository: AuthenticationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthenticationUiState())
    val uiState: StateFlow<AuthenticationUiState> = _uiState.asStateFlow()

    fun onEvent(event: AuthenticationUiEvent) {
        when (event) {

            is AuthenticationUiEvent.ChangeAuthentication -> {
                _uiState.update { it.copy(changingAuth = event.auth) }
            }

            is AuthenticationUiEvent.ChangeEmail -> {
                _uiState.update { it.copy(stateEmail = event.email) }

            }

            is AuthenticationUiEvent.ChangePass -> {
                _uiState.update { it.copy(statePass = event.pass) }
            }

            is AuthenticationUiEvent.ChangePassConfirm -> {
                _uiState.update { it.copy(statePassConfirm = event.passConfirm) }
            }

            is AuthenticationUiEvent.Transform -> {
                _uiState.update { it.copy(visualTransform = !it.visualTransform) }
            }

            is AuthenticationUiEvent.OnDismiss -> {
                _uiState.update { it.copy(status = AuthenticationStatus.IDELE) }
            }

            is AuthenticationUiEvent.Login -> {
                login()
            }

            is AuthenticationUiEvent.Register -> {
                register()
            }

            is AuthenticationUiEvent.StatusAfterNavigate -> {
                _uiState.update { it.copy(status = AuthenticationStatus.IDELE) }
            }

            else -> {}

        }
    }

    private fun login() {

        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(status = AuthenticationStatus.LOADING, error = null) }
            repository.login(state.stateEmail, state.statePass)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            status = AuthenticationStatus.SUCCESS_LOGIN,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = AuthenticationStatus.ERROR,
                            error = error.message
                        )
                    }

                }
        }

    }

    private fun register() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(status = AuthenticationStatus.LOADING, message = null) }
            repository.register(state.stateEmail, state.statePass)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            status = AuthenticationStatus.SUCCESS_REGISTER,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = AuthenticationStatus.ERROR,
                            error = error.message
                        )
                    }

                }

        }

    }


}