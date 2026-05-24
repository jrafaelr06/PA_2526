package models

import logic.JsonLowerCase
import logic.JsonProperty

data class Event (
    @JsonLowerCase
    val title: String,
    @JsonProperty("startDate")
    val date : Date
)