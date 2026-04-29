import models.Date
import models.Event
import models.JsonObject
import models.JsonPrimitive
import models.Task
import org.junit.Assert
import org.junit.Test

class JsonObjectTest {
    @Test
    fun testTryGetNonExistingProperty() {
        val d = Date(31, 4, 2026)

        val json = JsonObject(d)
        val value = json.getValue("days")

        Assert.assertNull(value)
    }

    @Test
    fun testSetNewProperty() {
        val newValue = 360

        val d = Date(31, 4, 2026)
        val insideTask = Task(false, "inside", d, listOf())
        val task = Task(false, "teste", d, listOf(insideTask))

        val jsonObject = JsonObject(task)
        jsonObject.setProperty("duration", newValue)
        val primitive = jsonObject.getValue("duration") as JsonPrimitive<*>
        val value = primitive.getValue()

        Assert.assertEquals(newValue, value)
    }

    @Test
    fun testSetExistingProperty() {
        val newValue = 28

        val d = Date(31, 4, 2026)

        val jsonObject = JsonObject(d)
        jsonObject.setProperty("day", newValue)
        val primitive = jsonObject.getValue("day") as JsonPrimitive<*>
        val value = primitive.getValue()

        Assert.assertEquals(newValue, value)
    }

    @Test
    fun testAddToNestedObject() {
        val newValue = 10

        val d = Date(31, 4, 2026)
        val event = Event("festa", d)

        val jsonObject = JsonObject(event)
        val nestedObject = jsonObject.getValue("startDate") as JsonObject
        nestedObject.setProperty("day", newValue)
        val nestedObjectAgain = jsonObject.getValue("startDate") as JsonObject
        val nestedPrimitive = nestedObjectAgain.getValue("day") as JsonPrimitive<*>
        val result = nestedPrimitive.getValue()

        Assert.assertEquals(newValue, result)
    }

    @Test
    fun testRemovePropertyObject() {
        val d = Date(31, 4, 2026)

        val jsonObject = JsonObject(d)
        jsonObject.removeProperty("day")
        val value = jsonObject.getValue("day")

        Assert.assertEquals(null, value)
    }
}