package models

import logic.*
import java.util.UUID
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberProperties

/**
 *  @param[source] description
 */
class JsonObject(
    source : Any,
    private val isFlatten: Boolean = false
) : JsonValue() {

    private val _id : UUID = UUID.randomUUID()
    private val type : String
    private val properties: MutableMap<String, JsonValue?> = mutableMapOf()

    init {
        val kClass = source::class
        this.type = kClass.simpleName.toString()

        for (property in kClass.memberProperties) {
            if (property.hasAnnotation<JsonIgnore>()) {
                continue
            }

            var name = property.name
            val propertyClass = property.returnType.classifier as KClass<*>
            val isFlatten = propertyClass.hasAnnotation<JsonFlatten>()
            if (propertyClass.hasAnnotation<JsonProperty>()) {
                name = propertyClass.findAnnotation<JsonProperty>()!!.name
            }

            if (property.hasAnnotation<JsonProperty>()) {
                name = property.findAnnotation<JsonProperty>()!!.name
            }

            if (properties.containsKey(name)) {
                throw IllegalArgumentException("Property with JsonProperty $name already exists.")
            }

            var value = property.getter.call(source)
            if (value == null) {
                if (property.hasAnnotation<JsonDefault>()) {
                    value = property.findAnnotation<JsonDefault>()!!.value
                }
                else if (property.hasAnnotation<JsonRequired>()) {
                    throw IllegalArgumentException("$name is a required field.")
                }
            }

            val ignoreNull = property.hasAnnotation<JsonIgnoreNull>()
            if (property.hasAnnotation<Reference>() && value != null) {
                if (isPrimitive(value)) {
                    throw IllegalArgumentException("Reference for $name is a primitive.")
                }

                if (value is Iterable<*>) {
                    properties[name] = JsonArray(value, true, ignoreNull)
                }
                else {
                    properties[name] = JsonReference(JsonObject(value))
                }
            }
            else {
                properties[name] = toJsonValue(value, ignoreNull, isFlatten)
            }
        }
    }

    /**
     * @param[key] description
     * @return description
     */
    fun getValue(key: String): JsonValue? {
        return properties[key]
    }

    fun getId(): String {
        return _id.toString()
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

    fun getReferences() : List<JsonReference> {
        val references = arrayListOf<JsonReference>()
        for (property in properties.values) {
            when (property) {
                is JsonReference -> references.add(property)
                is JsonArray -> references.addAll(property.getReferences())
                is JsonObject -> references.addAll(property.getReferences())
            }
        }

        return references
    }

    fun getReferenceId(value : JsonValue) : String? {
        for (property in properties.values) {
            if (property is JsonObject) {
                if (property == value) {
                    return property._id.toString()
                }

                val idReference = property.getReferenceId(value)
                if (idReference != null) {
                    return idReference
                }
            }

            if (property is JsonArray) {
                val idReference = property.getReferenceId(value)
                if (idReference != null) {
                    return idReference
                }
            }
        }

        return null
    }

    fun fillReferences() {
        val references = getReferences()
        for (reference in references) {
            val referenceId = getReferenceId(reference) ?: throw IllegalArgumentException("Invalid Reference.")
            reference.fillId(referenceId)
        }
    }

    /**
     * @param[other] description
     * @return description
     */
    override fun equals(other: Any?) : Boolean {
        if (other == null || other !is JsonObject) {
            return false
        }

        if (type != other.type) {
            return false
        }

        if (properties.size != other.properties.size) {
            return false
        }

        for ((key, value) in properties) {
            if (!other.properties.containsKey(key)) {
                return false
            }

            val otherValue = other.properties[key]
            if (otherValue != value) {
                return false
            }
        }

        return true
    }

    override fun toString(): String {
        return toString(0)
    }

    override fun toString(iteration : Int) : String {
        val indentation = " ".repeat(iteration * 2)

        var valuesToPrint = properties.toMutableMap()
        var prefix = ""
        var postfix = ""
        if (!isFlatten) {
            prefix = "{\n"
            postfix = "\n${indentation}}"
            val objectData = mutableMapOf<String, JsonValue?>(
                $$"$id" to JsonPrimitive(_id.toString()), $$"$type" to JsonPrimitive(type))
            valuesToPrint = (objectData + properties) as MutableMap<String, JsonValue?>
        }

        return valuesToPrint.entries
            .filter { entry -> entry.value?.toPrint() ?: true }
            .joinToString(
                prefix =  prefix,
                postfix = postfix,
                separator = ",\n"
            ) { (key, value) ->
                if (value?.isFlatten() ?: false) {
                    value.toString(iteration)
                }
                else {
                    "$indentation  \"$key\": ${value?.toString(iteration + 1)}"
                }
            }
    }

    override fun toPrint(): Boolean {
        return true
    }

    override fun isFlatten(): Boolean {
        return isFlatten
    }
}