package br.com.smartpark.estacionamento.usecases.caderno05.uc13.dto;

import br.com.smartpark.estacionamento.enums.TipoVeiculo;

public record UC13TotalPorTipoResponseDto(
        TipoVeiculo tipo,
        Long total
) {
}