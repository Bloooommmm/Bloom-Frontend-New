package id.ac.binus.bloommts.ui.components.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.YearMonth

private val Weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun CalendarGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    periods: List<PeriodRecord>,
    logs: Map<LocalDate, DailyLog>,
    usualPeriodLength: Int?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
    val totalDays = currentMonth.lengthOfMonth()
    val weekCount = (firstDayOffset + totalDays + 6) / 7

    Column(modifier = modifier.fillMaxWidth()) {

        // Weekday labels: weight sama dengan kolom tanggal
        Row(modifier = Modifier.fillMaxWidth()) {
            Weekdays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(weekCount) { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    repeat(7) { col ->
                        val dayNumber = week * 7 + col - firstDayOffset + 1
                        val isCurrentMonth = dayNumber in 1..totalDays

                        // Hitung tanggal sebenarnya, termasuk bulan sebelum/sesudahnya
                        val date = currentMonth.atDay(1).plusDays((dayNumber - 1).toLong())

                        if (isCurrentMonth) {
                            val status = CycleCalculator.statusFor(
                                date = date,
                                periods = periods,
                                today = today,
                                usualPeriodLength = usualPeriodLength
                            )
                            val dailyLog = logs[date]

                            CalendarDayItem(
                                date = date.dayOfMonth,
                                status = status,
                                flow = logs[date]?.flow,
                                hasDailyLog = logs[date]?.hasDailyLog == true,
                                isSelected = date == selectedDate,
                                isToday = date == today,
                                isCurrentMonth = true,
                                onClick = { onDateSelected(date) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            CalendarDayItem(
                                date = date.dayOfMonth,
                                status = DayStatus.NONE,
                                isCurrentMonth = false,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}