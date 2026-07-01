package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.ReservationAlreadyCancelledException
import com.pucetec.events.exceptions.ReservationLimitExceededException
import com.pucetec.events.exceptions.ReservationNotFoundException
import com.pucetec.events.exceptions.SoldOutException
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository
) {

    fun createReservation(request: ReservationRequest): ReservationResponse {
        val attendee = attendeeRepository.findById(request.attendeeId)
            .orElseThrow { AttendeeNotFoundException("Asistente no encontrado con id: ${request.attendeeId}") }

        val event = eventRepository.findById(request.eventId)
            .orElseThrow { EventNotFoundException("Evento no encontrado con id: ${request.eventId}") }

        if (event.availableTickets < 1) {
            throw SoldOutException("El evento está agotado")
        }

        val activeReservations = reservationRepository.findAll().count {
            it.attendee.id == attendee.id && it.status == "ACTIVE"
        }

        if (activeReservations >= 4) {
            throw ReservationLimitExceededException("El asistente ya tiene 4 reservas activas")
        }

        val reservation = Reservation(
            attendee = attendee,
            event = event,
            status = "ACTIVE",
            createdAt = LocalDateTime.now()
        )

        event.availableTickets = event.availableTickets - 1
        eventRepository.save(event)

        return reservationRepository.save(reservation).toResponse()
    }

    fun cancelReservation(id: Long): ReservationResponse {
        val reservation = reservationRepository.findById(id)
            .orElseThrow { ReservationNotFoundException("Reserva no encontrada con id: $id") }

        if (reservation.status == "CANCELLED") {
            throw ReservationAlreadyCancelledException("La reserva ya se encuentra cancelada")
        }

        reservation.status = "CANCELLED"
        reservation.event.availableTickets = reservation.event.availableTickets + 1
        eventRepository.save(reservation.event)

        return reservationRepository.save(reservation).toResponse()
    }

    fun getAllReservations(): List<ReservationResponse> {
        return reservationRepository.findAll().map { it.toResponse() }
    }
}
