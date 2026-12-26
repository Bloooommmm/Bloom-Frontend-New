package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.components.card.TopicIcon
import id.ac.binus.bloommts.ui.components.card.backgroundColor
import id.ac.binus.bloommts.ui.components.card.displayName
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun ArticleDetailScreen(
    articleId: String,
    learnRepository: LearnRepository,
    onBackClick: () -> Unit
) {
    val article = remember(articleId, learnRepository) {
        learnRepository.getArticleById(articleId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
    ) {
        ArticleTopBar(
            onBackClick = onBackClick
        )

        if (article != null) {
            ArticleContent(
                article = article,
                modifier = Modifier.weight(1f)
            )
        } else {
            Text(
                text = "Article not found.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}

@Composable
private fun ArticleTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "Article",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun ArticleHeader(
    category: LearnCategory
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = category.backgroundColor,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TopicIcon(
            category = category,
            modifier = Modifier.size(64.dp)
        )

        Text(
            text = category.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun ArticleContent(
    article: LearnArticle,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    var sourceError by remember(article.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ArticleHeader(
            category = article.category
        )

        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = "${article.readingTime} min read",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Text(
            text = article.description,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )

        HorizontalDivider(
            color = Border,
            thickness = 1.dp
        )

        Text(
            text = article.content,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp,
            color = TextPrimary
        )

        HorizontalDivider(
            color = Border,
            thickness = 1.dp
        )

        Text(
            text = "Source & Reference",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        CustomElevatedButton(
            onClick = {
                sourceError = false

                try {
                    uriHandler.openUri(article.sourceUrl)
                } catch (exception: IllegalArgumentException) {
                    sourceError = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Mint,
            shadowColor = MintDark,
            contentColor = Surface,
            height = 48.dp,
            shadowDepth = 4.dp
        ) {
            Text("View Source")

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        if (sourceError) {
            Text(
                text = "Unable to open this reference.",
                style = MaterialTheme.typography.bodyMedium,
                color = PinkDark
            )
        }
    }
}