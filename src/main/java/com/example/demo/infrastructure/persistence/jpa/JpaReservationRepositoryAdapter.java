package com.example.demo.infrastructure.persistence.jpa;

import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import com.example.demo.model.Reservation;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final SpringDataReservationRepository repository;

    public JpaReservationRepositoryAdapter(SpringDataReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Reservation save(Reservation reservation) {
        return repository.save(reservation);
    }

    @Override
    public List<Reservation> findOverlapping(LocalDateTime startTime, LocalDateTime endTime) {
        return repository.findOverlapping(startTime, endTime);
    }
}
