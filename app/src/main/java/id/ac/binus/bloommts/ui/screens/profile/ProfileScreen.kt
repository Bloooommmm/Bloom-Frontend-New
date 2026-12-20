package id.ac.binus.bloommts.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Lavender
import id.ac.binus.bloommts.ui.theme.LavenderLight
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

@Composable
fun ProfileScreen(repository: CycleRepository) {
    val viewModel = viewModel { ProfileViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.profile
    var showEditor by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("My Profile", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)

        if (profile == null) {
            Text("No profile available.", color = TextSecondary)
            return@Column
        }

        ProfileHeader(profile.nickname)
        CycleDetails(uiState)

        CustomElevatedButton(
            onClick = { showEditor = true },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Pink,
            shadowColor = PinkDark
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Edit Profile")
        }
    }

    if (showEditor && profile != null) {
        EditProfileBottomSheet(
            profile = profile,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveProfile
        )
    }
}

@Composable
private fun ProfileHeader(nickname: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PinkLight, RoundedCornerShape(24.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_profile),
            contentDescription = null,
            tint = Surface,
            modifier = Modifier
                .size(88.dp)
                .drawWithContent {
                    val radius = size.width * 0.18f
                    repeat(8) { petal ->
                        rotate(petal * 45f) {
                            drawCircle(Pink, radius, Offset(center.x, radius))
                        }
                    }
                    drawContent()
                    val eye = Offset(size.width * 0.1f, 0f)
                    drawCircle(Pink, 3.dp.toPx(), center - eye)
                    drawCircle(Pink, 3.dp.toPx(), center + eye)
                }
        )
        Text(
            text = nickname,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CycleDetails(state: ProfileUiState) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(1.dp, Border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("My Cycle", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        CycleDetailRow(
            icon = Icons.Rounded.WaterDrop,
            tint = PinkDark,
            background = PinkLight,
            label = "Usual period length",
            value = state.profile?.usualPeriodLength?.let(::formatDays) ?: "Not set"
        )
        HorizontalDivider(color = Border)
        CycleDetailRow(
            icon = Icons.Rounded.Loop,
            tint = MintDark,
            background = MintLight,
            label = "Average cycle length",
            value = state.averageCycleLength?.let(::formatDays) ?: "Not enough data"
        )
        HorizontalDivider(color = Border)
        CycleDetailRow(
            icon = Icons.Rounded.DateRange,
            tint = Lavender,
            background = LavenderLight,
            label = "Last period started",
            value = state.lastPeriodStart?.format(DateFormatter) ?: "Not logged"
        )
    }
}

@Composable
private fun CycleDetailRow(
    icon: ImageVector,
    tint: Color,
    background: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(40.dp)
                .background(background, CircleShape)
                .padding(10.dp)
        )
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}

private fun formatDays(days: Int) = if (days == 1) "1 day" else "$days days"
