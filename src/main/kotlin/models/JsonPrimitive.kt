package models

class JsonPrimitive<T>(
    private var value: T? = null
) : JsonValue() {

    fun getValue(): T? = value

    fun setValue(value: T?) {
        this.value = value
    }

    fun clearValue() {
        this.value = null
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