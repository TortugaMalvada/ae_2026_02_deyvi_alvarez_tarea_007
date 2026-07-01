package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.ReservationAlreadyCancelledException
import com.pucetec.events.exceptions.ReservationLimitExceededException
import com.pucetec.events.exceptions.ReservationNotFoundException
import com.pucetec.events.exceptions.SoldOutException
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class ReservationServiceTest {

    @Mock
    lateinit var reservationRepository: ReservationRepository

    @Mock
    lateinit var attendeeRepository: AttendeeRepository

    @Mock
    lateinit var eventRepository: EventRepository

    @Test
    fun `createReservation should create reservation successfully`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 10)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.findAll()).thenReturn(emptyList())
        `when`(reservationRepository.save(org.mockito.ArgumentMatchers.any(Reservation::class.java))).thenReturn(reservation)
        `when`(eventRepository.save(event)).thenReturn(event)

        val response = service.createReservation(request)

        assertEquals(1L, response.id)
        assertEquals("ACTIVE", response.status)
        assertEquals("Ana", response.attendee.name)
        assertEquals("Festival", response.event.name)
    }

    @Test
    fun `createReservation should throw AttendeeNotFoundException`() {
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.empty())

        val exception = assertThrows(AttendeeNotFoundException::class.java) {
            service.createReservation(request)
        }

        assertEquals("Asistente no encontrado con id: 1", exception.message)
    }

    @Test
    fun `createReservation should throw EventNotFoundException`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.empty())

        val exception = assertThrows(EventNotFoundException::class.java) {
            service.createReservation(request)
        }

        assertEquals("Evento no encontrado con id: 2", exception.message)
    }

    @Test
    fun `createReservation should throw SoldOutException`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 0)
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))

        val exception = assertThrows(SoldOutException::class.java) {
            service.createReservation(request)
        }

        assertEquals("El evento está agotado", exception.message)
    }

    @Test
    fun `createReservation should throw ReservationLimitExceededException`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 10)
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val activeReservations = listOf(
            Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now()),
            Reservation(id = 2L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now()),
            Reservation(id = 3L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now()),
            Reservation(id = 4L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        )

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.findAll()).thenReturn(activeReservations)

        val exception = assertThrows(ReservationLimitExceededException::class.java) {
            service.createReservation(request)
        }

        assertEquals("El asistente ya tiene 4 reservas activas", exception.message)
    }

    @Test
    fun `cancelReservation should cancel reservation successfully`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(event)
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(reservation)

        val response = service.cancelReservation(1L)

        assertEquals("CANCELLED", response.status)
        assertEquals(6, response.event.availableTickets)
    }

    @Test
    fun `cancelReservation should throw ReservationNotFoundException`() {
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.empty())

        val exception = assertThrows(ReservationNotFoundException::class.java) {
            service.cancelReservation(1L)
        }

        assertEquals("Reserva no encontrada con id: 1", exception.message)
    }

    @Test
    fun `cancelReservation should throw ReservationAlreadyCancelledException`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "CANCELLED", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))

        val exception = assertThrows(ReservationAlreadyCancelledException::class.java) {
            service.cancelReservation(1L)
        }

        assertEquals("La reserva ya se encuentra cancelada", exception.message)
    }

    @Test
    fun `getAllReservations should return all reservations`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(reservationRepository.findAll()).thenReturn(listOf(reservation))

        val response = service.getAllReservations()

        assertEquals(1, response.size)
        assertEquals("ACTIVE", response[0].status)
    }

    @Test
    fun `createReservation should allow when existing reservation belongs to other attendee`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val otherAttendee = Attendee(id = 99L, name = "Other", email = "other@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 10)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val existing = Reservation(id = 10L, attendee = otherAttendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.findAll()).thenReturn(listOf(existing))
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(reservation)
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(event)

        val response = service.createReservation(request)

        assertEquals(1L, response.id)
        assertEquals("ACTIVE", response.status)
    }

    @Test
    fun `createReservation should allow when existing reservation for same attendee is not active`() {
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val event = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 10, availableTickets = 10)
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val reservation = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE", createdAt = LocalDateTime.now())
        val existing = Reservation(id = 11L, attendee = attendee, event = event, status = "CANCELLED", createdAt = LocalDateTime.now())
        val service = ReservationService(reservationRepository, attendeeRepository, eventRepository)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.findAll()).thenReturn(listOf(existing))
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(reservation)
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(event)

        val response = service.createReservation(request)

        assertEquals(1L, response.id)
        assertEquals("ACTIVE", response.status)
    }
}
