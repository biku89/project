package com.example.demo.application.reservation;

import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.model.Reservation;

public class ConfirmReservationUseCase {
    private final ReservationRepositoryPort reservationRepository;

    public ConfirmReservationUseCase(ReservationRepositoryPort reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation execute(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));

        reservation.confirm();
        return reservationRepository.save(reservation);
    }
}
