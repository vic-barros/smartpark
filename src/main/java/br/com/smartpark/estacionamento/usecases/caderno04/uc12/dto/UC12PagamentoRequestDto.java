package br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UC12PagamentoRequestDto(

        @NotNull(message = "O ticket deve ser informado")
        Integer ticketId,

        @NotNull(message = "A data e hora do pagamento são obrigatórias")
        LocalDateTime dataHoraPagamento
) {
}