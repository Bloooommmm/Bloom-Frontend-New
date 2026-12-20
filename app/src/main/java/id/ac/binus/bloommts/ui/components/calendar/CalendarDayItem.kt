package id.ac.binus.bloommts.ui.components.calendar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.model.Flow
import id.ac.binus.bloommts.domain.calculator.DayStatus
import id.ac.binus.bloommts.ui.theme.*

private val DayCellHeight = 66.dp
private val DayCircleSize = 40.dp
private val SelectedRingSize = 48.dp
private val BadgeSize = 21.dp
private val DashedStrokeWidth = 1.5.dp

@Composable
fun CalendarDayItem(
    date: Int,
    status: DayStatus,
    flow: Flow? = null,
    hasDailyLog: Boolean = false,
    isSelected: Boolean = false,
    isToday: Boolean = false,
    isCurrentMonth: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val circleColor = when (status) {
        DayStatus.PERIOD -> Pink
        DayStatus.PREP -> MintLight
        DayStatus.EXPECTED, DayStatus.NONE -> Color.Transparent
    }

    val contentColor = when (status) {
        DayStatus.PERIOD -> Color.White
        DayStatus.EXPECTED -> PinkDark
        DayStatus.PREP -> MintDark
        DayStatus.NONE -> TextPrimary
    }

    val flowIcon = when (flow) {
        Flow.LIGHT -> R.drawable.ic_flow_light
        Flow.MEDIUM -> R.drawable.ic_flow_medium
        Flow.HEAVY -> R.drawable.ic_flow_heavy
        null -> null
    }

    // Tanpa ripple
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(DayCellHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = isCurrentMonth,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slot label TODAY dengan tinggi tetap, supaya semua lingkaran sejajar
        Box(
            modifier = Modifier.height(12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isToday && isCurrentMonth) {
                Text(
                    text = "TODAY",
                    fontSize = 8.sp,
                    lineHeight = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier.size(DayCircleSize),
            contentAlignment = Alignment.Center
        ) {
            // Outer ring selected: lebih besar dari lingkaran, ada jarak dengan konten
            if (isSelected && isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .requiredSize(SelectedRingSize)
                        .border(2.dp, TextTertiary.copy(alpha = 0.32f), CircleShape)
                )
            }

            // Lingkaran background / dashed
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (status == DayStatus.EXPECTED) {
                            Modifier.drawBehind {
                                val strokeWidth = DashedStrokeWidth.toPx()
                                drawCircle(
                                    color = PinkDark,
                                    radius = size.minDimension / 2f - strokeWidth / 2f,
                                    style = Stroke(
                                        width = strokeWidth,
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(5.dp.toPx(), 4.dp.toPx())
                                        )
                                    )
                                )
                            }
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(circleColor)
                        }
                    )
            )

            Text(
                text = date.toString(),
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrentMonth) contentColor else TextTertiary.copy(alpha = 0.35f)
            )

            if (isCurrentMonth && status == DayStatus.PERIOD && flowIcon != null) {
                Image(
                    painter = painterResource(id = flowIcon),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .size(BadgeSize)
                )
            }

            // Badge catatan harian: kanan bawah
            if (isCurrentMonth && hasDailyLog) {
                Image(
                    painter = painterResource(id = R.drawable.ic_notes),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = 4.dp)
                        .size(BadgeSize)
                )
            }
        }
    }
}