package br.com.smartpark.estacionamento.usecases.caderno02.uc04.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UC04Service {

    private final TicketRepository ticketRepository;

    // RN1: busca pelo token completo, sem prefixo e sem alterá-lo
    // RN2: ticket encerrado, mas ainda ativo, também é encontrado
    @Transactional(readOnly = true)
    public TicketResponseDto consultar(UUID token) {
        return ticketRepository.findByQrCodeTokenAndAtivoTrue(token)
                .map(TicketResponseDto::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket não encontrado para o token informado."));
    }
}