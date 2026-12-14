package com.example.demo.service;

import com.example.demo.dto.ReservationRequest;
import com.example.demo.dto.ReservationResponse;
import com.example.demo.exception.InvalidReservationException;
import com.example.demo.model.Customer;
import com.example.demo.model.Reservation;
import com.example.demo.model.ReservationStatus;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.infrastructure.persistence.jpa.SpringDataReservationRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ReservationServiceTest {

    @Test
    void createReservation_shouldThrow_whenEndTimeBeforeStartTime() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        ReservationRequest reservationRequest = new ReservationRequest(
                "Strzyżenie",
                LocalDateTime.of(2026, 1, 1, 12, 0),
                LocalDateTime.of(2026, 1, 1, 10, 0),
                1L
        );

        assertThrows(InvalidReservationException.class, () -> service.createReservation(reservationRequest));
    }

    @Test
    void shouldCreateReservation() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Customer customer = new Customer(1L, "Jan Kowalski", "555-555-55", "email@email");
        Reservation saved = new Reservation();
        saved.setId(1L);
        saved.setServiceType("Strzyżenie");
        saved.setStartTime(LocalDateTime.of(2026, 1, 1, 10, 0));
        saved.setEndTime(LocalDateTime.of(2026, 1, 1, 11, 0));
        saved.setCustomer(customer);
        saved.setStatus(ReservationStatus.PENDING);

        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        Mockito.when(springDataReservationRepository.save(Mockito.any(Reservation.class))).thenReturn(saved);

        ReservationRequest request = new ReservationRequest(
                "Strzyżenie",
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDateTime.of(2026, 1, 1, 11, 0),
                1L);

        ReservationResponse response = service.createReservation(request);

        assertNotNull(response);
        assertEquals(ReservationStatus.PENDING, response.status());
        assertEquals(1L, response.customerId());
        assertEquals("Strzyżenie", response.serviceType());
    }

    @Test
    void shouldCancelReservation(){
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Customer customer =
                new Customer(1L, "Jan Kowalski", "555-555-55", "email@email");

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setStartTime(LocalDateTime.now().plusDays(2));

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        Mockito.when(springDataReservationRepository.save(Mockito.any(Reservation.class))).thenAnswer(invocation ->  invocation.getArgument(0));

        ReservationResponse response = service.cancelReservation(1L);

        assertEquals(ReservationStatus.CANCELLED, response.status());
    }

    @Test
    void shouldThrowExceptionWhenReservationIsAlreadyCancelled() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Customer customer = new Customer(1L, "Jan Kowalski", "555-555-55", "email@email");

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setStartTime(LocalDateTime.now());

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(InvalidReservationException.class, () -> service.cancelReservation(1L));

    }

    @Test
    void shouldThrowExceptionWhenReservationIsAlreadyCompleted() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(InvalidReservationException.class, () -> service.cancelReservation(1L));

    }

    @Test
    void shouldThrowExceptionWhenReservationIsBefore24hStarts() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);


        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setStartTime(LocalDateTime.now().plusHours(12));

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(InvalidReservationException.class, () -> service.cancelReservation(1L));

    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Mockito.when(springDataReservationRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.cancelReservation(2L));

    }

    @Test
    void shouldReturnConfirmedReservation() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Customer customer = new Customer(1L, "Jan Kowalski", "555-555-55", "email@email");


        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setServiceType("Strzyżenie");
        reservation.setCustomer(customer);
        reservation.setStartTime(LocalDateTime.now());

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        Mockito.when(
                springDataReservationRepository.save(Mockito.any(Reservation.class))
        ).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = service.confirmReservation(1L);

        assertEquals(
                ReservationStatus.CONFIRMED,response.status()
        );
    }

    @Test
    void shouldThrowExceptionWhenReservationHasDifferentStatusThanPending() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setServiceType("Strzyżenie");
        reservation.setStartTime(LocalDateTime.now());

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(InvalidReservationException.class, () -> service.confirmReservation(1L));
    }

    @Test
    void shouldCompletedReservation() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Customer customer = new Customer(1L, "Jan Kowalski", "555-555-55", "email@email");

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setServiceType("Strzyżenie");
        reservation.setCustomer(customer);
        reservation.setStartTime(LocalDateTime.now());

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        Mockito.when(springDataReservationRepository.save(Mockito.any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = service.completeReservation(1L);

        assertEquals(ReservationStatus.COMPLETED, response.status());
    }

    @Test
    void shouldThrowExceptionInvalidReservation() {
        SpringDataReservationRepository springDataReservationRepository = Mockito.mock(SpringDataReservationRepository.class);
        CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
        ReservationService service = new ReservationService(springDataReservationRepository, customerRepository);

        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setServiceType("Strzyżenie");
        reservation.setStartTime(LocalDateTime.now());

        Mockito.when(springDataReservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(InvalidReservationException.class, () -> service.completeReservation(1L));
    }
}
