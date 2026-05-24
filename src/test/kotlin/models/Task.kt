package models

import logic.JsonIgnore

data class Task(
    @JsonIgnore
    val toIgnore: Boolean,
    val description: String,
    val deadline: Date?,
    val dependencies: List<Task>
)
