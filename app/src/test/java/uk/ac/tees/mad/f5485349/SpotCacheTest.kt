package uk.ac.tees.mad.f5485349

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SpotCacheTest {
    @get:Rule val tmp = TemporaryFolder()

    private val json =
        """[{"id":1,"name":"A","location":"L","noiseLevel":"Silent","description":"d"}]"""

    @Test fun load_whenNoFile_returnsNull() =
        assertNull(SpotCache(File(tmp.root, "cache.json")).load())

    @Test fun saveThenLoad_returnsTheSpots() {
        val cache = SpotCache(File(tmp.root, "cache.json"))
        cache.save(json)
        assertEquals(1, cache.load()!!.size)
    }

    @Test fun load_brokenFile_returnsNull() {
        val file = File(tmp.root, "cache.json")
        file.writeText("not json")
        assertNull(SpotCache(file).load())
    }
}