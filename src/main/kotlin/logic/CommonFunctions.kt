package logic

import models.JsonArray
import models.JsonObject
import models.JsonPrimitive
import models.JsonValue

fun toJsonValue(value : Any?) : JsonValue? {
    return when (value) {
        null -> JsonPrimitive<Any?>(null)

        is String,
        is Boolean,
        is Number -> JsonPrimitive(value)

        is Iterable<*> -> JsonArray(value)

        else -> JsonObject(value)
    }
}

fun isPrimitive(value: Any?): Boolean {
    return value == null ||
            value is String ||
            value is Number ||
            value is Boolean ||
            value is Char
}