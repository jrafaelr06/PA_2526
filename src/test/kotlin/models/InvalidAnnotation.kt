package models

import logic.JsonProperty

data class InvalidAnnotation (
    val day: Int,
    val month: Int,
    @JsonProperty("day")
    val year: Int
)