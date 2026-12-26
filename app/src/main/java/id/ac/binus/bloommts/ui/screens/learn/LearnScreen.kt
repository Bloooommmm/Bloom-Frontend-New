package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.card.ArticleCard
import id.ac.binus.bloommts.ui.components.card.QuickHelpCard
import id.ac.binus.bloommts.ui.components.card.RecommendedArticleCard
import id.ac.binus.bloommts.ui.components.card.TopicCard
import id.ac.binus.bloommts.ui.components.card.displayName
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    learnRepository: LearnRepository,
    onArticleClick: (String) -> Unit
) {
    val recommendedArticle = remember(learnRepository) {
        learnRepository.getArticleById(
            "first-period-preparation"
        )
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf<LearnCategory?>(null)
    }

    val filteredArticles = remember(
        selectedCategory,
        learnRepository
    ) {
        val category = selectedCategory

        if (category == null) {
            learnRepository.getAllArticles()
        } else {
            learnRepository.getArticlesByCategory(category)
        }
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
                    onArticleClick(recommendedArticle.id)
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

        TopicGrid(
            selectedCategory = selectedCategory,
            onCategoryClick = { category ->
                selectedCategory = if (selectedCategory == category) {
                    null
                } else {
                    category
                }
            }
        )

        Text(
            text = selectedCategory?.displayName ?: "All Articles",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        if (filteredArticles.isEmpty()) {
            Text(
                text = "No articles available for this topic yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            filteredArticles.forEach { article ->
                ArticleCard(
                    article = article,
                    onClick = {
                        onArticleClick(article.id)
                    }
                )
            }
        }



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
    }
}

@Composable
private fun TopicGrid(
    selectedCategory: LearnCategory?,
    onCategoryClick: (LearnCategory) -> Unit
) {
    val columns = 3

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LearnCategory.entries
            .chunked(columns)
            .forEach { categories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    categories.forEach { category ->
                        TopicCard(
                            category = category,
                            isSelected = category == selectedCategory,
                            onClick = {
                                onCategoryClick(category)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    repeat(columns - categories.size) {
                        Spacer(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
    }
}