package logic

import models.JsonArray
import models.JsonObject
import models.JsonPrimitive
import models.JsonValue

fun toJsonValue(value : Any?, ignoreNull : Boolean = false, isFlatten : Boolean = false) : JsonValue? {
    return when (value) {
        null -> JsonPrimitive<Any?>(null, ignoreNull)

        is String,
        is Boolean,
        is Number -> JsonPrimitive(value, ignoreNull)

        is Iterable<*> -> JsonArray(value, ignoreNull)

        else -> JsonObject(value, isFlatten)
    }
}

fun isPrimitive(value: Any?): Boolean {
    return value == null ||
            value is String ||
            value is Number ||
            value is Boolean ||
            value is Char
}