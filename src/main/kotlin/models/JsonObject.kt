package models

import kotlin.reflect.full.memberProperties

/**
 *  @param[source] description
 */
class JsonObject(
    source : Any
) : JsonValue() {

    private val properties: MutableMap<String, JsonValue?> = mutableMapOf()

    init {
        val kClass = source::class

        properties[$$"$type"] = JsonPrimitive(kClass.simpleName.toString())
        for (property in kClass.memberProperties) {
            val name = property.name
            val value = property.getter.call(source)

            properties[name] = toJsonValue(value)
        }
    }

    /**
     * @param[key] description
     * @return description
     */
    fun getValue(key: String): JsonValue? {
        return properties[key]
    }

    /**
     * @param[key] description
     */
    fun setProperty(key: String, value: Any?) {
        properties[key] = toJsonValue(value)
    }

    /**
     * @param[key] description
     * @return removed value
     */
    fun removeProperty(key: String) : JsonValue? {
        return properties.remove(key)
    }

    private fun toJsonValue(value : Any?) : JsonValue? {
        return when (value) {
            null -> JsonPrimitive<Any?>(null)

            is String,
            is Boolean,
            is Number -> JsonPrimitive(value)

            is Iterable<*> -> JsonArray(value)

            else -> JsonObject(value)
        }
    }

    override fun toString(): String {
        return toString(0)
    }

    override fun toString(iteration : Int) : String {
        val indentation = " ".repeat(iteration * 2)

        return properties.entries.joinToString(
            prefix =  "{\n",
            postfix = "\n${indentation}}",
            separator = ",\n"
        ) { (key, value) ->
            "$indentation  \"$key\": ${value?.toString(iteration + 1)}"
        }
    }
}