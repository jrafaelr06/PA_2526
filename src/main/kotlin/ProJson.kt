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
        if (obj is Iterable<*>) {
            val objArray = JsonArray(obj)
            objArray.fillReferences()
            return objArray
        }
        else {
            val objJson = JsonObject(obj)
            objJson.fillReferences()
            return objJson
        }
    }
}