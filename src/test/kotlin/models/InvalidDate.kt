package models

import logic.Reference

class InvalidDate (
    @Reference
    val day: Int?,
    val month: Int?,
    val year: Int?
)