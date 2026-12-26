package id.ac.binus.bloommts.ui.components.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.theme.Lavender
import id.ac.binus.bloommts.ui.theme.LavenderLight
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight

val LearnCategory.displayName: String
    get() = when (this) {
        LearnCategory.PERIOD_BASICS -> "Period Basics"
        LearnCategory.MY_CYCLE -> "My Cycle"
        LearnCategory.SELF_CARE -> "Self-Care"
        LearnCategory.BODY_FEELINGS -> "Body & Feelings"
    }

internal val LearnCategory.backgroundColor: Color
    get() = when (this) {
        LearnCategory.PERIOD_BASICS -> PinkLight
        LearnCategory.MY_CYCLE -> LavenderLight
        LearnCategory.SELF_CARE -> MintLight
        LearnCategory.BODY_FEELINGS -> PinkLight
    }

private val LearnCategory.iconColor: Color
    get() = when (this) {
        LearnCategory.PERIOD_BASICS -> PinkDark
        LearnCategory.MY_CYCLE -> Lavender
        LearnCategory.SELF_CARE -> MintDark
        LearnCategory.BODY_FEELINGS -> PinkDark
    }

@Composable
internal fun LearnCategoryIcon(
    category: LearnCategory,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (category) {
        LearnCategory.PERIOD_BASICS -> R.drawable.ic_flow_medium
        LearnCategory.MY_CYCLE -> R.drawable.ic_calendar
        LearnCategory.BODY_FEELINGS -> R.drawable.ic_profile
        LearnCategory.SELF_CARE -> null
    }

    if (drawableRes != null) {
        Icon(
            painter = painterResource(drawableRes),
            contentDescription = null,
            tint = category.iconColor,
            modifier = modifier
        )
    } else {
        Icon(
            imageVector = Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = category.iconColor,
            modifier = modifier
        )
    }
}