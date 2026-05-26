package models

/**
 * Represents a primitive JSON value.
 *
 * This class is used to store simple values that can be directly represented
 * in JSON, such as strings, numbers, booleans, or null values. The stored value
 * may be updated, retrieved, cleared, and converted into its textual JSON
 * representation.
 *
 * @param T type of the primitive value stored by this class.
 * @param value initial value to be stored.
 * @param ignoreIfNull indicates whether this value should be ignored during
 * printing when it is null.
 */
class JsonPrimitive<T>(
    private var value: T? = null,
    private val ignoreIfNull: Boolean = false
) : JsonValue() {

    /**
     * Retrieves the current primitive value.
     *
     * @return the currently stored value, or `null` if no value is set.
     */
    fun getValue(): T? = value

    /**
     * Updates the primitive value.
     *
     * @param newValue new value to store.
     */
    fun setValue(newValue: T?) {
        value = newValue
    }

    /**
     * Clears the primitive value.
     *
     * After this method is called, the stored value becomes `null`.
     */
    fun clearValue() {
        value = null
    }

    /**
     * Compares this primitive JSON value with another object.
     *
     * Two [JsonPrimitive] instances are considered equal when their stored
     * values are equal.
     *
     * @param other object to compare with this primitive value.
     * @return `true` if both primitive values are equal; otherwise, `false`.
     */
    override fun equals(other: Any?): Boolean {
        if (other !is JsonPrimitive<*>) return false
        return value == other.value
    }

    /**
     * Converts the primitive value into its JSON textual representation.
     *
     * Strings are enclosed in quotation marks, null values are represented as
     * `null`, and all other values are converted using their default string
     * representation.
     *
     * @return JSON textual representation of the primitive value.
     */
    override fun toString() : String {
        return when (value) {
            null -> "null"
            is String -> "\"${value}\""
            else -> value.toString()
        }
    }

    /**
     * Converts the primitive value into its JSON textual representation.
     *
     * The [iteration] parameter is ignored because primitive values do not
     * require indentation.
     *
     * @param iteration current indentation level.
     * @return JSON textual representation of the primitive value.
     */
    override fun toString(iteration : Int) : String {
        return toString()
    }

    /**
     * Indicates whether this primitive value should be included when printing.
     *
     * If [ignoreIfNull] is true and the stored value is null, this method
     * returns `false`.
     *
     * @return `true` if the value should be printed; otherwise, `false`.
     */
    override fun toPrint(): Boolean {
        return !(ignoreIfNull && value == null)
    }

    /**
     * Indicates whether this primitive value should be represented in flattened form.
     *
     * @return always `false`.
     */
    override fun isFlatten(): Boolean {
        return false
    }
}