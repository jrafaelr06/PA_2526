package models

import logic.JsonIncludeNull
import logic.JsonOrder

@JsonIncludeNull(false)
data class DontIncludeNull (
    @JsonOrder(3)
    val day : Int?,
    @JsonOrder(2)
    val month : Int?,
    @JsonOrder(1)
    val year: Int?
)