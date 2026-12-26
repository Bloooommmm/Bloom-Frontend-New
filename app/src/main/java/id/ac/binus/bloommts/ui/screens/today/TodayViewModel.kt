
package id.ac.binus.bloommts.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import id.ac.binus.bloommts.domain.calculator.CycleInfo
import id.ac.binus.bloommts.domain.calculator.DayStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TodayUiState(
    val nickname: String = "",
    val today: LocalDate = LocalDate.now(),
    val dayStatus: DayStatus = DayStatus.NONE,
    val cycleInfo: CycleInfo? = null,
    val lastPeriodStart: LocalDate? = null,
    val ongoing: id.ac.binus.bloommts.data.model.PeriodRecord? = null,
    val todayLog: DailyLog? = null
)

class TodayViewModel(
    private val repository: CycleRepository
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> =
        combine(
            repository.profile,
            repository.periods,
            repository.logs
        ) { profile, periods, logs ->

            val today = LocalDate.now()
            val usualPeriodLength = profile?.usualPeriodLength

            TodayUiState(
                nickname = profile?.nickname.orEmpty(),
                today = today,
                dayStatus = CycleCalculator.statusFor(
                    date = today,
                    periods = periods,
                    today = today,
                    usualPeriodLength = usualPeriodLength
                ),
                cycleInfo = CycleCalculator.calculateCycleInfo(
                    periods = periods,
                    usualPeriodLength = usualPeriodLength
                ),
                lastPeriodStart = profile?.lastPeriodStart,
                ongoing = periods.firstOrNull { it.endDate == null },
                todayLog = logs[today]
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState()
        )

    fun savePeriod(start: LocalDate, end: LocalDate?, id: String?) {
        repository.savePeriod(start, end, id)
    }

    fun saveLog(log: DailyLog) {
        repository.saveLog(log)
    }
}
