package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.card.QuickHelpCard
import id.ac.binus.bloommts.ui.components.card.RecommendedArticleCard
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    learnRepository: LearnRepository
) {
    val recommendedArticle = remember(learnRepository) {
        learnRepository.getArticleById(
            "first-period-preparation"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        LearnHeader()

        QuickHelpCard(
            onClick = {
                // TODO: Open quick help
            }
        )

        Text(
            text = "Recommended for You",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        if (recommendedArticle != null) {
            RecommendedArticleCard(
                title = recommendedArticle.title,
                description = recommendedArticle.description,
                readingTime = recommendedArticle.readingTime,
                onReadClick = {
                    // TODO: Open article detail
                }
            )
        } else {
            Text(
                text = "No recommended article available.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Text(
            text = "Explore Topics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Myth or Fact",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun LearnHeader() {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Learn",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary
        )

        Text(
            text = "let's discover more together!",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}