package br.com.smartpark.estacionamento.usecases.caderno04.uc10.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC10Service {

    private final TicketRepository ticketRepository;

    @Transactional(readOnly = true)
    public Page<TicketResponseDto> consultar(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        if (!inicio.isBefore(fim))
            throw new ParametroInvalidoException("O início do intervalo deve ser anterior ao fim.");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("dataHoraEntrada", "ticketId")
        );

        return ticketRepository
                .findByAtivoTrueAndDataHoraEntradaGreaterThanEqualAndDataHoraEntradaLessThan(inicio, fim, ordem)
                .map(TicketResponseDto::de);
    }
}