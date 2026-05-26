package models

data class InvalidUse(
    val test : String,
    val wrongName : ClassWithDifferentName
)