package models

import logic.JsonProperty

data class Event (
    val title: String,
    @JsonProperty("startDate")
    val date : Date
)