package models

/**
 * @param[T] description
 */
class JsonPrimitive<T>(
    private var value: T? = null,
    private val ignoreIfNull: Boolean = false
) : JsonValue() {

    /**
     * @return description
     */
    fun getValue(): T? = value

    /**
     * @param[newValue] description
     */
    fun setValue(newValue: T?) {
        value = newValue
    }

    /**
     * Set primitive value to null
     */
    fun clearValue() {
        value = null
    }

    override fun equals(other: Any?): Boolean {
        if (other !is JsonPrimitive<*>) return false
        return value == other.value
    }

    override fun toString() : String {
        return when (value) {
            null -> "null"
            is String -> "\"${value}\""
            else -> value.toString()
        }
    }

    override fun toString(iteration : Int) : String {
        return toString()
    }

    override fun toPrint(): Boolean {
        return !(ignoreIfNull && value == null)
    }

    override fun isFlatten(): Boolean {
        return false
    }
}