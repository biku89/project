package com.example.demo.infrastructure.config;

import com.example.demo.application.reservation.CancelReservationUseCase;
import com.example.demo.application.reservation.CompleteReservationUseCase;
import com.example.demo.application.reservation.ConfirmReservationUseCase;
import com.example.demo.application.reservation.CreateReservationUseCase;
import com.example.demo.application.reservation.port.out.CustomerRepositoryPort;
import com.example.demo.application.reservation.port.out.ReservationRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReservationConfiguration {

    @Bean
    CancelReservationUseCase cancelReservationUseCase(ReservationRepositoryPort reservationRepositoryPort) {
        return new CancelReservationUseCase(reservationRepositoryPort);
    }

    @Bean
    CompleteReservationUseCase completeReservationUseCase(ReservationRepositoryPort repositoryRepository) {
        return new CompleteReservationUseCase(repositoryRepository);
    }

    @Bean
    ConfirmReservationUseCase confirmReservationUseCase(ReservationRepositoryPort reservationRepository) {
        return new ConfirmReservationUseCase(reservationRepository);
    }

    @Bean
    CreateReservationUseCase createReservationUseCase(ReservationRepositoryPort reservationRepositoryPort, CustomerRepositoryPort customerRepositoryPort) {
        return new CreateReservationUseCase(reservationRepositoryPort, customerRepositoryPort);
    }
}
