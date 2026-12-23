package br.com.smartpark.estacionamento.usecases.caderno02.uc04.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UC04Service {

    private final TicketService ticketService;

    @Transactional(readOnly = true)
    public TicketResponseDto consultar(UUID token) {
        return
                TicketResponseDto.de(ticketService.buscarAtivoPorToken(token));
    }
}