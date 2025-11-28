package com.prewave.edgetree.exception

class BadRequestException(
    message: String? = null,
    errors: List<String> = emptyList(),
    errorType: ErrorType = ErrorType.INVALID_REQUEST_PARAMETER,
) : BaseException(
    message = message,
    errors = errors,
    errorType = errorType,
)
