import models.JsonObject
import models.JsonValue
import kotlin.reflect.KClass

class ProJson {

    private var contextObject: JsonValue? = null

    init {
        // Construir isto tudo
    }

    fun toJson(clazz: KClass<*>): JsonValue {
        return JsonObject();
    }

    override fun toString(): String {
        return ""
    }
}