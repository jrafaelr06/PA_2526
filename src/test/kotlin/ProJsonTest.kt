import models.Date
import models.Event
import models.JsonArray
import models.JsonObject
import models.Task
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.InputStream

class ProJsonTest {
    private fun getExpectedResult(fileName: String): String {
        val inputStream: InputStream = File("src/test/kotlin/expectedResults/${fileName}.json").inputStream()
        val inputString = inputStream.bufferedReader().use { it.readText() }
        inputStream.close()
        return inputString
    }

    private fun cleanIdFromJson(json: String) : String {
        val regex = Regex("(?m)^\\h*\"\\\$id\"\\h*:\\h*\"[^\"]*\",?\\h*(?:\\R)?")
        return json.replace(regex, "")
    }

    @Test
    fun testComplexObject() {
        val d = Date(31, 4, 2026)
        val event = Event("Party", d)

        val json = ProJson().toJson(event) as JsonObject

        val expectedResult = getExpectedResult("TestComplexObject")
        Assert.assertEquals(expectedResult, cleanIdFromJson(json.toString()))
    }

    @Test
    fun testObjectWithList() {
        val d = Date(31, 4, 2026)
        val insideTask = Task(false, "inside", d, listOf())
        val task = Task(false, "teste", d, listOf(insideTask))

        val json = ProJson().toJson(task) as JsonObject

        val expectedResult = getExpectedResult("TestObjectWithList")
        Assert.assertEquals(expectedResult, cleanIdFromJson(json.toString()))
    }

    @Test
    fun testListWithObject() {
        val d = Date(31, 4, 2026)
        val insideTask = Task(false, "inside", d, listOf())
        val task = Task(false, "teste", d, listOf(insideTask))
        val list = listOf(task, task)

        val json = ProJson().toJson(list) as JsonArray

        val expectedResult = getExpectedResult("TestListWithObject")
        Assert.assertEquals(expectedResult, cleanIdFromJson(json.toString()))
    }
}