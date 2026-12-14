package com.example.demo.controller.mapper;

import com.example.demo.dto.ReservationResponse;
import com.example.demo.model.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationResponseMapper {
    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getName(),
                reservation.getServiceType(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus()
        );
    }
}
