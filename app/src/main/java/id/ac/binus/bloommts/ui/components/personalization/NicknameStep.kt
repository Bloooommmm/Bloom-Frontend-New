
package id.ac.binus.bloommts.ui.components.personalization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Pink
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary

@Composable
fun NicknameStep(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "\uD83D\uDC4B",
            fontSize = 36.sp
        )

        Text(
            text = "What should we call you?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Make Bloom feels more personal. You can change this anytime.",
            fontSize = 14.sp,
            color = TextTertiary,
            lineHeight = 21.sp
        )

        OutlinedTextField(
            value = nickname,
            onValueChange = onNicknameChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            placeholder = {
                Text(
                    text = "Enter your nickname",
                    color = TextTertiary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Pink,
                unfocusedBorderColor = Border,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = Pink
            )

        )
    }
}
