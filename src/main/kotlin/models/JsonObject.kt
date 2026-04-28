package models

class JsonObject : JsonValue() {
    fun getValue(key: String): Any? {
        return null
    }

    fun setProperty(key: String, value: JsonValue) : Int {
        return 0
    }
}