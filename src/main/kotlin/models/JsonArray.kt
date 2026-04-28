package models

class JsonArray : JsonValue() {
    fun add(element: JsonValue) {}

    fun remove(index: Int) : JsonValue? {
        return null
    }

    fun remove(action: (JsonValue?) -> Boolean) : List<JsonValue?> {
        return listOf()
    }

    fun drop() : JsonValue? {
        return null
    }
}