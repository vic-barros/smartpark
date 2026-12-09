package br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto;

import java.time.LocalDateTime;

// Atualização do ticket: só a saída pode mudar (a entrada é updatable = false)
public record UC12SaidaRequestDto(
        LocalDateTime dataHoraSaida   // null reabre o ticket
) {
}