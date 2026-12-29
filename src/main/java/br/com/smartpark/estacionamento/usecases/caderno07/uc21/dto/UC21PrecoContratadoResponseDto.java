package br.com.smartpark.estacionamento.usecases.caderno07.uc21.dto;

import br.com.smartpark.estacionamento.usecases.caderno07.uc21.model.UC21PrecoContratado;

import java.math.BigDecimal;

public record UC21PrecoContratadoResponseDto(
        Integer ticketId,
        BigDecimal valorPrimeiraHoraAplicado,
        BigDecimal valorHoraAdicionalAplicado,
        Short toleranciaMinutosAplicada
) {
    public static UC21PrecoContratadoResponseDto de(Integer ticketId, UC21PrecoContratado preco) {
        return new UC21PrecoContratadoResponseDto(
                ticketId,
                preco.getValorPrimeiraHoraAplicado(),
                preco.getValorHoraAdicionalAplicado(),
                preco.getToleranciaMinutosAplicada());
    }
}
