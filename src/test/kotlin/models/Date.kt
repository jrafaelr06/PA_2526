package models

import logic.*

data class Date (
    @JsonIgnoreNull
    val day: Int?,
    @JsonRequired
    val month: Int?,
    @JsonDefault("2026")
    val year: Int?
)