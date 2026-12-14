package com.example.demo.service;

import com.example.demo.dto.ReservationRequest;
import com.example.demo.dto.ReservationResponse;
import com.example.demo.exception.CustomerNotFoundException;
import com.example.demo.exception.InvalidReservationException;
import com.example.demo.exception.ReservationConflictException;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.model.Customer;
import com.example.demo.model.Reservation;
import com.example.demo.model.ReservationStatus;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.infrastructure.persistence.jpa.SpringDataReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    private final SpringDataReservationRepository springDataReservationRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(SpringDataReservationRepository springDataReservationRepository, CustomerRepository customerRepository) {
        this.springDataReservationRepository = springDataReservationRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest reservationRequest) {
        validateTimes(reservationRequest);
        validateNoOverlap(reservationRequest);

        Customer customer = customerRepository.findById(reservationRequest.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("customer not found: " + reservationRequest.customerId()));

        Reservation reservation = new Reservation(
                reservationRequest.serviceType(),
                reservationRequest.startTime(),
                reservationRequest.endTime(),
                customer
        );

        Reservation saved = springDataReservationRepository.save(reservation);
        return toResponse(saved);
    }

    public List<ReservationResponse> getAllReservation() {
        return springDataReservationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ReservationResponse> getReservationByCustomer(Long id) {
        return springDataReservationRepository.findByCustomerId(id)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<ReservationResponse> getReservation(Long id) {
        return springDataReservationRepository.findById(id).map(this::toResponse);
    }

    public void deleteReservation(Long id) {
        springDataReservationRepository.deleteById(id);
    }

    @Transactional
    public Optional<ReservationResponse> updateReservation(Long id, ReservationRequest reservationRequest) {
        validateTimes(reservationRequest);
        validateNoOverlapForUpdate(reservationRequest, id);
        Optional<Reservation> current = springDataReservationRepository.findById(id);

        return current.map(existing -> {
            applyRequest(existing, reservationRequest);
            return toResponse(springDataReservationRepository.save(existing));
        });
    }

    private void applyRequest(Reservation reservation, ReservationRequest reservationRequest) {
        Customer customer = customerRepository.findById(reservationRequest.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("customer not found: " + reservationRequest.customerId()));

        reservation.updateDetails(
                reservationRequest.serviceType(),
                reservationRequest.startTime(),
                reservation.getEndTime(),
                reservation.getCustomer()
        );
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getName(),
                reservation.getServiceType(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus());
    }

    private void validateTimes(ReservationRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new InvalidReservationException("endTime must be after startTime");
        }
    }

    private void validateNoOverlap(ReservationRequest request) {
        List<Reservation> overLapping = springDataReservationRepository.findOverlapping(request.startTime(), request.endTime());
        if (!overLapping.isEmpty()) {
            throw new ReservationConflictException("The selected time overlaps with an existing reservation");
        }
    }

    private void validateNoOverlapForUpdate(ReservationRequest request, Long id) {
        List<Reservation> overLapping = springDataReservationRepository.findOverlappingExcludingId(
                request.startTime(),
                request.endTime(),
                id);
        if (!overLapping.isEmpty()) {
            throw new ReservationConflictException("The selected time overlaps with an existing reservation");
        }
    }
}
