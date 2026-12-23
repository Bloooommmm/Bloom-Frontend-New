package id.ac.binus.bloommts.ui.components.personalization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.ac.binus.bloommts.ui.components.periodlog.PeriodDatePicker
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun LastPeriodStep(
    startDate: LocalDate?,
    onStartDateChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "When did your last period start?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp,
                color = TextPrimary
            )

            Text(
                text = "Select the first day of your most recent period.",
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextSecondary
            )
        }

        DateCard(
            isSelected = startDate != null,
            dateText = startDate?.format(dateFormatter) ?: "Select a date",
            onClick = { showDatePicker = true }
        )

        DontRememberOption(
            isSelected = startDate == null,
            onClick = { onStartDateChange(null) }
        )
    }

    if (showDatePicker) {
        CalendarDialog(
            initialDate = startDate,
            onConfirm = {
                onStartDateChange(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun DateCard(
    isSelected: Boolean,
    dateText: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) Background else Surface)
            .border(
                1.5.dp,
                if (isSelected) Pink else Border,
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(28.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = dateText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) PinkDark else TextPrimary
            )

            Text(
                text = if (isSelected) "Tap to change" else "Tap to choose",
                fontSize = 13.sp,
                color = TextTertiary
            )
        }
    }
}

@Composable
private fun DontRememberOption(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) Background else Color.Transparent)
            .border(2.dp, if (isSelected) Pink else Border, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "I don't remember",
            modifier = Modifier.weight(1f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isSelected) PinkDark else Color.Transparent)
                .then(
                    if (isSelected) Modifier
                    else Modifier.border(1.5.dp, Border, CircleShape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Surface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CalendarDialog(
    initialDate: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(initialDate) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(16.dp))
                .background(Surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PeriodDatePicker(
                startDate = selectedDate,
                endDate = null,
                onDateSelected = { selectedDate = it },
                maxDate = today,
                initialMonth = YearMonth.from(initialDate ?: today)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Cancel",
                        color = TextSecondary
                    )
                }

                TextButton(
                    enabled = selectedDate != null,
                    onClick = { selectedDate?.let(onConfirm) }
                ) {
                    Text(
                        text = "Confirm",
                        color = if (selectedDate != null) PinkDark else TextTertiary
                    )
                }
            }
        }
    }
}