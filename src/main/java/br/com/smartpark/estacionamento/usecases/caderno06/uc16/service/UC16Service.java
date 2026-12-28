package br.com.smartpark.estacionamento.usecases.caderno06.uc16.service;

import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.service.pagamento.PagamentoService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.usecases.caderno06.uc16.dto.UC16ResumoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC16Service {


    private final TicketService ticketService;
    private final PagamentoService pagamentoService;

    @Transactional(readOnly = true)
    public UC16ResumoResponseDto resumir(Integer ticketId) {

        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);

        Pagamento pagamento = pagamentoService.encontrarAtivoPorTicket(ticketId).orElse(null);

        return UC16ResumoResponseDto.de(ticket, pagamento);
    }
}
