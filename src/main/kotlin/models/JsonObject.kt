package models

import logic.*
import java.util.UUID
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberProperties

/**
 * Represents a JSON object created from a Kotlin object.
 *
 * This class uses reflection to inspect the properties of the provided [source]
 * object and convert them into JSON-compatible values. It supports several
 * custom annotations, such as [JsonIgnore], [JsonProperty], [JsonDefault],
 * [JsonRequired], [JsonIgnoreNull], [Reference], and [JsonFlatten], to control
 * how object properties are converted, named, ignored, flattened, or referenced.
 *
 * Each JSON object is assigned a unique identifier and stores the original
 * Kotlin class name as its type. These metadata fields are included in the
 * textual JSON representation unless the object is marked as flattened.
 *
 * @param source object from which the JSON object will be created.
 * @param isFlatten indicates whether this object should be printed without
 * enclosing object metadata and braces when converted to a string.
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
     * Retrieves the JSON value associated with the given property key.
     *
     * @param key name of the property to retrieve.
     * @return the [JsonValue] associated with the given key, or `null` if the
     * property does not exist or its value is null.
     */
    fun getValue(key: String): JsonValue? {
        return properties[key]
    }

    /**
     * Returns the unique identifier of this JSON object.
     *
     * @return string representation of the object's UUID.
     */
    fun getId(): String {
        return _id.toString()
    }

    /**
     * Adds or updates a property in the JSON object.
     *
     * @param key name of the property to add or update.
     * @param value value to associate with the property.
     */
    fun setProperty(key: String, value: Any?) {
        properties[key] = toJsonValue(value)
    }

    /**
     * Removes a property from the JSON object.
     *
     * @param key name of the property to remove.
     * @return the removed [JsonValue], or `null` if the property does not exist
     * or its value was null.
     */
    fun removeProperty(key: String) : JsonValue? {
        return properties.remove(key)
    }

    /**
     * Retrieves all JSON references contained in this object.
     *
     * The search is performed recursively across nested [JsonObject] and
     * [JsonArray] values.
     *
     * @return list of [JsonReference] instances found within the object.
     */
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

    /**
     * Searches for the identifier of the object that matches the given value.
     *
     * The search is performed recursively through nested JSON objects and arrays.
     * If the provided [value] matches a nested [JsonObject], that object's
     * identifier is returned.
     *
     * @param value JSON value whose object identifier should be found.
     * @return identifier of the matching object, or `null` if no matching object
     * is found.
     */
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

    /**
     * Fills all JSON references contained in this object.
     *
     * This method retrieves all [JsonReference] instances and attempts to assign
     * the identifier of the corresponding referenced object to each reference.
     *
     * @throws IllegalArgumentException if a reference cannot be matched with an
     * existing object in the JSON structure.
     */
    fun fillReferences() {
        val references = getReferences()
        for (reference in references) {
            val referenceId = getReferenceId(reference) ?: throw IllegalArgumentException("Invalid Reference.")
            reference.fillId(referenceId)
        }
    }

    /**
     * Compares this JSON object with another object.
     *
     * Two JSON objects are considered equal when they have the same type,
     * the same number of properties, the same property keys, and equal
     * values for each property.
     *
     * @param other object to compare with this JSON object.
     * @return `true` if both objects are considered equal; otherwise, `false`.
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

    /**
     * Converts this JSON object into its textual representation.
     *
     * @return string representation of the JSON object.
     */
    override fun toString(): String {
        return toString(0)
    }

    /**
     * Converts this JSON object into a formatted textual representation.
     *
     * When the object is not flattened, the output includes the object metadata
     * fields `$id` and `$type`, followed by the converted properties. When the
     * object is flattened, only its properties are printed, without enclosing
     * braces or metadata.
     *
     * Properties whose values return `false` from [JsonValue.toPrint] are omitted.
     * Nested values are formatted according to the current indentation level.
     *
     * @param iteration current indentation level.
     * @return formatted string representation of the JSON object.
     */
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

    /**
     * Indicates whether this JSON object should be included when printing.
     *
     * @return always `true`.
     */
    override fun toPrint(): Boolean {
        return true
    }

    /**
     * Indicates whether this JSON object should be represented in flattened form.
     *
     * @return `true` if this object is flattened; otherwise, `false`.
     */
    override fun isFlatten(): Boolean {
        return isFlatten
    }
}