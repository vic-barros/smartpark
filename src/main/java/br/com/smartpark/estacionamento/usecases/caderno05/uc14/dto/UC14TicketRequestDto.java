package br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UC14TicketRequestDto(

        @NotBlank(message = "A placa do veículo é obrigatória")
        String placa,

        Integer vagaId,                 // opcional: o ticket pode ser aberto antes de escolher a vaga

        @NotNull(message = "A data e hora de entrada são obrigatórias")
        LocalDateTime dataHoraEntrada,

        LocalDateTime dataHoraSaida     // opcional: sem saída, o ticket fica aberto
) {
    public UC14TicketRequestDto {
        if (placa != null) {
            placa = placa.trim().toUpperCase().replace("-", "");
        }
    }
}