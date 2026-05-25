package models

/**
 * @param[T] description
 */
class JsonPrimitive<T>(
    private var value: T? = null,
    override val ignoreIfNull: Boolean = false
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
}