package br.com.smartpark.estacionamento.usecases.caderno03.uc09.dto;

import jakarta.validation.constraints.NotNull;

// bloqueada=true bloqueia (motivo obrigatório); bloqueada=false libera (motivo ignorado)
public record UC09BloqueioRequestDto(

        @NotNull(message = "Informe se a vaga deve ser bloqueada (true) ou liberada (false).")
        Boolean bloqueada,

        String motivoBloqueio
) {
}