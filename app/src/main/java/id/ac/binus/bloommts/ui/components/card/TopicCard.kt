package id.ac.binus.bloommts.ui.components.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.theme.Lavender
import id.ac.binus.bloommts.ui.theme.LavenderLight
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.TextPrimary

val LearnCategory.displayName: String
    get() = when (this) {
        LearnCategory.PERIOD_BASICS -> "Period Basics"
        LearnCategory.FIRST_PERIOD -> "First Period"
        LearnCategory.MY_CYCLE -> "My Cycle"
        LearnCategory.HYGIENE_CARE -> "Hygine & Care"
        LearnCategory.BODY_FEELINGS -> "Body & Feelings"
        LearnCategory.HEALTH_SAFETY -> "Health & Safety"
    }

internal val LearnCategory.backgroundColor: Color
    get() = when (this) {
        LearnCategory.PERIOD_BASICS,
        LearnCategory.BODY_FEELINGS -> PinkLight

        LearnCategory.FIRST_PERIOD,
        LearnCategory.HYGIENE_CARE -> MintLight

        LearnCategory.MY_CYCLE,
        LearnCategory.HEALTH_SAFETY -> LavenderLight
    }

private val LearnCategory.iconColor: Color
    get() = when (this) {
        LearnCategory.PERIOD_BASICS,
        LearnCategory.BODY_FEELINGS -> PinkDark

        LearnCategory.FIRST_PERIOD,
        LearnCategory.HYGIENE_CARE -> MintDark

        LearnCategory.MY_CYCLE,
        LearnCategory.HEALTH_SAFETY -> Lavender
    }

@Composable
internal fun TopicIcon(
    category: LearnCategory,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (category) {
        LearnCategory.PERIOD_BASICS -> R.drawable.ic_flow_medium
        LearnCategory.FIRST_PERIOD -> R.drawable.ic_lightbulb
        LearnCategory.MY_CYCLE -> R.drawable.ic_calendar
        LearnCategory.BODY_FEELINGS -> R.drawable.ic_profile
        LearnCategory.HYGIENE_CARE,
        LearnCategory.HEALTH_SAFETY -> null
    }

    if (drawableRes != null) {
        Icon(
            painter = painterResource(drawableRes),
            contentDescription = null,
            tint = category.iconColor,
            modifier = modifier
        )
    } else {
        val icon = when (category) {
            LearnCategory.HYGIENE_CARE -> Icons.Rounded.WaterDrop
            else -> Icons.Rounded.HealthAndSafety
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = category.iconColor,
            modifier = modifier
        )
    }
}

@Composable
fun TopicCard(
    category: LearnCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.semantics {
            selected = isSelected
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = category.backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        border = if (isSelected) {
            BorderStroke(
                width = 2.dp,
                color = category.iconColor
            )
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp)
                .padding(
                    horizontal = 8.dp,
                    vertical = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                8.dp,
                Alignment.CenterVertically
            )
        ) {
            TopicIcon(
                category = category,
                modifier = Modifier.size(28.dp)
            )

            Text(
                text = category.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}