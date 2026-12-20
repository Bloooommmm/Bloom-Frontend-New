package id.ac.binus.bloommts.ui.components.dailylog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import id.ac.binus.bloommts.data.model.Mood
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

private data class MoodOption(
    val mood: Mood,
    val emoji: String,
    val label: String
)

private val moodOptions = listOf(
    MoodOption(Mood.HAPPY, "😊", "Happy"),
    MoodOption(Mood.CALM, "😌", "Calm"),
    MoodOption(Mood.SAD, "\uD83D\uDE2D", "Sad"),
    MoodOption(Mood.ANGRY, "\uD83D\uDE21", "Angry"),
    MoodOption(Mood.WORRIED, "\uD83D\uDE30", "Worried")
)

private const val ITEMS_PER_ROW = 3

@Composable
fun MoodSelector(
    selectedMoods: Set<Mood>,
    onMoodSelected: (Mood) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "How are you feeling?",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        // Bagi jadi baris: 3 item di baris pertama, 2 item di baris kedua
        moodOptions.chunked(ITEMS_PER_ROW).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { option ->
                    MoodItem(
                        option = option,
                        isSelected = option.mood in selectedMoods,
                        onClick = { onMoodSelected(option.mood) }
                    )
                }

                // Penyeimbang agar lebar item di baris yang kurang tetap sama
                repeat(ITEMS_PER_ROW - rowOptions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RowScope.MoodItem(
    option: MoodOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) Background else Color.Transparent
            )
            .border(
                width = 2.dp,
                color = if (isSelected) PinkDark else Border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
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