package com.taskflow.exception

class EmailAlreadyExistsException(email: String) :
    RuntimeException("An account with email '$email' already exists")

class ResourceNotFoundException(resource: String, id: Any) :
    RuntimeException("$resource with id '$id' was not found")

class ForbiddenException(message: String) : RuntimeException(message)

class FieldValidationException(val field: String, message: String) : RuntimeException(message)

