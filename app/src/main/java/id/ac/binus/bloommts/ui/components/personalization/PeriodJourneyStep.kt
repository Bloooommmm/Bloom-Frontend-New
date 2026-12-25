
package id.ac.binus.bloommts.ui.components.personalization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.PinkDark

private data class PeriodJourneyOption(
    val title: String,
    val description: String,
    val value: Boolean?
)

@Composable
fun PeriodJourneyStep(
    selectedValue: Boolean?,
    onValueSelected: (Boolean?) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        PeriodJourneyOption(
            title = "Yes, I have",
            description = "I've had my first period.",
            value = true
        ),
        PeriodJourneyOption(
            title = "Not yet",
            description = "I haven't started my period.",
            value = false
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Have you started your period? \uD83E\uDE78",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp,
            color = TextPrimary
        )

        Text(
            text = "Everyone's journey is different. There's no right or wrong answer.",
            fontSize = 14.sp,
            color = TextTertiary,
            lineHeight = 21.sp
        )

        Column(
            modifier = Modifier.padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEach { option ->
                val isSelected = selectedValue == option.value

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (isSelected) Background else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) Pink else Border,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            onValueSelected(option.value)
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Text(
                            text = option.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        Text(
                            text = option.description,
                            fontSize = 13.sp,
                            color = TextTertiary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) PinkDark else Color.Transparent
                            )
                            .then(
                                if (isSelected) Modifier
                                else Modifier.border(
                                    width = 1.5.dp,
                                    color = Border,
                                    shape = CircleShape
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
