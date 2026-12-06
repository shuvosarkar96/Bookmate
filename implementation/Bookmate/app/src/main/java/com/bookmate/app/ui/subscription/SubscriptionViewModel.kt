package com.bookmate.app.ui.subscription

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookmate.app.R
import com.bookmate.app.util.failureMessageRes
import com.bookmate.app.domain.model.Plan
import com.bookmate.app.domain.repository.SubscriptionRepository
import com.bookmate.app.util.formatDate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SubscriptionStatus { NONE, ACTIVE, EXPIRED }

data class SubscriptionUiState(
    val isLoading: Boolean = true,
    val plan: Plan? = null,
    val status: SubscriptionStatus = SubscriptionStatus.NONE,
    val endDateText: String = "",
    val confirmCancel: Boolean = false,
    val isCancelling: Boolean = false,
    @StringRes val noticeRes: Int? = null,
    @StringRes val errorRes: Int? = null
)

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val repository: SubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    /** Called every time the screen is shown, so the status is always fresh. */
    fun load() {
        _uiState.update { it.copy(isLoading = it.plan == null, errorRes = null) }
        viewModelScope.launch {
            val planResult = repository.getPlan()
            val subResult = repository.getMySubscription()
            if (planResult.isFailure || subResult.isFailure) {
                _uiState.update { it.copy(isLoading = false, errorRes = failureMessageRes()) }
                return@launch
            }
            val subscription = subResult.getOrNull()
            val status = when {
                subscription == null -> SubscriptionStatus.NONE
                subscription.isActive() -> SubscriptionStatus.ACTIVE
                else -> SubscriptionStatus.EXPIRED
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    plan = planResult.getOrNull(),
                    status = status,
                    endDateText = subscription?.let { s -> formatDate(s.endDate) }.orEmpty(),
                    errorRes = if (planResult.getOrNull() == null) failureMessageRes() else null
                )
            }
        }
    }

    fun onCancelClick() {
        _uiState.update { it.copy(confirmCancel = true, noticeRes = null) }
    }

    fun onDismissCancel() {
        _uiState.update { it.copy(confirmCancel = false) }
    }

    /** Ends the Member's own subscription, then reloads the status. */
    fun onConfirmCancel() {
        if (_uiState.value.isCancelling) return
        _uiState.update { it.copy(confirmCancel = false, isCancelling = true, errorRes = null) }
        viewModelScope.launch {
            repository.cancelSubscription()
                .onSuccess {
                    _uiState.update { it.copy(isCancelling = false, noticeRes = R.string.sub_cancelled_notice) }
                    load()
                }
                .onFailure {
                    _uiState.update { it.copy(isCancelling = false, errorRes = failureMessageRes()) }
                }
        }
    }
}