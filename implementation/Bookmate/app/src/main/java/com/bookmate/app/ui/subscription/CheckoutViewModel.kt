package com.bookmate.app.ui.subscription

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookmate.app.R
import com.bookmate.app.domain.model.CodeRequestResult
import com.bookmate.app.domain.model.Plan
import com.bookmate.app.domain.model.RedeemError
import com.bookmate.app.domain.model.RedeemException
import com.bookmate.app.domain.repository.SubscriptionRepository
import com.bookmate.app.util.failureMessageRes
import com.bookmate.app.util.formatDate
import com.bookmate.app.util.isValidRedeemCode
import com.bookmate.app.util.nextEndDate
import com.bookmate.app.util.normalizeRedeemCode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val plan: Plan? = null,
    val newEndText: String = "",
    val code: String = "",
    val isSubmitting: Boolean = false,
    val isRequesting: Boolean = false,
    val completed: Boolean = false,
    @StringRes val infoRes: Int? = null,
    @StringRes val errorRes: Int? = null
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val repository: SubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            val planResult = repository.getPlan()
            val subResult = repository.getMySubscription()
            val plan = planResult.getOrNull()
            if (planResult.isFailure || subResult.isFailure || plan == null) {
                _uiState.update { it.copy(isLoading = false, errorRes = failureMessageRes()) }
                return@launch
            }
            val newEnd = nextEndDate(subResult.getOrNull(), plan.periodDays)
            _uiState.update {
                it.copy(isLoading = false, plan = plan, newEndText = formatDate(newEnd))
            }
        }
    }

    fun onCodeChange(value: String) {
        _uiState.update { it.copy(code = value.take(MAX_CODE_INPUT), errorRes = null, infoRes = null) }
    }

    /** Demo payment confirmed: Premium starts only when the redeem code is valid. */
    fun confirm() {
        val state = _uiState.value
        if (state.plan == null || state.isSubmitting) return
        val code = normalizeRedeemCode(state.code)
        if (!isValidRedeemCode(code)) {
            val message = if (state.code.isBlank()) R.string.checkout_code_required else R.string.redeem_error_invalid
            _uiState.update { it.copy(errorRes = message, infoRes = null) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, errorRes = null, infoRes = null) }
        viewModelScope.launch {
            repository.redeemCode(code)
                .onSuccess {
                    _uiState.update { s -> s.copy(isSubmitting = false, completed = true) }
                }
                .onFailure { error ->
                    _uiState.update { s -> s.copy(isSubmitting = false, errorRes = redeemErrorRes(error)) }
                }
        }
    }

    /** Asks the owners for a code. They send it by email. */
    fun requestCode() {
        if (_uiState.value.isRequesting) return
        _uiState.update { it.copy(isRequesting = true, errorRes = null, infoRes = null) }
        viewModelScope.launch {
            repository.requestCode()
                .onSuccess { result ->
                    val message = when (result) {
                        CodeRequestResult.SENT -> R.string.checkout_request_sent
                        CodeRequestResult.ALREADY_PENDING -> R.string.checkout_request_exists
                    }
                    _uiState.update { s -> s.copy(isRequesting = false, infoRes = message) }
                }
                .onFailure {
                    _uiState.update { s ->
                        s.copy(isRequesting = false, errorRes = R.string.checkout_request_failed)
                    }
                }
        }
    }

    private fun redeemErrorRes(error: Throwable): Int =
        when ((error as? RedeemException)?.error) {
            RedeemError.INVALID -> R.string.redeem_error_invalid
            RedeemError.USED -> R.string.redeem_error_used
            RedeemError.EXPIRED -> R.string.redeem_error_expired
            null -> failureMessageRes()
        }

    private companion object {
        const val MAX_CODE_INPUT = 16
    }
}
