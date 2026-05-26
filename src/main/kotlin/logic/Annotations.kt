package logic

/**
 * Defines a custom JSON property name for a class or property.
 *
 * When applied to a property, this annotation overrides the default property
 * name used during JSON conversion. When applied to a class, it can be used
 * to define the JSON property name associated with that class when it is used
 * as a property type.
 *
 * @param name custom name to use in the generated JSON structure.
 */
@Target(AnnotationTarget.PROPERTY, AnnotationTarget.CLASS)
annotation class JsonProperty(val name: String)

/**
 * Indicates that a property should be ignored during JSON conversion.
 *
 * Properties annotated with [JsonIgnore] are skipped and are not included
 * in the generated JSON object.
 */
@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnore

/**
 * Defines a default value for a property when its value is null.
 *
 * If the annotated property has a null value during JSON conversion, the
 * provided default [value] is used instead.
 *
 * @param value default value to use when the property value is null.
 */
@Target(AnnotationTarget.PROPERTY)
annotation class JsonDefault(val value: String)

/**
 * Indicates that a property is required during JSON conversion.
 *
 * If the annotated property has a null value, the conversion process should
 * throw an exception instead of producing a JSON value.
 */
@Target(AnnotationTarget.PROPERTY)
annotation class JsonRequired

/**
 * Indicates that a null property should be omitted from the generated JSON.
 *
 * When a property annotated with [JsonIgnoreNull] has a null value, it is
 * not included when the JSON structure is printed.
 */
@Target(AnnotationTarget.PROPERTY)
annotation class JsonIgnoreNull

/**
 * Indicates that a class should be flattened when converted to JSON.
 *
 * When a class annotated with [JsonFlatten] is used as a property type,
 * its properties are printed directly into the parent JSON object instead
 * of being nested inside a separate JSON object.
 */
@Target(AnnotationTarget.CLASS)
annotation class JsonFlatten

/**
 * Indicates that a property should be represented as a JSON reference.
 *
 * Properties annotated with [Reference] are converted into JsonReference
 * values instead of being fully embedded as nested JSON objects. This is
 * useful for representing relationships between objects while avoiding
 * duplicated object structures.
 */
@Target(AnnotationTarget.PROPERTY)
annotation class Reference
