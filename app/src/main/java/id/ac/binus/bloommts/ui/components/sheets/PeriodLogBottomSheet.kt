
package id.ac.binus.bloommts.ui.components.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.components.periodlog.PeriodDatePicker
import id.ac.binus.bloommts.ui.components.periodlog.noRippleClickable
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Disabled
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val DateFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodLogBottomSheet(
    initialStart: LocalDate? = null,
    initialEnd: LocalDate? = null,
    editing: Boolean = false,
    onDismiss: () -> Unit,
    onSavePeriod: (startDate: LocalDate, endDate: LocalDate?) -> Unit
) {
    var startDate by rememberSaveable {
        mutableStateOf(initialStart)
    }

    var endDate by rememberSaveable {
        mutableStateOf(initialEnd)
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 12.dp,
                    bottom = 16.dp
                )
        ) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Border)
            )

            Spacer(Modifier.height(20.dp))

            // Title
            Text(
                text = if (editing) "Edit period" else "Log your period",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )


            Spacer(Modifier.height(20.dp))

            // Date Range Container
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Border.copy(alpha = 0.4f))
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Start Date
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Start Date",
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    Text(
                        text = startDate?.format(DateFormatter)
                            ?: "Not selected",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (startDate != null) {
                            TextPrimary
                        } else {
                            TextTertiary
                        }
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(38.dp)
                        .background(Border)
                )

                // End Date
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "End Date",
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    val selectedEndDate = endDate

                    Text(
                        text = when {
                            selectedEndDate != null ->
                                selectedEndDate.format(DateFormatter)

                            startDate != null -> "Ongoing"

                            else -> "Not selected"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedEndDate != null) {
                            TextPrimary
                        } else {
                            TextTertiary
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Calendar
            PeriodDatePicker(
                startDate = startDate,
                endDate = endDate,
                maxDate = LocalDate.now(),
                onDateSelected = { date ->
                    val currentStart = startDate

                    if (
                        currentStart == null ||
                        endDate != null ||
                        date.isBefore(currentStart)
                    ) {
                        startDate = date
                        endDate = null
                    } else {
                        endDate = date
                    }
                }
            )

            Spacer(Modifier.height(20.dp))

            val canSave = startDate != null

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSave) Pink else Disabled
                    )
                    .noRippleClickable(enabled = canSave) {
                        val selectedStart =
                            startDate ?: return@noRippleClickable

                        val selectedEnd = endDate

                        scope.launch {
                            sheetState.hide()

                            if (!sheetState.isVisible) {
                                onSavePeriod(
                                    selectedStart,
                                    selectedEnd
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (startDate != null && endDate == null) {
                        "Save as ongoing"
                    } else {
                        "Save period"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}
