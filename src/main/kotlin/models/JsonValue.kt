package models

abstract class JsonValue {
    abstract val ignoreIfNull : Boolean
    abstract fun toString(iteration: Int): String
}