package models

import kotlin.reflect.KClass

class JsonObject() : JsonValue() {
    private var key : String? = null
    // private var primitives : MutableSet<JsonPrimitive> = setOf<JsonPrimitive>().toMutableSet()

    init {

    }

    fun getValue(key: String): Any? {
        return null
    }

    fun setProperty(key: String, value: JsonValue) : Int {
        return 0
    }
}