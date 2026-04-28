package models

abstract class JsonValue {
    abstract fun toString(iteration: Int): String
}