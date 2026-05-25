package logic

@Target(AnnotationTarget.PROPERTY, AnnotationTarget.CLASS)
annotation class JsonProperty(val name: String)

@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnore

@Target(AnnotationTarget.PROPERTY)
annotation class JsonDefault(val value: String)

@Target(AnnotationTarget.PROPERTY)
annotation class JsonRequired

@Target(AnnotationTarget.CLASS)
annotation class JsonIncludeNull(val includeNull: Boolean)

@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnoreNull

@Target(AnnotationTarget.PROPERTY)
annotation class JsonOrder(val order: Int)

@Target(AnnotationTarget.CLASS)
annotation class JsonFlatten

@Target(AnnotationTarget.PROPERTY)
annotation class JsonUpperCase

@Target(AnnotationTarget.PROPERTY)
annotation class JsonLowerCase

@Target(AnnotationTarget.PROPERTY)
annotation class JsonReference
