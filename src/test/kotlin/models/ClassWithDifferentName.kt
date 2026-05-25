package models

import logic.JsonFlatten
import logic.JsonProperty
import logic.JsonUpperCase

@JsonFlatten
@JsonProperty("test")
data class ClassWithDifferentName(
    @JsonUpperCase
    val name: String
)