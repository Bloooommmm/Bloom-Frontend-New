package id.ac.binus.bloommts.ui.components.periodlog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val MonthFormatter =
    DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

@Composable
fun PeriodDatePicker(
    startDate: LocalDate?,
    endDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    maxDate: LocalDate? = null,
    minDate: LocalDate? = null,
    initialMonth: YearMonth = startDate?.let {
        YearMonth.from(it)
    } ?: YearMonth.now()
) {
    var currentMonth by rememberSaveable(initialMonth) {
        mutableStateOf(initialMonth)
    }

    // Sunday = 0, Monday = 1, ..., Saturday = 6
    val leadingEmptyDays = currentMonth.atDay(1).dayOfWeek.value % 7
    val daysInMonth = currentMonth.lengthOfMonth()

    val firstDate =
        if (startDate != null && endDate != null) minOf(startDate, endDate)
        else startDate

    val lastDate =
        if (startDate != null && endDate != null) maxOf(startDate, endDate)
        else startDate

    val today = LocalDate.now()

    Column(modifier = modifier.fillMaxWidth()) {

        // Navigasi bulan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonthButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                description = "Previous month",
                enabled = minDate == null ||
                        currentMonth > YearMonth.from(minDate)
            ) {
                currentMonth = currentMonth.minusMonths(1)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentMonth.month.getDisplayName(
                        TextStyle.FULL,
                        Locale.ENGLISH
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Text(
                    text = " ${currentMonth.year}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextTertiary
                )
            }

            MonthButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                description = "Next month",
                enabled = maxDate == null ||
                        currentMonth < YearMonth.from(maxDate)
            ) {
                currentMonth = currentMonth.plusMonths(1)
            }
        }


        Spacer(Modifier.height(20.dp))

        // Label hari
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                Box(
                    Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Jumlah baris mengikuti bulan (4-6 minggu)
        val weekCount = (leadingEmptyDays + daysInMonth + 6) / 7

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(weekCount) { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(7) { weekday ->
                        val day = week * 7 + weekday - leadingEmptyDays + 1

                        if (day in 1..daysInMonth) {
                            val date = currentMonth.atDay(day)

                            DayCell(
                                day = day,
                                isSelected = firstDate != null &&
                                        lastDate != null &&
                                        !date.isBefore(firstDate) &&
                                        !date.isAfter(lastDate),
                                isToday = date == today,
                                enabled = (maxDate == null || !date.isAfter(maxDate)) &&
                                        (minDate == null || !date.isBefore(minDate)),
                                onClick = { onDateSelected(date) },
                                modifier = Modifier.weight(1f).testTag("period-day-$date")
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.35f)
            .noRippleClickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = day.toString(),
            fontSize = 13.sp,
            fontWeight = if (isSelected || isToday) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            },
            color = if (isSelected || isToday) TextPrimary else TextSecondary
        )

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) PinkDark else Color.Transparent)
                .then(
                    if (isSelected) Modifier
                    else Modifier.border(
                        1.5.dp,
                        if (isToday) PinkDark else Border,
                        CircleShape
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


@Composable
private fun MonthButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .border(
                width = 1.dp,
                color = Border,
                shape = CircleShape
            )
            .noRippleClickable(
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(26.dp),
            tint = TextTertiary
        )
    }
}


/** Klik tanpa efek abu-abu (ripple). */
@Composable
internal fun Modifier.noRippleClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = clickable(
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    enabled = enabled,
    role = Role.Button,
    onClick = onClick
)
