import logic.ProJson
import models.JsonArray

data class Date (
    val day: Int,
    val month: Int,
    val year: Int
)

data class Task(
    val description: String,
    val deadline: Date?,
    val dependencies: List<Task>
)

fun main() {
    val d = Date(31, 4, 2026)
    val insideTask = Task("inside", d, listOf())
    val task = Task("teste", d, listOf(insideTask))
    val list = listOf(task, task)

    val json = ProJson().toJson(list) as JsonArray
    json.add(task)

    print(json.toString())
}