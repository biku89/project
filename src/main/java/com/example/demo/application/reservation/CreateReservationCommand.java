package com.example.demo.application.reservation;

import java.time.LocalDateTime;

public record CreateReservationCommand(
        Long customerId,
        String serviceType,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
