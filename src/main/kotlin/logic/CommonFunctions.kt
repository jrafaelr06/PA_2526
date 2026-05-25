package logic

import models.JsonArray
import models.JsonObject
import models.JsonPrimitive
import models.JsonValue

fun toJsonValue(value : Any?, ignoreIfNull : Boolean = false) : JsonValue? {
    return when (value) {
        null -> JsonPrimitive<Any?>(null, ignoreIfNull)

        is String,
        is Boolean,
        is Number -> JsonPrimitive(value, ignoreIfNull)

        is Iterable<*> -> JsonArray(value, ignoreIfNull)

        else -> JsonObject(value, ignoreIfNull)
    }
}