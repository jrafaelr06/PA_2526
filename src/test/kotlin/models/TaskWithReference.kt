package models

import logic.JsonIgnore
import logic.Reference

data class TaskWithReference(
    @JsonIgnore
    val toIgnore: Boolean,
    val description: String,
    val deadline: Date?,
    @Reference
    val dependencies: List<TaskWithReference>
)
