package br.com.smartpark.estacionamento.usecases.caderno05.uc15.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.usecases.caderno05.uc15.dto.UC15VagaRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC15Service {

    private final TicketRepository ticketRepository;
    private final VagaRepository vagaRepository;

    @Transactional
    public TicketResponseDto alterarVaga(Integer ticketId, UC15VagaRequestDto req) {
        Ticket ticket = ticketRepository.findByTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));

        if (ticket.getDataHoraSaida() != null)
            throw new RegraNegocioException("O ticket " + ticketId + " já foi encerrado e não pode ter a vaga alterada.");

        if (req.vagaId() == null) {
            ticket.setVaga(null);
            return TicketResponseDto.de(ticket);
        }

        Vaga vaga = vagaRepository.findById(req.vagaId())
                .filter(Vaga::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + req.vagaId() + " não encontrada ou inativa."));

        if (!vaga.getTipoVaga().getAtivo())
            throw new RecursoNaoEncontradoException(
                    "O tipo da vaga " + vaga.getCodigo() + " está inativo.");

        if (ticket.getVaga() != null && ticket.getVaga().getVagaId().equals(vaga.getVagaId()))
            return TicketResponseDto.de(ticket);

        if (vaga.getBloqueada())
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada.");
        if (ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(vaga.getVagaId(), ticketId))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada por outro ticket.");

        ticket.setVaga(vaga);
        return TicketResponseDto.de(ticket);
    }
}