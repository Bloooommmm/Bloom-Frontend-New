package id.ac.binus.bloommts.ui.components.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.components.icon.LearnCategoryIcon
import id.ac.binus.bloommts.ui.components.icon.backgroundColor

@Composable
fun ArticleImage(
    imageUrl: String?,
    category: LearnCategory,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    iconSize: Dp = 36.dp
) {
    var imageLoaded by remember(imageUrl) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(category.backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            LearnCategoryIcon(
                category = category,
                modifier = Modifier.size(iconSize)
            )
        }

        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onSuccess = {
                    imageLoaded = true
                },
                onError = {
                    imageLoaded = false
                }
            )
        }
    }
}