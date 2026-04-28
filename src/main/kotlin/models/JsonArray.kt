package models

class JsonArray(list : Iterable<Any?>) : JsonValue() {
    private val valuesList : ArrayList<JsonValue?> = arrayListOf()

    init {
        list.forEach { valuesList.add(toJsonValue(it)) }
    }

    fun add(element: Any?) {
        valuesList.add(toJsonValue(element))
    }

    fun get(index : Int) : JsonValue? {
        return try {
            valuesList[index]
        } catch (_ : Exception) {
            null
        }
    }

    fun remove(index: Int) : JsonValue? {
        return valuesList.removeAt(index)
    }

    fun remove(action: (JsonValue?) -> Boolean) : Boolean {
        return valuesList.removeIf(action)
    }

    fun removeLast() : JsonValue? {
        return valuesList.removeLast()
    }

    private fun toJsonValue(value : Any?) : JsonValue? {
        return when (value) {
            null -> JsonPrimitive<Any?>(null)

            is String,
            is Boolean,
            is Number -> JsonPrimitive(value)

            is Iterable<*> -> JsonArray(value)

            else -> JsonObject(value)
        }
    }

    override fun toString() : String {
        return toString(0)
    }

    override fun toString(iteration : Int): String {
        if (valuesList.count() == 0) {return "[]"}

        val indentation = " ".repeat(iteration * 2)

        return valuesList.joinToString(
            prefix = "[\n",
            postfix = "\n${indentation}]",
            separator = ",\n"
        ) { value -> "$indentation  ${ value?.toString(iteration + 1)}" }
    }
}