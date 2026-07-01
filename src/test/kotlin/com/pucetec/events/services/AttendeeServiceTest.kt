package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class AttendeeServiceTest {

    @Mock
    lateinit var attendeeRepository: AttendeeRepository

    @Test
    fun `createAttendee should create attendee successfully`() {
        val request = AttendeeRequest(name = "Ana", email = "ana@example.com")
        val attendee = Attendee(id = 1L, name = "Ana", email = "ana@example.com")
        val service = AttendeeService(attendeeRepository)

        `when`(attendeeRepository.save(any(Attendee::class.java))).thenReturn(attendee)

        val response = service.createAttendee(request)

        assertEquals(1L, response.id)
        assertEquals("Ana", response.name)
        assertEquals("ana@example.com", response.email)
    }

    @Test
    fun `createAttendee should throw BlankFieldException when name is blank`() {
        val service = AttendeeService(attendeeRepository)
        val request = AttendeeRequest(name = "", email = "ana@example.com")

        val exception = assertThrows(BlankFieldException::class.java) {
            service.createAttendee(request)
        }

        assertEquals("El nombre y el email no pueden estar vacíos", exception.message)
    }

    @Test
    fun `createAttendee should throw BlankFieldException when email is blank`() {
        val service = AttendeeService(attendeeRepository)
        val request = AttendeeRequest(name = "Ana", email = "")

        val exception = assertThrows(BlankFieldException::class.java) {
            service.createAttendee(request)
        }

        assertEquals("El nombre y el email no pueden estar vacíos", exception.message)
    }
}
