package app.dreamjar.model

data class Dream(
    val id: Int,
    val name: String,
    val target: Int,
    val saved: Int,
    val targetDate: String? = null
)
