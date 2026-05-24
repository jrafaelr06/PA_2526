package models

import logic.*

data class Date (
    val day: Int,
    @JsonRequired
    val month: Int?,
    @JsonDefault("2026")
    @JsonIgnoreNull
    val year: Int?
)