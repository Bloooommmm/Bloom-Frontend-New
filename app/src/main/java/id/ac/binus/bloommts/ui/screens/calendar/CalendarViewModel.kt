
package id.ac.binus.bloommts.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import id.ac.binus.bloommts.domain.calculator.DayStatus
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val periods: List<PeriodRecord> = emptyList(),
    val logs: Map<LocalDate, DailyLog> = emptyMap(),
    val usualPeriodLength: Int? = null,
    val selectedDateStatus: DayStatus = DayStatus.NONE
)

class CalendarViewModel(
    private val repository: CycleRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<CalendarUiState> =
        combine(
            repository.profile,
            repository.periods,
            repository.logs,
            _currentMonth,
            _selectedDate
        ) { profile, periods, logs, currentMonth, selectedDate ->

            val today = LocalDate.now()
            val usualPeriodLength = profile?.usualPeriodLength

            CalendarUiState(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                today = today,
                periods = periods,
                logs = logs,
                usualPeriodLength = usualPeriodLength,
                selectedDateStatus = CycleCalculator.statusFor(
                    date = selectedDate,
                    periods = periods,
                    today = today,
                    usualPeriodLength = usualPeriodLength
                )
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarUiState()
        )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun goToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _currentMonth.value = YearMonth.from(today)
    }

    fun savePeriod(start: LocalDate, end: LocalDate?, id: String?) {
        repository.savePeriod(start, end, id)
        selectDate(start)
        _currentMonth.value = YearMonth.from(start)
    }

    fun deletePeriod(id: String) = repository.deletePeriod(id)

    fun deleteLog(date: LocalDate) = repository.deleteLog(date)

    fun saveLog(log: DailyLog) {
        repository.saveLog(log)
    }
}
