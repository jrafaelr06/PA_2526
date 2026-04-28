import models.JsonArray
import models.JsonPrimitive
import org.junit.Assert
import org.junit.Test

class JsonArrayTest {
    @Test
    fun testAddToList() {
        val newValue = 28
        val values = listOf(1, 2, null, 4)
        val json = JsonArray(values)
        json.add(newValue)

        val primitive = json.get(4) as JsonPrimitive<*>

        Assert.assertEquals(newValue, primitive.getValue())
    }

    @Test
    fun testRemoveLast() {
        val values = listOf(1, 2, null, 4)

        val json = JsonArray(values)
        json.removeLast()

        Assert.assertEquals(null, json.get(3))
    }

    @Test
    fun testRemovePropertyWithIndex() {
        val values = listOf(1, 2, null, 4)
        val json = JsonArray(values)
        json.remove(2)
        val primitive = json.get(2) as JsonPrimitive<*>

        Assert.assertEquals(4, primitive.getValue())
    }

    @Test
    fun testRemovePropertyWithLambda() {
        val values = listOf(1, 2, null, 4)
        val json = JsonArray(values)

        json.remove { it is JsonPrimitive<*> && it.getValue() == 2 }

        Assert.assertEquals(null, json.get(3))
    }
}