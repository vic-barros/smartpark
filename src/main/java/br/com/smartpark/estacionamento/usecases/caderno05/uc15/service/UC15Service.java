package br.com.smartpark.estacionamento.usecases.caderno05.uc15.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.usecases.caderno05.uc15.dto.UC15VagaRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC15Service {

    private final TicketService ticketService;

    @Transactional
    public TicketResponseDto alterarVaga(Integer ticketId, UC15VagaRequestDto req) {
        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);

        ticketService.alterarVaga(ticket, req.vagaId());
        return TicketResponseDto.de(ticket);
    }
}
