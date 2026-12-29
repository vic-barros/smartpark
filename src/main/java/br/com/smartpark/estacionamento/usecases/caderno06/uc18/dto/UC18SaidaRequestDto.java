package br.com.smartpark.estacionamento.usecases.caderno06.uc18.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UC18SaidaRequestDto(

        @NotNull(message = "A data e hora de saída é obrigatória")
        LocalDateTime dataHoraSaida
) {
}
