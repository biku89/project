package com.example.demo.application.reservation;

import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.model.Reservation;

public class CompleteReservationUseCase {
    private final ReservationRepositoryPort reservationRepository;

    public CompleteReservationUseCase(ReservationRepositoryPort reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation execute(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));

        reservation.complete();
        return reservationRepository.save(reservation);
    }
}
