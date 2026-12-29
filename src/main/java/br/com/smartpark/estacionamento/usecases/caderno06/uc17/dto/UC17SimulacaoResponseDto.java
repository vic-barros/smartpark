package br.com.smartpark.estacionamento.usecases.caderno06.uc17.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UC17SimulacaoResponseDto(
        Integer ticketId,
        LocalDateTime saidaSimulada,
        long duracaoSegundos,
        long horasAdicionais,
        BigDecimal valorDevido
) {
}
