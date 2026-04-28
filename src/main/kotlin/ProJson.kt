import models.JsonArray
import models.JsonObject
import models.JsonValue

class ProJson {

    fun toJson(obj: Any): JsonValue {
        return when (obj) {
            is Iterable<*> -> JsonArray(obj)
            else -> JsonObject(obj)
        }
    }
}