
package id.ac.binus.bloommts.ui.components.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.ui.components.dailylog.FlowSelector
import id.ac.binus.bloommts.ui.components.dailylog.MoodSelector
import id.ac.binus.bloommts.ui.components.dailylog.NotesInput
import id.ac.binus.bloommts.ui.components.dailylog.SymptomSelector
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val DateFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLogBottomSheet(
    selectedDate: LocalDate,
    existingLog: DailyLog?,
    showFlow: Boolean,
    onDismiss: () -> Unit,
    onSave: (DailyLog) -> Unit
) {
    var selectedFlow by remember(selectedDate, existingLog) {
        mutableStateOf(existingLog?.flow)
    }

    var selectedMoods by remember(selectedDate, existingLog) {
        mutableStateOf(existingLog?.moods ?: emptySet())
    }

    var selectedSymptoms by remember(selectedDate, existingLog) {
        mutableStateOf(existingLog?.symptoms ?: emptySet())
    }

    var note by remember(selectedDate, existingLog) {
        mutableStateOf(existingLog?.note.orEmpty())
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
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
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

            // Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Daily Log",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = selectedDate.format(DateFormatter),
                    fontSize = 13.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            // Flow Selector
            if (showFlow) {
                FlowSelector(
                    selectedFlow = selectedFlow,
                    onFlowSelected = { selectedFlow = it }
                )
            }

            // Mood Selector
            MoodSelector(
                selectedMoods = selectedMoods,
                onMoodSelected = { mood ->
                    selectedMoods = if (mood in selectedMoods) {
                        selectedMoods - mood
                    } else {
                        selectedMoods + mood
                    }
                }
            )

            // Symptom Selector
            SymptomSelector(
                selectedSymptoms = selectedSymptoms,
                onSymptomSelected = { symptom ->
                    selectedSymptoms = if (symptom in selectedSymptoms) {
                        selectedSymptoms - symptom
                    } else {
                        selectedSymptoms + symptom
                    }
                }
            )

            // Notes Input
            NotesInput(
                value = note,
                onValueChange = { note = it }
            )

            Spacer(Modifier.height(2.dp))

            val canSave = selectedFlow != null || selectedMoods.isNotEmpty() ||
                selectedSymptoms.isNotEmpty() || note.isNotBlank()

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape)
                    .background(if (canSave) Pink else Border)
                    .noRippleClickable(enabled = canSave) {
                        val log = DailyLog(
                            date = selectedDate,
                            flow = selectedFlow,
                            moods = selectedMoods,
                            symptoms = selectedSymptoms,
                            note = note.trim()
                        )

                        scope.launch {
                            sheetState.hide()

                            if (!sheetState.isVisible) {
                                onSave(log)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Save Log",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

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

