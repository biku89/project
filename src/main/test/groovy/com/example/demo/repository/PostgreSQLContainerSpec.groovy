package com.example.demo.repository

import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.spock.Testcontainers
import spock.lang.Shared
import spock.lang.Specification

@Testcontainers // znajduje kontenery i zarządza ich uruchamianiem oraz zatrzymywaniem
class PostgreSQLContainerSpec extends Specification {

    @Shared // dzięki niemu kontener jest współdzielony przez wszystkie testy w tym Specification
    PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("reservation_test")
                    .withUsername("postgres")
                    .withPassword("postgres")

    def "should start PostgreSQL container"() {
        expect:
        postgres.isRunning()
    }
}
