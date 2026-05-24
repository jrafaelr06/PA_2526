package models

import logic.JsonFlatten
import logic.JsonIncludeNull
import logic.JsonProperty

@JsonIncludeNull(false)
class EventTest (
    val title: String,
    @JsonProperty("startDate")
    val date : Date?,
    val wrongName: ClassWithDifferentName
)
