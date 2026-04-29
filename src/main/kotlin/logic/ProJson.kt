package logic

import models.JsonArray
import models.JsonObject
import models.JsonValue

/**
 *
 */
class ProJson {

    /**
     * @param[obj] description
     */
    fun toJson(obj: Any): JsonValue {
        return when (obj) {
            is Iterable<*> -> JsonArray(obj)
            else -> JsonObject(obj)
        }
    }
}