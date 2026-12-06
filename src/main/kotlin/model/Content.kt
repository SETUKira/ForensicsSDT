package model

data class Content(
    val id: Int,
    val extractedTxt: String,
    val extractionMethod: String,
    val processedAt: String
)