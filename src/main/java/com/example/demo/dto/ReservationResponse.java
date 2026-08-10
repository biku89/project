package com.example.demo.dto;

import com.example.demo.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long customerId,
        String customerName,
        String serviceType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        ReservationStatus status
) {
}
