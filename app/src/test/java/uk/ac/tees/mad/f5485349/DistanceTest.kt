package uk.ac.tees.mad.f5485349

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DistanceTest {
    @Test fun samePoint_isZero() =
        assertEquals(0.0, distanceMeters(54.57, -1.23, 54.57, -1.23), 0.001)

    @Test fun oneDegreeOfLatitude_isAbout111km() =
        assertEquals(111195.0, distanceMeters(0.0, 0.0, 1.0, 0.0), 500.0)

    @Test fun formatDistance_shortInMetres() = assertEquals("150 m", formatDistance(150.0))

    @Test fun formatDistance_longInKm() = assertEquals("1.5 km", formatDistance(1500.0))

    @Test fun spotWithoutCoordinates_hasNoDistance() {
        val spot = Spot(9, "No coords", "X", "Quiet", "d")
        assertNull(distanceToSpot(spot, 54.57, -1.23))
    }
}