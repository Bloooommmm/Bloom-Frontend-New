package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import id.ac.binus.bloommts.ui.components.icon.displayName
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary

@Composable
fun LearnScreen(
    learnRepository: LearnRepository,
    onArticleClick: (String) -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf<LearnCategory?>(null)
    }

    val filteredArticles = remember(
        searchQuery,
        selectedCategory,
        learnRepository
    ) {
        val category = selectedCategory

        when {
            searchQuery.isBlank() && category == null -> {
                learnRepository.getAllArticles()
            }

            searchQuery.isBlank() && category != null -> {
                learnRepository.getArticlesByCategory(category)
            }

            else -> {
                val searchResults = learnRepository.searchArticles(
                    searchQuery
                )

                if (category == null) {
                    searchResults
                } else {
                    searchResults.filter { article ->
                        article.category == category
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LearnHeader()

            ArticleSearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                }
            )

            CategoryFilterRow(
                selectedCategory = selectedCategory,
                onCategorySelected = {
                    selectedCategory = it
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (filteredArticles.isEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "No articles match your search."
                        } else {
                            "No articles available for this topic yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                items(
                    items = filteredArticles,
                    key = { article -> article.id }
                ) { article ->
                    ArticleCard(
                        article = article,
                        onClick = {
                            onArticleClick(article.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LearnHeader() {
    Text(
        text = "Learn",
        style = MaterialTheme.typography.headlineLarge,
        color = TextPrimary
    )
}

@Composable
private fun ArticleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                text = "Search articles...",
                style = MaterialTheme.typography.bodyLarge,
                color = TextTertiary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MintDark,
            unfocusedBorderColor = Border,
            focusedContainerColor = Surface,
            unfocusedContainerColor = Surface,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = MintDark
        )
    )
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: LearnCategory?,
    onCategorySelected: (LearnCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf<LearnCategory?>(null) +
            LearnCategory.entries

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val isSelected = selectedCategory == category

            FilterChip(
                selected = isSelected,
                onClick = {
                    onCategorySelected(category)
                },
                label = {
                    Text(
                        text = category?.displayName ?: "All",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        }
                    )
                },
                shape = RoundedCornerShape(64.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Surface,
                    labelColor = TextSecondary,
                    selectedContainerColor = MintLight,
                    selectedLabelColor = MintDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Border,
                    selectedBorderColor = Mint,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 1.dp
                )
            )
        }
    }
}