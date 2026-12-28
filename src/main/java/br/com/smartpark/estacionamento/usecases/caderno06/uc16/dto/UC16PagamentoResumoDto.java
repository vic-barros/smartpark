package br.com.smartpark.estacionamento.usecases.caderno06.uc16.dto;

import br.com.smartpark.estacionamento.model.Pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Parte do resumo com o pagamento ativo do ticket
public record UC16PagamentoResumoDto(
        Integer pagamentoId,
        BigDecimal valor,
        LocalDateTime dataHoraPagamento
) {
    public static UC16PagamentoResumoDto de(Pagamento pagamento) {
        return new UC16PagamentoResumoDto(
                pagamento.getPagamentoId(),
                pagamento.getValor(),
                pagamento.getDataHoraPagamento());
    }
}
