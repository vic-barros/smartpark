package br.com.smartpark.estacionamento.usecases.caderno02.uc05.service;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.service.pagamento.PagamentoService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC05Service {

    private final TicketService ticketService;
    private final PagamentoService pagamentoService;

    // RN1: só consulta; não cria pagamento nem calcula valor
    // RN2: pagamento inativo não aparece; pagamento ativo de R$ 0,00 é um pagamento existente
    @Transactional(readOnly = true)
    public PagamentoResponseDto consultar(Integer ticketId) {
        // Primeiro o ticket: 404 se inexistente ou inativo
        ticketService.buscarAtivoPorId(ticketId);

        // Depois o pagamento ativo desse ticket: 404 se não houver
        return PagamentoResponseDto.de(pagamentoService.buscarAtivoPorTicket(ticketId));
    }
}