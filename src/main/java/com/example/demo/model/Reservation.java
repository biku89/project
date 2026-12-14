package com.example.demo.model;

import com.example.demo.exception.InvalidReservationException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;


@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String serviceType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    public Reservation(
            String serviceType,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Customer customer
    ) {
        this.serviceType = serviceType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.customer = customer;
        this.status = ReservationStatus.PENDING;
    }

    public void cancel(LocalDateTime now) {
        if (status == ReservationStatus.CANCELLED || status == ReservationStatus.COMPLETED) {
            throw new InvalidReservationException("Cannot cancel a reservation with status " + status);
        }

        long hoursUnitStarts = Duration.between(now, startTime).toHours();
        if (hoursUnitStarts < 24) {
            throw new InvalidReservationException("Cannot cancel less than 24 hours before start");
        }

        status = ReservationStatus.CANCELLED;
    }

    public void confirm() {
        if (status != ReservationStatus.PENDING) {
            throw new InvalidReservationException("Cannot confirm reservation different than with status PENDING");
        }

        status = ReservationStatus.CONFIRMED;
    }

    public void complete() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidReservationException("Cannot completed reservation from different status than CONFIRMED");
        }

        status = ReservationStatus.COMPLETED;
    }

    public void updateDetails(
            String serviceType,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Customer customer
    ) {
        this.serviceType = serviceType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.customer = customer;
    }
}
