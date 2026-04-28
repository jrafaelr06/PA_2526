import com.sun.jdi.PrimitiveValue
import models.Date
import models.Event
import models.JsonArray
import models.JsonObject
import models.JsonPrimitive
import models.Task
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.InputStream

class InitialTest {
    private fun getExpectedResult(fileName: String): String {
        val inputStream: InputStream = File("src/test/kotlin/expectedResults/${fileName}.json").inputStream()
        var inputString = inputStream.bufferedReader().use { it.readText() }
        inputStream.close()

        // While prettify doesn't work
        inputString = inputString.replace(Regex("""(\r\n)|\n|\t|\s"""), "")
        return inputString
    }

    @Test
    fun testGetPrimitiveValue() {
        val primitive = JsonPrimitive(12)
        val value = primitive.getValue()

        Assert.assertEquals(12, value)
    }

    @Test
    fun testSetPrimitiveValue() {
        val primitive = JsonPrimitive(12)
        primitive.setValue(1)
        val value = primitive.getValue()

        Assert.assertEquals(1, value)
    }

    @Test
    fun testClearPrimitiveValue() {
        val primitive = JsonPrimitive(12)
        primitive.clearValue()
        val value = primitive.getValue()

        Assert.assertNull(value)
    }

    @Test
    fun testPrintObject() {
        val d = Date(31, 4, 2026)
        val json = ProJson().toJson(d::class) as JsonObject

        val expectedResult = getExpectedResult("TestPrintObject")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testPrintArray() {
        val values = listOf(1, 2, 3, 4)
        val json = ProJson().toJson(values::class) as JsonArray

        val expectedResult = getExpectedResult("TestPrintArray")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testPrintArrayWithNull() {
        val values = listOf(1, 2, null, 4)
        val json = ProJson().toJson(values::class) as JsonArray

        val expectedResult = getExpectedResult("TestPrintArrayWithNull")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testComplexObject() {
        val d = Date(31, 4, 2026)
        val event = Event("Party", d)

        val json = ProJson().toJson(event::class) as JsonObject

        val expectedResult = getExpectedResult("TestComplexObject")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testObjectWithList() {
        val d = Date(31, 4, 2026)
        val insideTask = Task("inside", d, listOf())
        val task = Task("teste", d, listOf(insideTask))

        val json = ProJson().toJson(task::class) as JsonObject

        val expectedResult = getExpectedResult("TestObjectWithList")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testListWithObject() {
        val d = Date(31, 4, 2026)
        val insideTask = Task("inside", d, listOf())
        val task = Task("teste", d, listOf(insideTask))
        val list = listOf(task, task)

        val json = ProJson().toJson(list::class) as JsonObject

        val expectedResult = getExpectedResult("TestListWithObject")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testSetNewProperty() {
        val d = Date(31, 4, 2026)
        val insideTask = Task("inside", d, listOf())
        val task = Task("teste", d, listOf(insideTask))

        val json = ProJson().toJson(task::class) as JsonObject
        var property = JsonPrimitive(360)
        val result = json.setProperty("duration", property)

        val expectedResult = getExpectedResult("TestSetNewProperty")
        Assert.assertEquals(expectedResult, json.toString())
        Assert.assertEquals(1, result)
    }

    @Test
    fun testSetExistingProperty() {
        val d = Date(31, 4, 2026)

        val json = ProJson().toJson(d::class) as JsonObject
        var property = JsonPrimitive(28)
        val result = json.setProperty("day", property)

        val expectedResult = getExpectedResult("TestSetExistingProperty")
        Assert.assertEquals(expectedResult, json.toString())
        Assert.assertEquals(0, result)
    }

    @Test
    fun testGetProperty() {
        val d = Date(31, 4, 2026)

        val json = ProJson().toJson(d::class) as JsonObject
        val value = json.getValue("day") as Int

        Assert.assertEquals(d.day, value)
    }

    @Test
    fun testTryGetUnexistingProperty() {
        val d = Date(31, 4, 2026)

        val json = ProJson().toJson(d::class) as JsonObject
        val value = json.getValue("days") as Int

        Assert.assertNull(value)
    }

    @Test
    fun testSetObjectProperty() {
        val d = Date(31, 4, 2026)
        val nextDate = Date(31, 4, 2027)

        val json = ProJson().toJson(d::class) as JsonObject
        val nextJson = ProJson().toJson(nextDate::class) as JsonObject
        val result = json.setProperty("nextDate", nextJson)

        val expectedResult = getExpectedResult("TestSetObjectProperty")
        Assert.assertEquals(expectedResult, json.toString())
        Assert.assertEquals(0, result)
    }

    @Test
    fun testSetListProperty() {
        val d = Date(31, 4, 2026)
        val list = listOf(d, d)

        val json = ProJson().toJson(d::class) as JsonObject
        val jsonList = ProJson().toJson(list::class) as JsonArray
        val result = json.setProperty("nextDate", jsonList)

        val expectedResult = getExpectedResult("TestSetListProperty")
        Assert.assertEquals(expectedResult, json.toString())
        Assert.assertEquals(0, result)
    }

    @Test
    fun testAddToList() {
        val values = listOf(1, 2, null, 4)
        val json = ProJson().toJson(values::class) as JsonArray
        var property = JsonPrimitive(28)

        json.add(property)

        val expectedResult = getExpectedResult("TestAddToList")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testDrop() {
        val values = listOf(1, 2, null, 4)
        val json = ProJson().toJson(values::class) as JsonArray

        json.remove(2)

        val expectedResult = getExpectedResult("TestDrop")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testRemovePropertyWithIndex() {
        val values = listOf(1, 2, null, 4)
        val json = ProJson().toJson(values::class) as JsonArray

        json.remove(2)

        val expectedResult = getExpectedResult("TestRemovePropertyWithIndex")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testRemovePropertyWithLambda() {
        val values = listOf(1, 2, null, 4)
        val json = ProJson().toJson(values::class) as JsonArray

        json.remove { it == null }

        val expectedResult = getExpectedResult("TestRemovePropertyWithLambda")
        Assert.assertEquals(expectedResult, json.toString())
    }
}