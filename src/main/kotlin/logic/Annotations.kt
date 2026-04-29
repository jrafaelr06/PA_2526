package logic

@Target(AnnotationTarget.PROPERTY)
annotation class JsonProperty(val name: String)

@Target(AnnotationTarget.PROPERTY)
annotation class Ignore()
