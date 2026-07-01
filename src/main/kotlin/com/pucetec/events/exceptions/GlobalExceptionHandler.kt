package com.pucetec.events.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BlankFieldException::class)
    fun handleBlankFieldException(e: BlankFieldException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ExceptionResponse(message = e.message ?: "Campos en blanco no permitidos"))
    }

    @ExceptionHandler(InvalidCapacityException::class)
    fun handleInvalidCapacityException(e: InvalidCapacityException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ExceptionResponse(message = e.message ?: "Capacidad inválida"))
    }

    @ExceptionHandler(AttendeeNotFoundException::class)
    fun handleAttendeeNotFoundException(e: AttendeeNotFoundException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ExceptionResponse(message = e.message ?: "Asistente no encontrado"))
    }

    @ExceptionHandler(EventNotFoundException::class)
    fun handleEventNotFoundException(e: EventNotFoundException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ExceptionResponse(message = e.message ?: "Evento no encontrado"))
    }

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFoundException(e: ReservationNotFoundException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ExceptionResponse(message = e.message ?: "Reserva no encontrada"))
    }

    @ExceptionHandler(SoldOutException::class)
    fun handleSoldOutException(e: SoldOutException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(message = e.message ?: "Evento agotado"))
    }

    @ExceptionHandler(ReservationLimitExceededException::class)
    fun handleReservationLimitExceededException(e: ReservationLimitExceededException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(message = e.message ?: "Límite de reservas excedido"))
    }

    @ExceptionHandler(ReservationAlreadyCancelledException::class)
    fun handleReservationAlreadyCancelledException(e: ReservationAlreadyCancelledException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(message = e.message ?: "Reserva ya cancelada"))
    }
}


data class ExceptionResponse(
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
