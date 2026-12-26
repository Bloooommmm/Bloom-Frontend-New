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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

private val DateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

@Composable
fun ProfileScreen(
        repository: CycleRepository,
        onLogoutClick: () -> Unit
    ) {
    val viewModel = viewModel { ProfileViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.profile
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable{
        mutableStateOf(false)
    }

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
            email = profile.email,
            onEditClick = { showEditor = true }
        )

        CycleDetails(uiState)

        LogoutButton (
            onLogoutClick = {
                showLogoutDialog = true
            }
        )
    }

    if (showEditor && profile != null) {
        EditProfileBottomSheet(
            profile = profile,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveProfile
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = Surface,
            title = {
                Text(
                    text = "Log out?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out of Bloom?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    }
                ) {
                    Text(
                        text = "Log Out",
                        color = PinkDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileHeader(
    nickname: String,
    email: String,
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
                    text = email,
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

@Composable
private fun LogoutButton(
    onLogoutClick: () -> Unit
) {
    Button(
        onClick = onLogoutClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PinkLight,
            contentColor = PinkDark
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "Log Out",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun formatDays(days: Int) = if (days == 1) "1 day" else "$days days"
