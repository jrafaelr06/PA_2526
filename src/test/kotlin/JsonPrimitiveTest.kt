import models.Date
import models.JsonObject
import models.JsonPrimitive
import org.junit.Assert
import org.junit.Test

class JsonPrimitiveTest {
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
    fun testGetProperty() {
        val d = Date(31, 4, 2026)

        val jsonObject = JsonObject(d)
        val jsonPrimitiveValue = jsonObject.getValue("day") as JsonPrimitive<*>
        val value = jsonPrimitiveValue.getValue()

        Assert.assertEquals(d.day, value)
    }
}