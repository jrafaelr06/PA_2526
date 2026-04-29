import models.JsonArray

data class DateAux (
    val day: Int,
    val month: Int,
    val year: Int
)

data class TaskAux (
    val description: String,
    val deadline: DateAux?,
    val dependencies: List<TaskAux>
)

fun main() {
    val d = DateAux(31, 4, 2026)
    val insideTask = TaskAux("inside", d, listOf())
    val task = TaskAux("teste", d, listOf(insideTask))
    val list = listOf(task, task)

    val json = ProJson().toJson(list) as JsonArray
    json.add(task)

    print(json.toString())
}