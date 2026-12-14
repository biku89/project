package com.example.demo.application.reservation;

import com.example.demo.application.reservation.port.out.CustomerRepositoryPort;
import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import com.example.demo.exception.CustomerNotFoundException;
import com.example.demo.exception.InvalidReservationException;
import com.example.demo.exception.ReservationConflictException;
import com.example.demo.model.Customer;
import com.example.demo.model.Reservation;


import java.util.List;

public class CreateReservationUseCase {

    private final ReservationRepositoryPort reservationRepository;
    private final CustomerRepositoryPort customerRepository;

    public CreateReservationUseCase(ReservationRepositoryPort reservationRepository, CustomerRepositoryPort customerRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
    }
    public Reservation execute(CreateReservationCommand command) {
        if (!command.startTime().isBefore(command.endTime())) {
            throw new InvalidReservationException("endTime must be after startTime");
        }

        List<Reservation> overLapping = reservationRepository.findOverlapping(command.startTime(), command.endTime());
        if (!overLapping.isEmpty()) {
            throw new ReservationConflictException("The selected time overlaps with an existing reservation");
        }

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + command.customerId()));

        Reservation reservation = new Reservation(
                command.serviceType(),
                command.startTime(),
                command.endTime(),
                customer);

        return reservationRepository.save(reservation);
    }

}
