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
}