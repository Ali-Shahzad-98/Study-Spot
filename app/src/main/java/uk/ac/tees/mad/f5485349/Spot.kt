package uk.ac.tees.mad.f5485349

data class Spot(
    val id: Int,
    val name: String,
    val location: String,
    val noiseLevel: String,
    val description: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

/** Sample data: used for tests and as backup when the web service fails. */
object SpotRepository {
    private val spots = listOf(
        Spot(1, "Library Quiet Floor", "Main Library, Level 3", "Silent", "Individual desks, power sockets.", 54.5716, -1.2340),
        Spot(2, "Student Hub Cafe", "Student Hub", "Loud", "Good for group work and coffee.", 54.5710, -1.2352),
        Spot(3, "Science Atrium", "Science Building", "Moderate", "Bright, open space with tables.", 54.5722, -1.2360),
        Spot(4, "Computer Lab B", "Business Building", "Quiet", "PCs available, bookable.", 54.5705, -1.2330)
    )

    fun getAll(): List<Spot> = spots
    fun getById(id: Int): Spot? = spots.find { it.id == id }
}