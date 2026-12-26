package id.ac.binus.bloommts.data.model

data class LearnArticle(
    val id: String,
    val title: String,
    val description: String,
    val category: LearnCategory,
    val content: String,
    val sourceUrl: String,
    val imageUrl: String? = null
)