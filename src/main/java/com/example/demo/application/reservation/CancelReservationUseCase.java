package com.example.demo.application.reservation;

import com.example.demo.application.reservation.port.out.CustomerRepositoryPort;
import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.model.Reservation;

import java.time.LocalDateTime;


public class CancelReservationUseCase {

    private final ReservationRepositoryPort reservationRepository;

    public CancelReservationUseCase(ReservationRepositoryPort reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation execute(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));

        reservation.cancel(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }
}
