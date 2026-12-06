package model

data class Bodies(
    val id: Int,
    val scanId: Int,
    val filename: String,
    val extension: String,
    val path: String,
    val fileSize: Long,
    val fileHash: String
)