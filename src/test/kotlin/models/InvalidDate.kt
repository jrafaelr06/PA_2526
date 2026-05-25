package models

import logic.JsonReference

class InvalidDate (
    @JsonReference
    val day: Int?,
    val month: Int?,
    val year: Int?
)