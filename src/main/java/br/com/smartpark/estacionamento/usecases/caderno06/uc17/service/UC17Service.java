package br.com.smartpark.estacionamento.usecases.caderno06.uc17.service;

import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.usecases.caderno06.uc17.dto.UC17SimulacaoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC17Service {

    private final TicketService ticketService;
    private final UC17CalculadoraPermanencia calculadora;

    // Só simula: não grava saída nem pagamento (CA3)
    @Transactional(readOnly = true)
    public UC17SimulacaoResponseDto simular(Integer ticketId, LocalDateTime saida) {
        if (saida.getNano() != 0)
            throw new ParametroInvalidoException("A saída deve ter precisão de segundos, sem frações.");

        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);

        UC17CalculadoraPermanencia.Resultado r = calculadora.calcular(ticket, saida);
        return new UC17SimulacaoResponseDto(ticketId, saida, r.duracaoSegundos(), r.horasAdicionais(), r.valorDevido());
    }
}
