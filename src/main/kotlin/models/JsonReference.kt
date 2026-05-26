package models

class JsonReference(
    val reference: JsonObject
) : JsonValue() {
    private var referenceId : String = ""

    fun fillId(id : String) {
        referenceId = id
    }

    override fun toString() : String {
        return $$"{ \"$ref\": \"$$referenceId\" }"
    }

    override fun toString(iteration : Int) : String {
        return toString()
    }

    override fun toPrint(): Boolean {
        return true
    }

    override fun isFlatten(): Boolean {
        return false
    }
}