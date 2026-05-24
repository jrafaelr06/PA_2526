package models

import logic.JsonIncludeNull

@JsonIncludeNull(true)
data class IncludeNull (
    val day : Int?,
    val month : Int?,
    val year : Int?
)