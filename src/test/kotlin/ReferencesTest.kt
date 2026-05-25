import models.ClassWithDifferentName
import models.Date
import models.EventTest
import models.InvalidDate
import models.JsonArray
import models.JsonObject
import models.Task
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

    @Test
    fun testListOfListReference() {
        val d1 = Date(30, 2, 2026)
        val d2 = Date(31,4,2026)
        val t1 = Task(false, "T1", d1, emptyList())
        val t2 = Task(false, "T2", d2, emptyList())
        val t3 = Task(false, "T3", null, listOf(t1, t2))
        val all = listOf(t1, t2, t3)

        val json = JsonArray(all)

        val expectedResult = getExpectedResult("TestListOfListReference")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testEmptyListReference() {
        val d = Date(30, 2, 2026)
        val t = Task(false, "T1", d, emptyList())
        val json = JsonObject(t)

        val expectedResult = getExpectedResult("TestEmptyListReference")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testObjectReference() {
        val d = Date(30, 2, 2026)
        val w = ClassWithDifferentName("diferenteName")
        val e = EventTest("test", d, w)
        val json = JsonObject(e)

        val expectedResult = getExpectedResult("TestObjectReference")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidReference() {
        val d = InvalidDate(30, 2, 2026)
        JsonObject(d)
    }
}