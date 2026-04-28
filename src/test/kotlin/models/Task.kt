package models

data class Task(
    val description: String,
    val deadline: Date?,
    val dependencies: List<Task>
)
