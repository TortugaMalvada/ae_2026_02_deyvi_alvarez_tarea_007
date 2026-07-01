package com.pucetec.events.mappers

import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation

fun Reservation.toResponse(): ReservationResponse {
    return ReservationResponse(
        id = this.id,
        status = this.status,
        createdAt = this.createdAt,
        attendee = this.attendee.toResponse(),
        event = this.event.toResponse()
    )
}
