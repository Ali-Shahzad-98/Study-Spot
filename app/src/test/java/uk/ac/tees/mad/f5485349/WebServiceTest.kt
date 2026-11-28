package uk.ac.tees.mad.f5485349

import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Test

class WebServiceTest {
    private val sample = """
        [{"id":1,"name":"A","location":"L1","noiseLevel":"Silent","description":"d1"},
         {"id":2,"name":"B","location":"L2","noiseLevel":"Loud","description":"d2"}]
    """.trimIndent()

    @Test fun parseSpots_validJson_returnsAllSpots() {
        val spots = parseSpots(sample)
        assertEquals(2, spots.size)
        assertEquals("B", spots[1].name)
    }

    @Test fun parseSpots_emptyArray_returnsEmptyList() =
        assertEquals(0, parseSpots("[]").size)

    @Test(expected = JSONException::class)
    fun parseSpots_brokenJson_throws() { parseSpots("not json") }

    @Test fun parseSpots_readsCoordinates() {
        val json = """[{"id":1,"name":"A","location":"L","noiseLevel":"Silent","description":"d","latitude":54.5,"longitude":-1.2}]"""
        val spot = parseSpots(json)[0]
        assertEquals(54.5, spot.latitude!!, 0.0001)
        assertEquals(-1.2, spot.longitude!!, 0.0001)
    }

    @Test fun parseSpots_missingCoordinates_areNull() {
        val spot = parseSpots(sample)[0]
        assertEquals(null, spot.latitude)
    }
}