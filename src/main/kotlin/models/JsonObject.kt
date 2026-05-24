package models

import logic.JsonIgnore
import logic.JsonProperty
import logic.toJsonValue
import java.util.UUID
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberProperties

/**
 *  @param[source] description
 */
class JsonObject(
    source : Any
) : JsonValue() {

    private val _id : UUID = UUID.randomUUID()
    private val type : String
    private val properties: MutableMap<String, JsonValue?> = mutableMapOf()

    init {
        val kClass = source::class
        this.type = kClass.simpleName.toString()

        properties[$$"$type"] = JsonPrimitive(this.type)
        for (property in kClass.memberProperties) {
            if (property.hasAnnotation<JsonIgnore>()) {
                continue
            }

            var name = property.name
            if (property.hasAnnotation<JsonProperty>()) {
                name = property.findAnnotation<JsonProperty>()!!.name
            }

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