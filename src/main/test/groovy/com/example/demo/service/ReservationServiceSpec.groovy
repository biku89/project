package com.example.demo.service

import com.example.demo.model.Customer
import com.example.demo.model.Reservation
import com.example.demo.model.ReservationStatus
import com.example.demo.repository.CustomerRepository
import com.example.demo.infrastructure.persistence.jpa.SpringDataReservationRepository
import spock.lang.Specification

import java.time.LocalDateTime

class ReservationServiceSpec extends Specification {

    def reservationRepository = Mock(SpringDataReservationRepository)
    def customerRepository = Mock(CustomerRepository)

    def service = new ReservationService(reservationRepository, customerRepository)

    def "should cancel reservation"() {
        given:
        def customer = new Customer(1L, "Jan kowalski", "555-333", "email@email")

        def reservation = new Reservation()
        reservation.id = 1L
        reservation.customer = customer
        reservation.serviceType = "Strzyżenie"
        reservation.status = ReservationStatus.CONFIRMED
        reservation.startTime = LocalDateTime.now().plusDays(2)

        reservationRepository.findById(1L) >> Optional.of(reservation)

        reservationRepository.save(_ as Reservation) >> { Reservation r -> r}

        when:
        def response = service.cancelReservation(1L)

        then:
        response.status() == ReservationStatus.CANCELLED
    }

}
