package models

import logic.toJsonValue

/**
 * @param[list] description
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
     * @param[element] description
     */
    fun add(element: Any?) {
        valuesList.add(toJsonValue(element))
    }

    /**
     * @param[index] index of the wanted value
     * @return if found returns correspondent value else returns null
     */
    fun get(index : Int) : JsonValue? {
        return try {
            valuesList[index]
        } catch (_ : Exception) {
            null
        }
    }

    /**
     * @param[index] description
     * @return removed object
     */
    fun remove(index: Int) : JsonValue? {
        return valuesList.removeAt(index)
    }

    /**
     * @param[action] description
     * @return true if any object removed
     */
    fun remove(action: (JsonValue?) -> Boolean) : Boolean {
        return valuesList.removeIf(action)
    }

    /**
     * @return removed value
     */
    fun removeLast() : JsonValue? {
        return valuesList.removeLast()
    }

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

    fun fillReferences() {
        val references = getReferences()
        for (reference in references) {
            val referenceId = getReferenceId(reference.reference) ?: throw IllegalArgumentException("Invalid Reference.")
            reference.fillId(referenceId)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (other !is JsonArray) {
            return false
        }

        return valuesList.size == other.valuesList.size
                && valuesList.toSet() == other.valuesList.toSet()
    }

    override fun toString() : String {
        return toString(0)
    }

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

    override fun toPrint(): Boolean {
        return !(ignoreIfNull && valuesList.isEmpty())
    }

    override fun isFlatten(): Boolean {
        return false
    }
}