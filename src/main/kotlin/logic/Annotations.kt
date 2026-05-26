package logic

@Target(AnnotationTarget.PROPERTY, AnnotationTarget.CLASS)
annotation class JsonProperty(val name: String)

@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnore

@Target(AnnotationTarget.PROPERTY)
annotation class JsonDefault(val value: String)

@Target(AnnotationTarget.PROPERTY)
annotation class JsonRequired

@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnoreNull

@Target(AnnotationTarget.CLASS)
annotation class JsonFlatten

@Target(AnnotationTarget.PROPERTY)
annotation class Reference
