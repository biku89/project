package com.example.demo.repository

import com.example.demo.model.Customer
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.testcontainers.postgresql.PostgreSQLContainer
import org.springframework.dao.DataIntegrityViolationException
import spock.lang.Specification

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTestConfig)
class CustomerRepositoryIntegrationSpec extends Specification {

    @Autowired
    CustomerRepository customerRepository

    @Autowired
    EntityManager entityManager

    def "should save and find customer in PostgreSQL"() {
        given:
        def customer = new Customer(
                null,
                "Jan Testowy",
                "123456789",
                "jan.test@test.pl"
        )

        customer.setAddress("Warszawa")

        when:
        def saved = customerRepository.saveAndFlush(customer)

        entityManager.clear()

        def found = customerRepository.findById(saved.id)

        then:
        found.isPresent()
        found.get().name == "Jan Testowy"
        found.get().email == "jan.test@test.pl"
        found.get().address == "Warszawa"
    }

    def "should not allow two customers with the same email"() {
        given:
        def customer = new Customer(null, "Jan", "555111222", "jan@gmail.com")
        def customer1 = new Customer(null, "Adam", "5551111", "jan@gmail.com")

        when:
        def saved = customerRepository.saveAndFlush(customer)
        def saved1 = customerRepository.saveAndFlush(customer1)

        then:
        thrown(DataIntegrityViolationException)

    }

    @TestConfiguration(proxyBeanMethods = false)
    static class PostgresTestConfig {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18")
        }
    }
}