package models

import logic.JsonFlatten
import logic.JsonProperty

@JsonFlatten
@JsonProperty("test")
data class ClassWithDifferentName(
    val name: String
)