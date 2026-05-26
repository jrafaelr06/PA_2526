package models

/**
 * Represents a JSON reference to another [JsonObject].
 *
 * This class is used to create reference-based relationships between JSON
 * objects. Instead of printing the full referenced object, it prints a JSON
 * reference containing the identifier of the target object.
 *
 * @param reference JSON object referenced by this instance.
 */
class JsonReference(
    val reference: JsonObject
) : JsonValue() {
    private var referenceId : String = ""

    /**
     * Assigns the identifier of the referenced JSON object.
     *
     * @param id identifier to associate with this reference.
     */
    fun fillId(id : String) {
        referenceId = id
    }

    /**
     * Converts this reference into its JSON textual representation.
     *
     * @return JSON textual representation of this reference.
     */
    override fun toString() : String {
        return $$"{ \"$ref\": \"$$referenceId\" }"
    }

    /**
     * Converts this reference into its JSON textual representation.
     *
     * The [iteration] parameter is ignored because references are printed
     * in a single-line format and do not require indentation.
     *
     * @param iteration current indentation level.
     * @return JSON textual representation of this reference.
     */
    override fun toString(iteration : Int) : String {
        return toString()
    }

    /**
     * Indicates whether this reference should be included when printing.
     *
     * @return always `true`.
     */
    override fun toPrint(): Boolean {
        return true
    }

    /**
     * Indicates whether this reference should be represented in flattened form.
     *
     * @return always `false`.
     */
    override fun isFlatten(): Boolean {
        return false
    }
}