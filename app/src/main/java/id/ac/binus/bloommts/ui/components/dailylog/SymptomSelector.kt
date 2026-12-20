package id.ac.binus.bloommts.ui.components.dailylog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.data.model.Symptom
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

private data class SymptomOption(
    val symptom: Symptom,
    val emoji: String,
    val label: String
)

private val symptomOptions = listOf(
    SymptomOption(Symptom.CRAMPS, "⚡", "Cramps"),
    SymptomOption(Symptom.HEADACHE, "\uD83E\uDD15", "Headache"),
    SymptomOption(Symptom.FATIGUE, "🥱", "Fatigue"),
    SymptomOption(Symptom.BLOATING, "\uD83C\uDF88", "Bloating"),
    SymptomOption(Symptom.ACNE, "\uD83D\uDD34", "Acne")
)

@Composable
fun SymptomSelector(
    selectedSymptoms: Set<Symptom>,
    onSymptomSelected: (Symptom) -> Unit,
    modifier: Modifier = Modifier
) {
    val leftColumn = symptomOptions.take(3)
    val rightColumn = symptomOptions.drop(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Any symptoms?",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            SymptomColumn(
                options = leftColumn,
                selectedSymptoms = selectedSymptoms,
                onSymptomSelected = onSymptomSelected,
                modifier = Modifier.weight(1f)
            )

            SymptomColumn(
                options = rightColumn,
                selectedSymptoms = selectedSymptoms,
                onSymptomSelected = onSymptomSelected,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SymptomColumn(
    options: List<SymptomOption>,
    selectedSymptoms: Set<Symptom>,
    onSymptomSelected: (Symptom) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { option ->
            val isSelected = option.symptom in selectedSymptoms

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(64.dp))
                    .background(
                        if (isSelected) Background else Color.Transparent
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) PinkDark else Border,
                        shape = RoundedCornerShape(64.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onSymptomSelected(option.symptom)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = option.emoji,
                    fontSize = 23.sp
                )

                Text(
                    text = option.label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Medium
                    },
                    color = if (isSelected) TextPrimary else TextSecondary
                )
            }
        }
    }
}