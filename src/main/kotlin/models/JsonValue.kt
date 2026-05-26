package models

abstract class JsonValue() {
    abstract fun toString(iteration: Int): String
    abstract fun toPrint() : Boolean
    abstract fun isFlatten() : Boolean
}