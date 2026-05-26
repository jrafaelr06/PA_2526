package models

import logic.JsonProperty

class EventTest (
    val title: String,
    @JsonProperty("startDate")
    val date : Date?,
    val wrongName: ClassWithDifferentName
)
