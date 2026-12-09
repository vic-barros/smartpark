package br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// Cadastro de ticket com horários informados (o CRUD usa sempre o horário atual)
public record UC12TicketRequestDto(

        @NotBlank(message = "A placa do veículo é obrigatória")
        String placa,

        @NotNull(message = "A vaga deve ser informada")
        Integer vagaId,

        @NotNull(message = "A data e hora de entrada são obrigatórias")
        LocalDateTime dataHoraEntrada,

        LocalDateTime dataHoraSaida   // opcional (RN1)
) {
    public UC12TicketRequestDto {
        if (placa != null) {
            placa = placa.trim().toUpperCase().replace("-", "");
        }
    }
}