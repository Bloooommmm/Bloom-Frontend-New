package id.ac.binus.bloommts.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.UserProfile
import id.ac.binus.bloommts.domain.calculator.CycleCalculator
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditProfileBottomSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, Int?) -> Unit
) {
    var nickname by rememberSaveable { mutableStateOf(profile.nickname) }
    var duration by rememberSaveable {
        mutableStateOf(profile.usualPeriodLength?.toString().orEmpty())
    }
    val range = CycleCalculator.periodLengthRange
    val days = duration.toIntOrNull()
    val invalidDuration = duration.isNotEmpty() && (days == null || days !in range)
    val changed = nickname.trim() != profile.nickname || days != profile.usualPeriodLength
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun close() {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nickname") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                isError = nickname.isBlank(),
                supportingText = if (nickname.isBlank()) {
                    { Text("Enter a nickname.") }
                } else null
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Usual period length") },
                suffix = { Text(if (days == 1) "day" else "days") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                isError = invalidDuration,
                supportingText = {
                    Text("Enter ${range.first}–${range.last} days or leave blank if unsure.")
                }
            )

            CustomElevatedButton(
                onClick = {
                    onSave(nickname, days)
                    close()
                },
                enabled = changed && nickname.isNotBlank() && !invalidDuration,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }

            TextButton(onClick = ::close) {
                Text("Cancel", color = TextSecondary)
            }
        }
    }
}
