
package id.ac.binus.bloommts.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.theme.Background
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bloom Logo
            Image(
                painter = painterResource(id = R.drawable.bloom_logo_text),
                contentDescription = "Bloom",
                modifier = Modifier
                    .height(24.dp)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(0.7f))

            // Login Illustration
            Image(
                painter = painterResource(id = R.drawable.login_illustration),
                contentDescription = "Bloom illustration",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2.4f)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Headline
            Text(
                text = "Your journey starts here!",
                color = TextPrimary,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subheadline
            Text(
                text = "Track your cycle and understand more about yourself with Bloom.",
                color = TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 23.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.weight(0.8f))

            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
            }

            // Google Sign-In Button
            CustomElevatedButton(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Surface,
                contentColor = TextPrimary,
                shadowColor = Border,
                outlineColor = Border,
                height = 60.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google",
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = "Sign in with Google",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary.copy(alpha = 0.75f)
                )
            }
        }
    }
}
