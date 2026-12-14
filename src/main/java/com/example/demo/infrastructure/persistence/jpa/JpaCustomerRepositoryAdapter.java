package com.example.demo.infrastructure.persistence.jpa;

import com.example.demo.application.reservation.port.out.CustomerRepositoryPort;
import com.example.demo.model.Customer;
import com.example.demo.repository.CustomerRepository;

import java.util.Optional;

public class JpaCustomerRepositoryAdapter implements CustomerRepositoryPort {
    private final CustomerRepository repository;

    public JpaCustomerRepositoryAdapter(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return Optional.empty();
    }
}
