package id.ac.binus.bloommts.data.model

data class LearnArticle(
    val id: String,
    val title: String,
    val description: String,
    val category: LearnCategory,
    val readingTime: Int,
    val content: String,
    val sourceUrl: String
)