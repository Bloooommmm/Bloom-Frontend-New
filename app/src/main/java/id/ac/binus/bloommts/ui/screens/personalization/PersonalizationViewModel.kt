package id.ac.binus.bloommts.ui.screens.personalization

import androidx.lifecycle.ViewModel
import id.ac.binus.bloommts.data.repository.CycleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class PersonalizationViewModel(
    private val repository: CycleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalizationUiState())
    val uiState = _uiState.asStateFlow()

    fun updateNickname(value: String) {
        _uiState.update {
            it.copy(nickname = value.take(60))
        }
    }

    fun updateHasStartedPeriod(value: Boolean?) {
        _uiState.update { current ->
            current.copy(
                hasStartedPeriod = value,
                hasAnsweredPeriodJourney = true,
                lastPeriodStartDate = if (value == true) {
                    current.lastPeriodStartDate
                } else null,
                lastPeriodEndDate = if (value == true) {
                    current.lastPeriodEndDate
                } else null,
                currentStep = if (value == true) {
                    current.currentStep
                } else {
                    minOf(current.currentStep, 1)
                }
            )
        }
    }

    fun updateLastPeriodStartDate(date: LocalDate?) {
        _uiState.update { current ->
            current.copy(
                lastPeriodStartDate = date,
                lastPeriodEndDate = if (
                    date != null &&
                    current.lastPeriodEndDate != null &&
                    current.lastPeriodEndDate.isBefore(date)
                ) null else current.lastPeriodEndDate
            )
        }
    }

    fun updateLastPeriodEndDate(date: LocalDate?) {
        _uiState.update { current ->
            if (
                date != null &&
                current.lastPeriodStartDate != null &&
                date.isBefore(current.lastPeriodStartDate)
            ) {
                current
            } else {
                current.copy(lastPeriodEndDate = date)
            }
        }
    }

    fun updateUsualPeriodLength(value: Int?) {
        if (value != null && value !in 1..14) return

        _uiState.update {
            it.copy(usualPeriodLength = value)
        }
    }

    fun nextStep() {
        _uiState.update { current ->
            if (current.currentStep < current.totalSteps - 1) {
                current.copy(currentStep = current.currentStep + 1)
            } else {
                current
            }
        }
    }

    fun previousStep() {
        _uiState.update { current ->
            if (current.currentStep > 0) {
                current.copy(currentStep = current.currentStep - 1)
            } else {
                current
            }
        }
    }

    fun canContinue(): Boolean {
        val state = _uiState.value

        return when (state.currentStep) {
            0 -> state.nickname.isNotBlank()
            1 -> state.hasAnsweredPeriodJourney
            else -> true
        }
    }

    fun completeOnboarding() {
        val state = _uiState.value

        val current = repository.profile.value ?: return
        repository.saveProfile(
            current.copy(
                nickname = state.nickname.trim(),
                hasStartedPeriod = state.hasStartedPeriod,
                usualPeriodLength = state.usualPeriodLength.takeIf { state.hasStartedPeriod == true },
                lastPeriodStart = state.lastPeriodStartDate.takeIf { state.hasStartedPeriod == true }
            )
        )
    }
}
