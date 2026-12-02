package br.com.smartpark.estacionamento.usecases.caderno02.uc05.service;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.repository.pagamento.PagamentoRepository;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC05Service {

    private final TicketRepository ticketRepository;
    private final PagamentoRepository pagamentoRepository;

    // RN1: só consulta; não cria pagamento nem calcula valor
    // RN2: pagamento inativo não aparece; pagamento ativo de R$ 0,00 é um pagamento existente
    @Transactional(readOnly = true)
    public PagamentoResponseDto consultar(Integer ticketId) {
        ticketRepository.findByTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));

        return pagamentoRepository.findByTicketTicketIdAndAtivoTrue(ticketId)
                .map(PagamentoResponseDto::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento não encontrado para o ticket " + ticketId + "."));
    }
}