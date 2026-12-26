
package id.ac.binus.bloommts.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.components.calendar.CalendarGrid
import id.ac.binus.bloommts.ui.components.calendar.CalendarHeader
import id.ac.binus.bloommts.ui.components.calendar.CalendarLegend
import id.ac.binus.bloommts.ui.components.dailylog.DailyLogSummary
import id.ac.binus.bloommts.ui.components.sheets.DailyLogBottomSheet
import id.ac.binus.bloommts.ui.components.sheets.PeriodLogBottomSheet
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class DeleteTarget { LOG, PERIOD }

@Composable
fun CalendarScreen(
    repository: CycleRepository
) {
    val viewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()

    var showDailyLogSheet by remember {
        mutableStateOf(false)
    }

    val date = uiState.selectedDate
    val period = uiState.periods.firstOrNull {
        date >= it.startDate && date <= (it.endDate ?: uiState.today)
    }
    var showPeriod by remember(date) { mutableStateOf(false) }
    var deleteTarget by remember(date) { mutableStateOf<DeleteTarget?>(null) }
    val existingLog = uiState.logs[date]
    val hasDailyLog = existingLog?.hasDailyLog == true

    val selectedDateText = uiState.selectedDate.format(
        DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH)
    )

    val (statusText, statusDescription, statusColor) =
        when (uiState.selectedDateStatus) {
            DayStatus.PERIOD -> Triple(
                "Period Day",
                "Take it easy and give yourself some extra care today. ❤️",
                PinkDark
            )

            DayStatus.EXPECTED -> Triple(
                "Expected Period",
                "Your period may arrive around this time. Stay prepared! 🩷",
                PinkDark
            )

            DayStatus.PREP -> Triple(
                "Prep Days",
                "Your period is getting closer. It's a good time to get ready! 🩹",
                MintDark
            )

            DayStatus.NONE -> Triple(
                "Regular Day",
                "A good day to check in with yourself and enjoy your day. 🌷",
                TextSecondary
            )
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        CalendarHeader(
            currentMonth = uiState.currentMonth,
            onPreviousMonth = viewModel::previousMonth,
            onNextMonth = viewModel::nextMonth
        )

        CalendarGrid(
            currentMonth = uiState.currentMonth,
            selectedDate = uiState.selectedDate,
            today = uiState.today,
            periods = uiState.periods,
            logs = uiState.logs,
            usualPeriodLength = uiState.usualPeriodLength,
            onDateSelected = viewModel::selectDate
        )

        CalendarLegend()

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = TextSecondary.copy(alpha = 0.15f)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) details@{
            Text(
                text = selectedDateText,
                fontSize = 16.sp,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(2.dp))

            CalendarStatusSection(
                statusText = statusText,
                statusDescription = statusDescription,
                statusColor = statusColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            existingLog?.let { log ->
                DailyLogSummary(log = log)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (date > uiState.today) {
                TextButton(onClick = viewModel::goToToday) { Text("Back to today") }
                return@details
            }
            Button(
                onClick = {
                    showDailyLogSheet = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (hasDailyLog) {
                        "Edit Daily Log"
                    } else {
                        "Add Daily Log"
                    },
                    fontSize = 14.sp
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (existingLog != null) {
                    TextButton(onClick = { deleteTarget = DeleteTarget.LOG }) {
                        Text("Delete daily log", color = PinkDark)
                    }
                }
                if (date != uiState.today) {
                    TextButton(onClick = viewModel::goToToday) { Text("Back to today") }
                }
            }
            HorizontalDivider(color = Border)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { showPeriod = true }) {
                    Text(if (period == null) "Log period" else "Edit period", color = MintDark)
                }
                if (period != null) {
                    TextButton(onClick = { deleteTarget = DeleteTarget.PERIOD }) {
                        Text("Delete period", color = PinkDark)
                    }
                }
            }
        }
    }

    if (showPeriod) {
        PeriodLogBottomSheet(
            initialStart = period?.startDate ?: date,
            initialEnd = period?.endDate,
            editing = period != null,
            onDismiss = { showPeriod = false },
            onSavePeriod = { start, end ->
                viewModel.savePeriod(start, end, period?.id)
                showPeriod = false
            }
        )
    }

    deleteTarget?.let { target ->
        val isLog = target == DeleteTarget.LOG
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(if (isLog) "Delete daily log?" else "Delete period?") },
            text = {
                Text(if (isLog) "Remove your log for $selectedDateText? Your period dates will stay."
                    else "Remove the period starting ${period?.startDate}? Your daily logs will stay.")
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    if (isLog) viewModel.deleteLog(date) else period?.let { viewModel.deletePeriod(it.id) }
                }) { Text("Delete", color = PinkDark) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }

    if (showDailyLogSheet) {
        DailyLogBottomSheet(
            selectedDate = uiState.selectedDate,
            existingLog = existingLog,
            showFlow = period != null || existingLog?.flow != null,
            onDismiss = {
                showDailyLogSheet = false
            },
            onSave = { log ->
                viewModel.saveLog(log)
                showDailyLogSheet = false
            }
        )
    }
}

@Composable
private fun CalendarStatusSection(
    statusText: String,
    statusDescription: String,
    statusColor: Color
) {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(statusColor, RoundedCornerShape(8.dp))
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = statusText,
                fontSize = 15.sp,
                color = statusColor,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = statusDescription,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 19.sp
            )
        }
    }
}
