import models.JsonArray
import models.JsonObject
import models.JsonValue

/**
 * Provides a simple interface for converting Kotlin objects into JSON values.
 *
 * This class acts as the main entry point for the JSON conversion process.
 * It determines whether the provided object should be converted into a
 * [JsonArray] or a [JsonObject], fills any references found in the resulting
 * JSON structure, and returns the corresponding [JsonValue].
 */
class ProJson {

    /**
     * Converts the given object into a JSON value.
     *
     * @param obj object to convert into a JSON value.
     * @return a [JsonArray] if [obj] is an iterable object; otherwise, a [JsonObject].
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