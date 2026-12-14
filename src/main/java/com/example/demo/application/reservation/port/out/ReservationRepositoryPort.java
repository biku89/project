package com.example.demo.application.reservation.port.out;

import com.example.demo.model.Reservation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepositoryPort {
    Optional<Reservation> findById(Long id);
    Reservation save(Reservation reservation);
    List<Reservation> findOverlapping(LocalDateTime startTime, LocalDateTime endTime);
}
