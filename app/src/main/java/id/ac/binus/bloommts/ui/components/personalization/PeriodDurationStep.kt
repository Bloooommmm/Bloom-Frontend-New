package id.ac.binus.bloommts.ui.components.personalization

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import kotlin.math.abs

@Composable
fun PeriodDurationStep(
    selectedDuration: Int?,
    onDurationSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "How long does your period usually last?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Select the number of days your period usually lasts.",
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 21.sp
            )
        }

        DurationWheelPicker(
            selectedDuration = selectedDuration,
            onDurationSelected = onDurationSelected
        )

        NotSureOption(
            isSelected = selectedDuration == null,
            onClick = { onDurationSelected(null) }
        )
    }
}

@Composable
private fun NotSureOption(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) Background else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (isSelected) Pink else Border,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "I'm not sure yet",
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DurationWheelPicker(
    selectedDuration: Int?,
    onDurationSelected: (Int?) -> Unit
) {
    val days = (1..14).toList()
    val itemHeight = 52.dp
    val visibleItems = 5
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = days.indexOf(selectedDuration ?: 5).coerceAtLeast(0)
    )
    val centerIndex by remember(itemHeightPx) {
        derivedStateOf {
            val next = if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2) 1 else 0
            (listState.firstVisibleItemIndex + next).coerceIn(days.indices)
        }
    }
    val currentOnSelected by rememberUpdatedState(onDurationSelected)

    // Only report a value after a scroll, so opening the screen keeps "not sure" intact
    LaunchedEffect(listState) {
        var hasScrolled = false
        snapshotFlow { listState.isScrollInProgress }.collect { isScrolling ->
            if (isScrolling) {
                hasScrolled = true
            } else if (hasScrolled) {
                currentOnSelected(days[centerIndex])
            }
        }
    }

    LaunchedEffect(selectedDuration) {
        val target = days.indexOf(selectedDuration)
        if (target >= 0 && target != centerIndex && !listState.isScrollInProgress) {
            listState.animateScrollToItem(target)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * visibleItems),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(TextTertiary.copy(alpha = 0.08f))
        )

        if (selectedDuration != null) {
            Text(
                text = "day(s)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                modifier = Modifier.padding(start = 160.dp)
            )
        }

        LazyColumn(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState),
            contentPadding = PaddingValues(vertical = itemHeight * (visibleItems / 2)),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * visibleItems)
        ) {
            items(days.size) { index ->
                val day = days[index]
                val distance = abs(index - centerIndex)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onDurationSelected(day)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.toString(),
                        fontSize = when (distance) {
                            0 -> 32.sp
                            1 -> 22.sp
                            else -> 18.sp
                        },
                        fontWeight = if (distance == 0) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            distance == 0 -> TextPrimary
                            distance == 1 -> TextSecondary
                            else -> TextTertiary
                        }
                    )
                }
            }
        }
    }
}