import models.ClassWithDifferentName
import models.Date
import models.EventTest
import models.EventWithReference
import models.InvalidDate
import models.JsonArray
import models.JsonObject
import models.Task
import models.TaskWithReference
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.InputStream

class ReferencesTest {
    private fun getExpectedResult(fileName: String): String {
        val inputStream: InputStream = File("src/test/kotlin/expectedResults/${fileName}.json").inputStream()
        val inputString = inputStream.bufferedReader().use { it.readText() }
        inputStream.close()
        return inputString
    }

    fun normalizeJsonIds(json: String): String {
        val idMap = mutableMapOf<String, String>()
        var counter = 1

        val regex = Regex("""("\$(?:id|ref)"\s*:\s*")([^"]+)(")""")

        return regex.replace(json) { match ->
            val prefix = match.groupValues[1]
            val originalId = match.groupValues[2]
            val suffix = match.groupValues[3]

            val newId = idMap.getOrPut(originalId) {
                counter++.toString()
            }

            "$prefix$newId$suffix"
        }
    }

    @Test
    fun testListOfListReference() {
        val d1 = Date(30, 2, 2026)
        val d2 = Date(31,4,2026)
        val t1 = TaskWithReference(false, "T1", d1, emptyList())
        val t2 = TaskWithReference(false, "T2", d2, emptyList())
        val t3 = TaskWithReference(false, "T3", null, listOf(t1, t2))
        val all = listOf(t1, t2, t3)

        val json = ProJson().toJson(all) as JsonArray

        val expectedResult = getExpectedResult("TestListOfListReference")
        Assert.assertEquals(expectedResult, normalizeJsonIds(json.toString()))
    }

    @Test
    fun testEmptyListReference() {
        val d = Date(30, 2, 2026)
        val t = TaskWithReference(false, "T1", d, emptyList())
        val json = ProJson().toJson(t) as JsonObject

        val expectedResult = getExpectedResult("TestEmptyListReference")
        Assert.assertEquals(expectedResult, normalizeJsonIds(json.toString()))
    }

    @Test
    fun testObjectReference() {
        val d = Date(30, 2, 2026)
        val w = EventWithReference("differentName", d, null)
        val e = EventWithReference("test", d, w)
        val all = listOf(w, e)
        val json = ProJson().toJson(all) as JsonArray

        val expectedResult = getExpectedResult("TestObjectReference")
        Assert.assertEquals(expectedResult, normalizeJsonIds(json.toString()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidReference() {
        val d = InvalidDate(30, 2, 2026)
        JsonObject(d)
    }
}