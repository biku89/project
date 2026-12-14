package com.example.demo.controller;

import com.example.demo.application.reservation.*;
import com.example.demo.controller.mapper.ReservationResponseMapper;
import com.example.demo.dto.ReservationRequest;
import com.example.demo.dto.ReservationResponse;
import com.example.demo.model.Reservation;
import com.example.demo.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/reservation")
public class ReservationController {
    private final ReservationService reservationService;
    private final CancelReservationUseCase cancelReservationUseCase;
    private final CompleteReservationUseCase completeReservationUseCase;
    private final ConfirmReservationUseCase confirmReservationUseCase;
    private final ReservationResponseMapper reservationResponseMapper;
    private final CreateReservationUseCase createReservationUseCase;

    public ReservationController(ReservationService reservationService, CancelReservationUseCase cancelReservationUseCase, CompleteReservationUseCase completeReservationUseCase, ConfirmReservationUseCase confirmReservationUseCase, ReservationResponseMapper reservationResponseMapper, CreateReservationUseCase createReservationUseCase) {
        this.reservationService = reservationService;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.completeReservationUseCase = completeReservationUseCase;
        this.confirmReservationUseCase = confirmReservationUseCase;
        this.reservationResponseMapper = reservationResponseMapper;
        this.createReservationUseCase = createReservationUseCase;
    }

    @PostMapping("/create")
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest request) {
        CreateReservationCommand command = new CreateReservationCommand(
                request.customerId(),
                request.serviceType(),
                request.startTime(),
                request.endTime()
        );

        Reservation reservation = createReservationUseCase.execute(command);
        return reservationResponseMapper.toResponse(reservation);
    }

    @GetMapping("/get")
    public List<ReservationResponse> getAllReservation() {
        return reservationService.getAllReservation();
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        return reservationService.getReservation(id)
                .map(reservation -> ResponseEntity.ok(reservation))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
                                                         @Valid @RequestBody ReservationRequest reservation) {
        return reservationService.updateReservation(id, reservation)
                .map(r -> ResponseEntity.ok(r))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        Reservation reservation = cancelReservationUseCase.execute(id);
        return ResponseEntity.ok(reservationResponseMapper.toResponse(reservation));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        Reservation reservation = confirmReservationUseCase.execute(id);
        return ResponseEntity.ok(reservationResponseMapper.toResponse(reservation));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        Reservation reservation = completeReservationUseCase.execute(id);
        return ResponseEntity.ok(reservationResponseMapper.toResponse(reservation));
    }
}
