package com.prewave.edgetree.exception

class NotFoundException(
    message: String? = null,
    errors: List<String> = emptyList(),
    errorType: ErrorType = ErrorType.NOT_FOUND,
) : BaseException(
    message = message,
    errors = errors,
    errorType = errorType,
)
