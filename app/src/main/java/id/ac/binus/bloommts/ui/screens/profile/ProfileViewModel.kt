package id.ac.binus.bloommts.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.binus.bloommts.data.model.UserProfile
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val profile: UserProfile?,
    val averageCycleLength: Int? = null,
    val lastPeriodStart: LocalDate? = null
)

class ProfileViewModel(
    private val repository: CycleRepository
) : ViewModel() {

    val uiState = combine(repository.profile, repository.periods) { profile, periods ->
        val cycle = CycleCalculator.calculateCycleInfo(periods, profile?.usualPeriodLength)
        ProfileUiState(profile, cycle.averageCycleLength, cycle.lastPeriodStart ?: profile?.lastPeriodStart)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(repository.profile.value)
    )

    fun saveProfile(nickname: String, periodLength: Int?) {
        val profile = repository.profile.value ?: return
        if (nickname.isBlank()) return
        if (periodLength != null && periodLength !in CycleCalculator.periodLengthRange) return

        repository.saveProfile(
            profile.copy(nickname = nickname.trim(), usualPeriodLength = periodLength)
        )
    }
}
