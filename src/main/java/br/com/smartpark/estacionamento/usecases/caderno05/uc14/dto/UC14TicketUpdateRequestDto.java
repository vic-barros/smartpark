package br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

// Atualização: trocar o veículo e/ou encerrar ou reabrir o ticket (saída nula = aberto)
public record UC14TicketUpdateRequestDto(

        @NotBlank(message = "A placa do veículo é obrigatória")
        String placa,

        LocalDateTime dataHoraSaida
) {
    public UC14TicketUpdateRequestDto {
        if (placa != null) {
            placa = placa.trim().toUpperCase().replace("-", "");
        }
    }
}