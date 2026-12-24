package id.ac.binus.bloommts.ui.screens.profile

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.ui.components.sheets.EditProfileBottomSheet
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Lavender
import id.ac.binus.bloommts.ui.theme.LavenderLight
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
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
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("My Profile", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)

        if (profile == null) {
            Text("No profile available.", color = TextSecondary)
            return@Column
        }

        ProfileHeader(
            nickname = profile.nickname,
            onEditClick = { showEditor = true }
        )

        CycleDetails(uiState)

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
private fun ProfileHeader(
    nickname: String,
    onEditClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(1.dp, Border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.profile_avatar),
                contentDescription = "Profile Avatar",
                modifier = Modifier.size(96.dp),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = nickname,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "your.email@gmail.com",
                    fontSize = 13.sp,
                    color = TextTertiary
                )
            }
        }

        Button(
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(64.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Mint,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Edit Profile",
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Edit Profile",
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun CycleDetails(state: ProfileUiState) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(1.dp, Border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text (
            text = "My Cycle",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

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
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(48.dp)
                .background(background, CircleShape)
                .padding(12.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
    }
}

private fun formatDays(days: Int) = if (days == 1) "1 day" else "$days days"
