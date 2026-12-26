
package id.ac.binus.bloommts.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.components.sheets.PeriodLogBottomSheet
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.Surface as BloomSurface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    repository: CycleRepository
) {
    val viewModel: TodayViewModel = viewModel(
        factory = TodayViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()
    var showPeriodSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Greeting
        GreetingSection(
            nickname = uiState.nickname,
            today = uiState.today
        )

        // Cycle status
        CycleStatusCard(
            status = uiState.dayStatus,
            today = uiState.today
        )

        // Cycle overview
        CycleOverviewCard(
            lastPeriodStart = uiState.cycleInfo?.lastPeriodStart ?: uiState.lastPeriodStart,
            averageCycleLength = uiState.cycleInfo?.averageCycleLength,
            today = uiState.today
        )

        // Next period prediction
        NextPeriodCard(
            prediction = uiState.cycleInfo?.prediction
        )

        // Log Period button
        CustomElevatedButton(
            onClick = {
                showPeriodSheet = true
            },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Pink,
            shadowColor = PinkDark,
            contentColor = Color.White
        ) {
            Text("＋")
            Text(if (uiState.ongoing == null) "Log Period" else "Edit Period")
        }

        // Daily check-in
        DailyCheckInCard(
            log = uiState.todayLog
        )

        Spacer(modifier = Modifier.height(8.dp))
    }

    // Period Log Bottom Sheet
    if (showPeriodSheet) {
        PeriodLogBottomSheet(
            initialStart = uiState.ongoing?.startDate,
            editing = uiState.ongoing != null,
            onDismiss = {
                showPeriodSheet = false
            },
            onSavePeriod = { startDate, endDate ->
                viewModel.savePeriod(startDate, endDate, uiState.ongoing?.id)

                showPeriodSheet = false
            }
        )
    }
}

@Composable
private fun GreetingSection(
    nickname: String,
    today: LocalDate
) {
    val dateFormatter = DateTimeFormatter.ofPattern(
        "EEEE, dd MMMM yyyy",
        Locale.ENGLISH
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Hello, ${nickname.ifBlank { "there" }}! 🌷",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = today.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun CycleStatusCard(
    status: DayStatus,
    today: LocalDate
) {
    val statusContent = when (status) {
        DayStatus.PERIOD -> StatusContent(
            title = "You're on your period",
            description = "Take some time to rest and care for yourself.",
            background = PinkLight,
            accent = PinkDark
        )

        DayStatus.EXPECTED -> StatusContent(
            title = "Your period is expected",
            description = "Your predicted period window has arrived.",
            background = PinkLight,
            accent = PinkDark
        )

        DayStatus.PREP -> StatusContent(
            title = "Your period may be approaching",
            description = "Your body may be getting ready for your next period.",
            background = MintLight,
            accent = MintDark
        )

        DayStatus.NONE -> StatusContent(
            title = "Get to know your cycle",
            description = "Keep your period records updated to get better predictions.",
            background = Color(0xFFF1F0F7),
            accent = TextPrimary
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = statusContent.background
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "TODAY'S STATUS",
                style = MaterialTheme.typography.labelMedium,
                color = statusContent.accent,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = statusContent.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = statusContent.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (status != DayStatus.NONE) {
                Text(
                    text = today.dayOfMonth.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusContent.accent
                )
            }
        }
    }
}

@Composable
private fun CycleOverviewCard(
    lastPeriodStart: LocalDate?,
    averageCycleLength: Int?,
    today: LocalDate
) {
    val cycleDay = lastPeriodStart?.let {
        if (today >= it) {
            java.time.temporal.ChronoUnit.DAYS
                .between(it, today).toInt() + 1
        } else {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BloomSurface
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Cycle Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OverviewItem(
                    title = "Cycle Day",
                    value = cycleDay?.toString() ?: "—",
                    description = "Current day"
                )

                OverviewItem(
                    title = "Average Cycle",
                    value = averageCycleLength?.let { "$it days" } ?: "—",
                    description = "Based on your records"
                )
            }
        }
    }
}

@Composable
private fun OverviewItem(
    title: String,
    value: String,
    description: String
) {
    Column(
        modifier = Modifier.padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun NextPeriodCard(
    prediction: id.ac.binus.bloommts.domain.calculator.Prediction?
) {
    val dateFormatter = DateTimeFormatter.ofPattern(
        "dd MMM yyyy",
        Locale.ENGLISH
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BloomSurface
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Next Period",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (prediction == null) {
                Text(
                    text = "Not enough cycle data yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Text(
                    text = "Log your period to start receiving predictions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Expected period window",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Text(
                    text = if (
                        prediction.earliestStartDate ==
                        prediction.latestStartDate
                    ) {
                        prediction.earliestStartDate.format(dateFormatter)
                    } else {
                        "${prediction.earliestStartDate.format(dateFormatter)} – " +
                                prediction.latestStartDate.format(dateFormatter)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PinkDark
                )

                Text(
                    text = "This is an estimate based on your previous cycles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun DailyCheckInCard(
    log: id.ac.binus.bloommts.data.model.DailyLog?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BloomSurface
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Daily Check-in",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (log == null) {
                Text(
                    text = "How are you feeling today?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Text(
                    text = "You haven't added a daily log yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Your check-in for today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Text(
                    text = "Mood: ${log.moods.size}  •  Symptoms: ${log.symptoms.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                log.flow?.let {
                    Text(
                        text = "Flow: ${it.name.lowercase().replaceFirstChar { c -> c.uppercase() }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }

                if (log.note.isNotBlank()) {
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

private data class StatusContent(
    val title: String,
    val description: String,
    val background: Color,
    val accent: Color
)
