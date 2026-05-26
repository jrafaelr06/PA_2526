package models

import logic.Reference

class EventWithReference (
    val title: String,
    val date : Date?,
    @Reference
    val event: EventWithReference?
)