import java.io.Serializable

data class Location(
    val id: Int,
    val address: String?,
    val latitude: Double,
    val longitude: Double
) : Serializable