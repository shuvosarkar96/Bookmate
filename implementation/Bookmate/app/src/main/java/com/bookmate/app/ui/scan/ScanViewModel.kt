package com.bookmate.app.ui.scan

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookmate.app.R
import com.bookmate.app.domain.model.IsbnLookupResult
import com.bookmate.app.domain.repository.IsbnLookupRepository
import com.bookmate.app.util.cleanIsbn
import com.bookmate.app.util.isLookupIsbn
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScanUiState(
    val isLooking: Boolean = false,
    /** Online or NotFound. A catalog book is not kept here: the screen opens it right away. */
    val result: IsbnLookupResult? = null,
    @StringRes val errorRes: Int? = null,
    val showTypeDialog: Boolean = false,
    val typed: String = "",
    @StringRes val typedErrorRes: Int? = null,
    /** Set once when a catalog book was found. The screen opens it and calls [ScanViewModel.onOpened]. */
    val openBookId: String? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val lookupRepository: IsbnLookupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onScanned(raw: String) = lookup(raw)

    fun onScannerFailed() {
        _uiState.update { it.copy(errorRes = R.string.scan_unavailable, result = null) }
    }

    fun onScanAgain() {
        _uiState.update { it.copy(result = null, errorRes = null) }
    }

    fun onOpened() {
        _uiState.update { it.copy(openBookId = null) }
    }

    fun onTypeClick() {
        _uiState.update { it.copy(showTypeDialog = true, typed = "", typedErrorRes = null) }
    }

    fun onTypedChange(value: String) {
        _uiState.update { it.copy(typed = value, typedErrorRes = null) }
    }

    fun onTypeDismiss() {
        _uiState.update { it.copy(showTypeDialog = false, typedErrorRes = null) }
    }

    fun onTypeConfirm() {
        val clean = cleanIsbn(_uiState.value.typed)
        if (!isLookupIsbn(clean)) {
            _uiState.update { it.copy(typedErrorRes = R.string.scan_invalid) }
            return
        }
        _uiState.update { it.copy(showTypeDialog = false, typed = "", typedErrorRes = null) }
        lookup(clean)
    }

    private fun lookup(raw: String) {
        if (_uiState.value.isLooking) return
        _uiState.update { it.copy(isLooking = true, result = null, errorRes = null) }
        viewModelScope.launch {
            lookupRepository.lookup(raw)
                .onSuccess { found ->
                    _uiState.update {
                        if (found is IsbnLookupResult.InCatalog) {
                            it.copy(isLooking = false, openBookId = found.book.id)
                        } else {
                            it.copy(isLooking = false, result = found)
                        }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLooking = false, errorRes = R.string.error_network) }
                }
        }
    }
}