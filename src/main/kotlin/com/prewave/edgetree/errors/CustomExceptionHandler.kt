package com.prewave.edgetree.errors

import com.prewave.edgetree.exception.BadRequestException
import com.prewave.edgetree.exception.BaseException
import com.prewave.edgetree.exception.ConflictException
import com.prewave.edgetree.exception.ExceptionType
import com.prewave.edgetree.exception.NotFoundException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class CustomExceptionHandler {

    private val logger = LoggerFactory.getLogger(CustomExceptionHandler::class.java)

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException): ResponseEntity<ApiError> {
        logger.info("BadRequestException: ${ex.message}")
        logger.debug("BadRequestException details", ex)
        return ResponseEntity(ex.toApiError(), HttpHeaders(), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException): ResponseEntity<ApiError> {
        logger.info("NotFoundException: ${ex.message}")
        logger.debug("NotFoundException details", ex)
        return ResponseEntity(ex.toApiError(), HttpHeaders(), HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException): ResponseEntity<ApiError> {
        logger.info("ConflictException: ${ex.message}")
        logger.debug("ConflictException details", ex)
        return ResponseEntity(ex.toApiError(), HttpHeaders(), HttpStatus.CONFLICT)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(ex: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val fieldErrors = ex.bindingResult.fieldErrors
            .associate { it.field to (it.defaultMessage ?: "Invalid value") }
        logger.info("Validation error: $fieldErrors")
        return ResponseEntity(
            ApiError(
                type = ExceptionType.INVALID_REQUEST_PARAMETER,
                fieldErrors = fieldErrors,
            ),
            HttpHeaders(),
            HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleAny(ex: Exception): ResponseEntity<ApiError> {
        logger.error("Unexpected error", ex)
        return ResponseEntity.internalServerError().body(ApiError())
    }

    private fun BaseException.toApiError() = ApiError(
        type = exceptionType,
        errors = message?.let { listOf(it) + errors } ?: errors
    )
}
