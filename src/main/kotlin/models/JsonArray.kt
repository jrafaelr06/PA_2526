package models

import logic.toJsonValue

/**
 * Represents a JSON array composed of a list of JSON values.
 *
 * This class stores multiple values converted into [JsonValue] instances.
 * It also supports the creation of JSON references when [toReferences] is enabled.
 * The class provides methods to add, retrieve, remove values, and fill internal
 * references contained within the JSON structure.
 *
 * @param list initial collection of elements to include in the JSON array.
 * @param toReferences indicates whether list elements should be converted into JSON
 * references using [JsonReference].
 * @param ignoreIfNull indicates whether the array should be ignored during printing
 * when it is empty.
 */
class JsonArray(
    list : Iterable<Any?>,
    toReferences : Boolean = false,
    private val ignoreIfNull : Boolean = false
) : JsonValue() {
    private val valuesList : ArrayList<JsonValue?> = arrayListOf()

    init {
        list.forEach {
            if (toReferences && it != null) {
                valuesList.add(JsonReference(JsonObject(it)))
            }
            else {
                valuesList.add(toJsonValue(it))
            }
        }
    }

    /**
     * Adds a new element to the JSON array.
     *
     * @param element element to add to the array.
     */
    fun add(element: Any?) {
        valuesList.add(toJsonValue(element))
    }

    /**
     * Retrieves the JSON value at the specified position.
     *
     * @param index index of the desired value.
     * @return the JSON value at the specified index, or `null` if it does not exist.
     */
    fun get(index : Int) : JsonValue? {
        return try {
            valuesList[index]
        } catch (_ : Exception) {
            null
        }
    }

    /**
     * Removes the JSON value at the specified position.
     *
     * @param index index of the value to remove.
     * @return the removed JSON value.
     * @throws IndexOutOfBoundsException if the specified index does not exist.
     */
    fun remove(index: Int) : JsonValue? {
        return valuesList.removeAt(index)
    }

    /**
     * Removes all values that satisfy the given condition.
     *
     * @param action predicate function used to determine which values should be removed.
     * @return `true` if at least one value was removed; otherwise, `false`.
     */
    fun remove(action: (JsonValue?) -> Boolean) : Boolean {
        return valuesList.removeIf(action)
    }

    /**
     * Removes the last value from the JSON array.
     *
     * @return the removed last JSON value.
     * @throws NoSuchElementException if the array is empty.
     */
    fun removeLast() : JsonValue? {
        return valuesList.removeLast()
    }

    /**
     * Retrieves all JSON references contained in the array.
     *
     * @return list of JSON references in the array.
     */
    fun getReferences() : List<JsonReference> {
        val references = ArrayList<JsonReference>()
        for (value in valuesList) {
            when (value) {
                is JsonReference -> references.add(value)
                is JsonArray -> references.addAll(value.getReferences())
                is JsonObject -> references.addAll(value.getReferences())
            }
        }

        return references
    }

    /**
     * Searches for the identifier associated with a given JSON value.
     *
     * @param value JSON value whose identifier should be retrieved.
     * @return the identifier associated with the value, or `null` if it is not found.
     */
    fun getReferenceId(value : JsonValue) : String? {
        for (element in valuesList) {
            if (element is JsonObject) {
                if (element == value) {
                    return element.getId()
                }

                val idReference = element.getReferenceId(value)
                if (idReference != null) {
                    return idReference
                }
            }

            if (element is JsonArray) {
                val idReference = element.getReferenceId(value)
                if (idReference != null) {
                    return idReference
                }
            }
        }

        return null
    }

    /**
     * Fills all JSON references contained in the array.
     *
     * @throws IllegalArgumentException if any reference does not correspond
     * to an existing object in the JSON structure.
     */
    fun fillReferences() {
        val references = getReferences()
        for (reference in references) {
            val referenceId = getReferenceId(reference.reference) ?: throw IllegalArgumentException("Invalid Reference.")
            reference.fillId(referenceId)
        }
    }

    /**
     * Compares this JSON array with another object.
     *
     * Two JSON arrays are considered equal when they have the same number
     * of elements and the same values, regardless of order.
     *
     * @param other object to compare with this array.
     * @return `true` if the objects are considered equal; otherwise, `false`.
     */
    override fun equals(other: Any?): Boolean {
        if (other !is JsonArray) {
            return false
        }

        return valuesList.size == other.valuesList.size
                && valuesList.toSet() == other.valuesList.toSet()
    }

    /**
     * Converts the JSON array into its textual representation.
     *
     * @return textual representation of the JSON array.
     */
    override fun toString() : String {
        return toString(0)
    }

    /**
     * Converts the JSON array into a formatted textual representation.
     *
     * The formatting takes into account the received indentation level,
     * allowing nested arrays to be represented in a readable way.
     *
     * @param iteration current indentation level.
     * @return formatted textual representation of the JSON array.
     */
    override fun toString(iteration : Int): String {
        if (valuesList.count() == 0) { return "[]" }

        val indentation = " ".repeat(iteration * 2)

        return valuesList
            .joinToString(
                prefix = "[\n",
                postfix = "\n$indentation]",
                separator = ",\n"
            ) { value -> "$indentation  ${ value?.toString(iteration + 1)}" }
    }

    /**
     * Indicates whether the array should be included when printing.
     *
     * @return `true` if the array should be printed; otherwise, `false`.
     */
    override fun toPrint(): Boolean {
        return !(ignoreIfNull && valuesList.isEmpty())
    }

    /**
     * Indicates whether the JSON array should be represented in a flattened form.
     *
     * @return always `false`.
     */
    override fun isFlatten(): Boolean {
        return false
    }
}