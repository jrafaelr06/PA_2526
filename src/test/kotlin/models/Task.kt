package models

import logic.Ignore

data class Task(
    @Ignore
    val toIgnore: Boolean,
    val description: String,
    val deadline: Date?,
    val dependencies: List<Task>
)
