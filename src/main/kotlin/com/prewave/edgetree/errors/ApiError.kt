package com.prewave.edgetree.errors

import com.prewave.edgetree.exception.ExceptionType

data class ApiError(
    val type: ExceptionType = ExceptionType.COMMON_EXCEPTION,
    val fieldErrors: Map<String, String> = mapOf(),
    val errors: List<String> = listOf(),
)
