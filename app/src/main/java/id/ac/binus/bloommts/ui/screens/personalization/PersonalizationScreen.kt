package id.ac.binus.bloommts.ui.screens.personalization

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.components.personalization.LastPeriodStep
import id.ac.binus.bloommts.ui.components.personalization.NicknameStep
import id.ac.binus.bloommts.ui.components.personalization.PeriodDurationStep
import id.ac.binus.bloommts.ui.components.personalization.PeriodJourneyStep
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextSecondary
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import id.ac.binus.bloommts.ui.theme.TextTertiary

@Composable
fun PersonalizationScreen(
    viewModel: PersonalizationViewModel,
    onComplete: (PersonalizationUiState) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .padding(24.dp)
    ) {

        PersonalizationProgressBar(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Step content
        Box(
            modifier = Modifier.weight(1f)
        ) {
            when (uiState.currentStep) {
                0 -> NicknameStep(
                    nickname = uiState.nickname,
                    onNicknameChange = viewModel::updateNickname
                )

                1 -> PeriodJourneyStep(
                    selectedValue = uiState.hasStartedPeriod,
                    onValueSelected = viewModel::updateHasStartedPeriod
                )

                2 -> LastPeriodStep(
                    startDate = uiState.lastPeriodStartDate,
                    onStartDateChange = viewModel::updateLastPeriodStartDate
                )

                3 -> PeriodDurationStep(
                    selectedDuration = uiState.usualPeriodLength,
                    onDurationSelected = viewModel::updateUsualPeriodLength
                )
            }
        }

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.currentStep > 0) {
                IconButton(
                    onClick = viewModel::previousStep,
                    modifier = Modifier
                        .size(54.dp)
                        .border(
                            width = 1.5.dp,
                            color = Border,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous step",
                        tint = TextTertiary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (uiState.isLastStep) {
                        onComplete(uiState)
                    } else {
                        viewModel.nextStep()
                    }
                },
                enabled = viewModel.canContinue(),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = Color.White,
                    disabledContainerColor = PinkLight,
                    disabledContentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                    disabledElevation = 0.dp
                )
            ) {
                Text(
                    text = if (uiState.isLastStep) "Get Started" else "Continue",
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun PersonalizationProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(totalSteps) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .background(
                        color = if (index <= currentStep) Pink else Border.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(50.dp)
                    )
            )
        }
    }
}