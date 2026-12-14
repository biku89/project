package com.example.demo.application.reservation.port.out;

import com.example.demo.model.Customer;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Optional<Customer> findById(Long id);
}
