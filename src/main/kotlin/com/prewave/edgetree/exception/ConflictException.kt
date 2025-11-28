package com.prewave.edgetree.exception

class ConflictException(
    message: String? = null,
    errors: List<String> = emptyList(),
    errorType: ErrorType = ErrorType.CONFLICT,
) : BaseException(
    message = message,
    errors = errors,
    errorType = errorType,
)
