package com.prewave.edgetree.exception

abstract class BaseException(
    message: String? = null,
    cause: Throwable? = null,
    val errorType: ErrorType = ErrorType.COMMON_EXCEPTION,
    val errors: List<String> = emptyList(),
) : RuntimeException(message, cause) {

    val exceptionType: ExceptionType
        get() = when (errorType) {
            ErrorType.COMMON_EXCEPTION -> ExceptionType.COMMON_EXCEPTION
            ErrorType.NOT_FOUND -> ExceptionType.NOT_FOUND
            ErrorType.CONFLICT -> ExceptionType.CONFLICT
            ErrorType.INVALID_REQUEST_PARAMETER -> ExceptionType.INVALID_REQUEST_PARAMETER
            ErrorType.INVALID_EDGE -> ExceptionType.INVALID_EDGE
        }
}
