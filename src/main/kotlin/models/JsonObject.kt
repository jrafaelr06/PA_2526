package models

import logic.JsonDefault
import logic.JsonIgnore
import logic.JsonIgnoreNull
import logic.JsonProperty
import logic.JsonRequired
import logic.toJsonValue
import java.util.UUID
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberProperties

/**
 *  @param[source] description
 */
class JsonObject(
    source : Any,
    override val ignoreIfNull : Boolean = false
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
            val propertyClass = property.returnType.classifier as KClass<*>
            if (propertyClass.hasAnnotation<JsonProperty>()) {
                name = propertyClass.findAnnotation<JsonProperty>()!!.name
            }

            if (property.hasAnnotation<JsonProperty>()) {
                name = property.findAnnotation<JsonProperty>()!!.name
            }

            if (properties.containsKey(name)) {
                throw IllegalArgumentException("Property with JsonProperty $name already exists.")
            }

            var ignoreIfNull = property.hasAnnotation<JsonIgnoreNull>()

            var value = property.getter.call(source)
            if (value == null) {
                if (property.hasAnnotation<JsonDefault>()) {
                    value = property.findAnnotation<JsonDefault>()!!.value
                }
                else if (property.hasAnnotation<JsonRequired>()) {
                    throw IllegalArgumentException("$name is a required field.")
                }
            }

            properties[name] = toJsonValue(value, ignoreIfNull)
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

    /**
     * @param[other] description
     * @return description
     */
    override fun equals(other: Any?) : Boolean {
        if (other == null || other !is JsonObject) {
            return false
        }

        return properties == other.properties
    }

    override fun toString(): String {
        return toString(0)
    }

    override fun toString(iteration : Int) : String {
        val indentation = " ".repeat(iteration * 2)

        return properties.entries
            .joinToString(
                prefix =  "{\n",
                postfix = "\n${indentation}}",
                separator = ",\n"
            ) { (key, value) ->
                "$indentation  \"$key\": ${value?.toString(iteration + 1)}"
            }
    }
}