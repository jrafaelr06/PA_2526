# ProJson

ProJson is a lightweight Kotlin library for converting Kotlin objects into JSON-like structures.

It uses reflection and custom annotations to transform object properties into JSON values, supporting primitives, arrays, nested objects, ignored fields, default values, required fields, flattened objects, and object references.

## Features

- Convert Kotlin objects into JSON objects
- Convert iterable collections into JSON arrays
- Support primitive JSON values such as strings, numbers, booleans, and null
- Support nested objects and arrays
- Define custom JSON property names
- Ignore specific properties during conversion
- Define default values for null properties
- Mark properties as required
- Ignore null values when printing JSON
- Flatten nested objects into the parent JSON structure
- Represent object relationships using JSON references
- Generate formatted JSON-like string output

## Core Classes

### ProJson

`ProJson` is the main entry point of the library.

It converts any Kotlin object into a `JsonValue`. If the object is an `Iterable`, it is converted into a `JsonArray`; otherwise, it is converted into a `JsonObject`.

```kotlin
val proJson = ProJson()
val json = proJson.toJson(myObject)

println(json)
```

### JsonValue

`JsonValue` is the base abstract type for all JSON values.

Every JSON model class extends `JsonValue` and implements methods for printing, formatting, and checking whether the value should be flattened or included in the output.

### JsonPrimitive

`JsonPrimitive` represents primitive JSON values, such as:

- `String`
- `Number`
- `Boolean`
- `null`

### JsonArray

`JsonArray` represents a JSON array.

It stores an ordered list of `JsonValue` elements and supports adding, retrieving, and removing values.

```kotlin
val array = JsonArray(listOf("Kotlin", 123, true))
println(array)
```

Example output:

```json
[
  "Kotlin",
  123,
  true
]
```

### JsonObject

`JsonObject` represents a JSON object created from a Kotlin object.

It uses reflection to inspect the properties of the source object and convert them into JSON-compatible values.

Each generated object includes metadata fields:

```json
{
  "$id": "generated-id",
  "$type": "ClassName"
}
```

These fields are useful for identifying objects and supporting references.

### JsonReference

`JsonReference` represents a reference to another `JsonObject`.

Instead of duplicating the full object structure, `JsonReference` stores a reference identifier and prints it using the `$ref` field.

Example output:

```json
{ "$ref": "object-id" }
```

## Annotations

The library provides several annotations to control how objects are converted into JSON.

### @JsonProperty

Defines a custom JSON property name.

```kotlin
data class User(
    @JsonProperty("user_name")
    val name: String
)
```

Output:

```json
{
  "user_name": "José Rafael"
}
```

### @JsonIgnore

Excludes a property from the generated JSON.

```kotlin
data class User(
    val name: String,

    @JsonIgnore
    val password: String
)
```

The `password` field will not be included in the JSON output.

### @JsonDefault

Defines a default value when a property is null.

```kotlin
data class User(
    @JsonDefault("Unknown")
    val name: String?
)
```

If `name` is null, `"Unknown"` will be used instead.

### @JsonRequired

Marks a property as mandatory.

```kotlin
data class User(
    @JsonRequired
    val email: String?
)
```

If `email` is null, the conversion will throw an `IllegalArgumentException`.

### @JsonIgnoreNull

Omits a property from the printed JSON when its value is null.

```kotlin
data class User(
    @JsonIgnoreNull
    val phoneNumber: String?
)
```

If `phoneNumber` is null, it will not appear in the printed output.

### @JsonFlatten

Flattens a nested object into the parent JSON object.

```kotlin
@JsonFlatten
data class Address(
    val city: String,
    val country: String
)

data class User(
    val name: String,
    val address: Address
)
```

Instead of printing `address` as a nested object, its properties are printed directly inside the parent object.

### @Reference

Converts a property into a JSON reference.

```kotlin
data class Department(
    val name: String
)

data class Employee(
    val name: String,

    @Reference
    val department: Department
)
```

The `department` property is represented as a reference instead of embedding the full object directly.

## Basic Usage

```kotlin
data class User(
    val name: String,
    val age: Int,
    val active: Boolean
)

fun main() {
    val user = User(
        name = "José Rafael",
        age = 23,
        active = true
    )

    val proJson = ProJson()
    val json = proJson.toJson(user)

    println(json)
}
```

Example output:

```json
{
  "$id": "generated-id",
  "$type": "User",
  "active": true,
  "age": 23,
  "name": "José Rafael"
}
```

## Example with Annotations

```kotlin
data class User(
    @JsonProperty("full_name")
    val name: String,

    @JsonRequired
    val email: String?,

    @JsonIgnoreNull
    val phone: String?,

    @JsonIgnore
    val password: String
)
```

Usage:

```kotlin
fun main() {
    val user = User(
        name = "José Rafael",
        email = "jose.rafael@example.com",
        phone = null,
        password = "secret"
    )

    val json = ProJson().toJson(user)

    println(json)
}
```

Example output:

```json
{
  "$id": "generated-id",
  "$type": "User",
  "email": "jose.rafael@example.com",
  "full_name": "José Rafael"
}
```

The `phone` field is omitted because it is null and annotated with `@JsonIgnoreNull`.

The `password` field is omitted because it is annotated with `@JsonIgnore`.

## Supported Types

| Kotlin Type | JSON Model |
|---|---|
| `String` | `JsonPrimitive` |
| `Number` | `JsonPrimitive` |
| `Boolean` | `JsonPrimitive` |
| `null` | `JsonPrimitive` |
| `Iterable<*>` | `JsonArray` |
| Any other object | `JsonObject` |

## Error Handling

The library may throw `IllegalArgumentException` in the following cases:

- Two properties resolve to the same JSON property name
- A property annotated with `@JsonRequired` is null
- A primitive value is annotated with `@Reference`
- A JSON reference cannot be resolved

Example:

```kotlin
data class User(
    @JsonRequired
    val email: String?
)

val user = User(email = null)
val json = ProJson().toJson(user)
```

This will throw:

```text
IllegalArgumentException: email is a required field.
```
