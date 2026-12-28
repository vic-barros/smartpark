package br.com.smartpark.estacionamento.usecases.caderno06.uc16.dto;

import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Ticket;

import java.time.LocalDateTime;

// Resumo do atendimento: dados que hoje estão espalhados entre ticket, veículo, vaga, tarifa e pagamento
public record UC16ResumoResponseDto(
        Integer ticketId,
        String placa,
        String modelo,
        String codigoVaga,
        String descricaoTarifa,
        LocalDateTime dataHoraEntrada,
        LocalDateTime dataHoraSaida,
        UC16PagamentoResumoDto pagamento
) {

    public static UC16ResumoResponseDto de(Ticket ticket, Pagamento pagamento) {
        return new UC16ResumoResponseDto(
                ticket.getTicketId(),
                ticket.getVeiculo().getPlaca(),
                ticket.getVeiculo().getModelo(),
                ticket.getVaga() != null ? ticket.getVaga().getCodigo() : null,
                ticket.getTarifa().getDescricao(),
                ticket.getDataHoraEntrada(),
                ticket.getDataHoraSaida(),
                pagamento != null ? UC16PagamentoResumoDto.de(pagamento) : null);
    }
}
