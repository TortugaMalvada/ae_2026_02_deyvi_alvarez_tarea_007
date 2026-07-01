package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class EventServiceTest {

    @Mock
    lateinit var eventRepository: EventRepository

    @Test
    fun `createEvent should create event successfully`() {
        val request = EventRequest(name = "Festival", venue = "Parque", totalTickets = 100)
        val event = Event(id = 1L, name = "Festival", venue = "Parque", totalTickets = 100, availableTickets = 100)
        val service = EventService(eventRepository)

        `when`(eventRepository.save(any(Event::class.java))).thenReturn(event)

        val response = service.createEvent(request)

        assertEquals(1L, response.id)
        assertEquals("Festival", response.name)
        assertEquals(100, response.availableTickets)
    }

    @Test
    fun `createEvent should throw BlankFieldException when name is blank`() {
        val service = EventService(eventRepository)
        val request = EventRequest(name = "", venue = "Parque", totalTickets = 100)

        val exception = assertThrows(BlankFieldException::class.java) {
            service.createEvent(request)
        }

        assertEquals("El nombre y el lugar no pueden estar vacíos", exception.message)
    }

    @Test
    fun `createEvent should throw BlankFieldException when venue is blank`() {
        val service = EventService(eventRepository)
        val request = EventRequest(name = "Festival", venue = "", totalTickets = 100)

        val exception = assertThrows(BlankFieldException::class.java) {
            service.createEvent(request)
        }

        assertEquals("El nombre y el lugar no pueden estar vacíos", exception.message)
    }

    @Test
    fun `createEvent should throw InvalidCapacityException when totalTickets is less than 1`() {
        val service = EventService(eventRepository)
        val request = EventRequest(name = "Festival", venue = "Parque", totalTickets = 0)

        val exception = assertThrows(InvalidCapacityException::class.java) {
            service.createEvent(request)
        }

        assertEquals("La capacidad debe ser mayor a 0", exception.message)
    }

    @Test
    fun `getAllEvents should return all events`() {
        val event = Event(id = 1L, name = "Festival", venue = "Parque", totalTickets = 100, availableTickets = 100)
        val service = EventService(eventRepository)

        `when`(eventRepository.findAll()).thenReturn(listOf(event))

        val response = service.getAllEvents()

        assertEquals(1, response.size)
        assertEquals("Festival", response[0].name)
    }

    @Test
    fun `getEventById should return event`() {
        val event = Event(id = 1L, name = "Festival", venue = "Parque", totalTickets = 100, availableTickets = 100)
        val service = EventService(eventRepository)

        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        val response = service.getEventById(1L)

        assertEquals(1L, response.id)
        assertEquals("Festival", response.name)
    }

    @Test
    fun `getEventById should throw EventNotFoundException`() {
        val service = EventService(eventRepository)

        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())

        val exception = assertThrows(EventNotFoundException::class.java) {
            service.getEventById(1L)
        }

        assertEquals("Evento no encontrado con id: 1", exception.message)
    }
}
