import models.ClassWithDifferentName
import models.Date
import models.DontIncludeNull
import models.Event
import models.EventTest
import models.IncludeNull
import models.InvalidAnnotation
import models.InvalidUse
import models.JsonObject
import models.JsonPrimitive
import models.Task
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.InputStream

class AnnotationsTest {
    private fun getExpectedResult(fileName: String): String {
        val inputStream: InputStream = File("src/test/kotlin/expectedResults/${fileName}.json").inputStream()
        val inputString = inputStream.bufferedReader().use { it.readText() }
        inputStream.close()
        return inputString
    }

    @Test
    fun testIgnoreAnnotation() {
        val deadline = Date(1, 1, 2027)
        val task = Task(false, "teste", deadline, emptyList())
        val json = JsonObject(task)
        val primitive = json.getValue("toIgnore")

        Assert.assertNull(primitive)
    }

    @Test
    fun testJsonPropertyAnnotation() {
        val date = Date(1, 1, 2027)
        val event = Event("teste", date)
        val json = JsonObject(event)
        val jsonObject = json.getValue("startDate") as JsonObject
        val primitive = jsonObject.getValue("day") as JsonPrimitive<*>
        val value = primitive.getValue()

        Assert.assertEquals(1, value)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testJsonPropertyInvalidAnnotation() {
        val invalidAnnotation = InvalidAnnotation(1, 1, 2027)
        JsonObject(invalidAnnotation)
    }

    @Test
    fun testJsonPropertyForClassAnnotation() {
        val date = Date(1, 1, 2027)
        val classWithDifferentName = ClassWithDifferentName("example")
        val event = EventTest("test", date, classWithDifferentName)
        val json = JsonObject(event)
        val notNullObject = json.getValue("test")
        val nullObject = json.getValue("wrongName")

        Assert.assertNotNull(notNullObject)
        Assert.assertNull(nullObject)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testJsonPropertyForClassInvalidAnnotation() {
        val classWithDifferentName = ClassWithDifferentName("example")
        val invalidAnnotation = InvalidUse("test", classWithDifferentName)
        JsonObject(invalidAnnotation)
    }

    @Test
    fun testJsonDefaultAnnotation() {
        val date = Date(1, 1, null)
        val json = JsonObject(date)
        val primitive = json.getValue("year") as JsonPrimitive<*>
        val value = primitive.getValue()

        Assert.assertEquals("2026", value)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testJsonRequiredAnnotation() {
        val date = Date(1, null, null)
        JsonObject(date)
    }

    // JsonIncludeNull
    @Test
    fun testJsonIncludeNullTrueAnnotation() {
        val date = IncludeNull(1, null, null)
        val json = JsonObject(date)

        val expectedResult = getExpectedResult("TestIncludeNull")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testJsonIncludeNullFalseAnnotation() {
        val date = DontIncludeNull(1, null, null)
        val json = JsonObject(date)

        val expectedResult = getExpectedResult("TestDontIncludeNull")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testJsonIgnoreNullAnnotation() {
        val date = Date(null, 2, null)
        val json = JsonObject(date)

        val expectedResult = getExpectedResult("TestIgnoreNull")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testJsonOrderAnnotation() {
        val date = DontIncludeNull(1, 1, 1999)
        val json = JsonObject(date)

        val expectedResult = getExpectedResult("TestIgnoreNull")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testJsonFlattenAnnotation() {
        val classWithDifferentName = ClassWithDifferentName("example")
        val date = Date(1, 1, 1999)
        val eventTest = EventTest("test", date, classWithDifferentName)
        val json = JsonObject(eventTest)

        val expectedResult = getExpectedResult("TestFlatten")
        Assert.assertEquals(expectedResult, json.toString())
    }

    @Test
    fun testJsonUpperCaseAnnotation() {
        val testString = "EXAMple"
        val date = Date(1, 1, 1999)
        val event = Event(testString, date)
        val json = JsonObject(event)
        val primitive = json.getValue("name") as JsonPrimitive<*>
        val value = primitive.getValue()

        Assert.assertEquals(testString.lowercase(), value)
    }

    // JsonLowerCase
}