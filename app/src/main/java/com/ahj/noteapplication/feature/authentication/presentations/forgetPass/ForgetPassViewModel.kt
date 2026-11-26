package com.ahj.noteapplication.feature.authentication.presentations.forgetPass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahj.noteapplication.feature.authentication.domain.repository.AuthenticationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class ForgetPassViewModel @Inject constructor(
    private val repository: AuthenticationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgetPassUiState())
    val uiState: StateFlow<ForgetPassUiState> = _uiState.asStateFlow()
    private var _job: Job? = null


    fun onEvent(onEvent: ForgetPassUiEvent) {
        when (onEvent) {
            is ForgetPassUiEvent.ChangeStateEmail -> {
                _uiState.update { it.copy(stateEmail = onEvent.state) }
            }

            is ForgetPassUiEvent.ChangeStateOtp -> {
                val text = onEvent.state.filter { it.isDigit() }.take(8)
                _uiState.update { it.copy(stateOtp = text) }
            }

            is ForgetPassUiEvent.SendOtp -> sendOtp()

            is ForgetPassUiEvent.VerifyOtp -> verifyOtp()

            is ForgetPassUiEvent.OnDismiss -> _uiState.update { it.copy(dialog = false) }
        }
    }


    private fun sendOtp() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = ForgetPassStatus.LOADING, message = null) }
            repository.forgetPass(_uiState.value.stateEmail)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            status = ForgetPassStatus.EMAIL_SUCCESS,
                            dialog = true,
                            message = "کد تایید با موفقیت ارسال گردید، در صورت نیاز به ویرایش ایمیل و دریافت مجدد کد تا منقضی شدن کد ارسال شده منتظر بمانید",
                            enableOtp = true
                        )
                    }
                    timer()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = ForgetPassStatus.EMAIL_ERROR,
                            dialog = true,
                            message = error.message,
                            enableOtp = false
                        )
                    }
                }
        }
    }


    private fun verifyOtp() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(status = ForgetPassStatus.LOADING, message = null) }

            repository.verifyForgetPassOtp(state.stateEmail, state.stateOtp)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            status = ForgetPassStatus.VERIFY_SUCCESS,
                            message = null
                        )
                    }

                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = ForgetPassStatus.VERIFY_ERROR,
                            dialog = true,
                            message = error.message,
                        )
                    }
                }
        }
    }

    private fun timer() {
        _job?.cancel()
        _job = viewModelScope.launch {
            for (i in 59 downTo 0) {
                delay(1000.milliseconds)
                _uiState.update { it.copy(timer = i) }
            }
            _uiState.update { it.copy(enableOtp = false) }
        }

    }

}