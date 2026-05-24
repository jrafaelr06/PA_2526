# ProJson by Rafael Reis
This project aims to develop a Kotlin library for creating, managing, and serializing JSON documents with transparent object reference management. The main goal is to allow client code to build JSON objects and arrays without directly handling UUIDs or reference identifiers.

The library provides an in-memory model for JSON documents and supports serialization into a textual JSON-like format. It introduces a structured API where JSON objects, JSON arrays, and JSON references are represented as part of the library model. Object references are managed internally by the library, making the creation of linked JSON structures simpler, safer, and less error-prone for developers.

A key feature of this project is the ability to instantiate JSON elements through reflection. This allows Kotlin objects to be analysed dynamically and converted into the corresponding JSON representation, reducing the amount of manual mapping required from the user of the library.

## How to use

## Data Types and their methods
- JsonArray
  - add(element: Any?)
  - get(index : Int) : JsonValue?
  - remove(index: Int) : JsonValue?
  - remove(action: (JsonValue?) -> Boolean) : Boolean
  - removeLast() : JsonValue?
  - toString() : String


- JsonObject
    - getValue(key: String): JsonValue?
    - setProperty(key: String, value: Any?)
    - removeProperty(key: String) : JsonValue?
    - toString(): String


- JsonPrimitive
    - getValue(): T?
    - setValue(newValue: T?)
    - clearValue()
    - toString() : String

## Annotations available
- JsonProperty( String )
- Ignore