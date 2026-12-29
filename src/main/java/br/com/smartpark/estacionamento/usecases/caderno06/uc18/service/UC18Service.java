package br.com.smartpark.estacionamento.usecases.caderno06.uc18.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.service.pagamento.PagamentoService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.usecases.caderno06.uc17.service.UC17CalculadoraPermanencia;
import br.com.smartpark.estacionamento.usecases.caderno06.uc18.dto.UC18SaidaRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC18Service {

    private final TicketService ticketService;
    private final PagamentoService pagamentoService;
    // Reutiliza o cálculo do UC17 (só faz contas, não acessa banco)
    private final UC17CalculadoraPermanencia calculadora;

    @Transactional
    public TicketResponseDto autorizarSaida(Integer ticketId, UC18SaidaRequestDto req) {
        LocalDateTime saida = req.dataHoraSaida();
        if (saida.getNano() != 0)
            throw new ParametroInvalidoException("A saída deve ter precisão de segundos, sem frações.");

        // Passo 1: ticket ativo e aberto
        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);
        // RN3: ticket já encerrado
        if (ticket.getDataHoraSaida() != null)
            throw new RegraNegocioException("O ticket " + ticketId + " já foi encerrado.");

        // Valor devido até o horário pedido
        BigDecimal valorDevido = calculadora.calcular(ticket, saida).valorDevido();

        // Passo 2: pagamento ativo. RN1: exigido mesmo quando o valor devido é zero
        Pagamento pagamento = pagamentoService.encontrarAtivoPorTicket(ticketId)
                .orElseThrow(() -> new RegraNegocioException(
                        "O ticket " + ticketId + " não possui pagamento ativo."));

        // RN2: o pagamento deve estar entre a entrada e a saída, inclusive
        LocalDateTime pagoEm = pagamento.getDataHoraPagamento();
        if (pagoEm.isBefore(ticket.getDataHoraEntrada()) || pagoEm.isAfter(saida))
            throw new RegraNegocioException("O pagamento deve ter sido feito entre a entrada e a saída.");

        // RN1: valor pago maior ou igual ao devido (sem troco e sem novo pagamento)
        if (pagamento.getValor().compareTo(valorDevido) < 0)
            throw new RegraNegocioException("O valor pago (R$ " + pagamento.getValor()
                    + ") não cobre o valor devido até a saída (R$ " + valorDevido + ").");

        // Passo 3: registra a saída; a vaga deixa de estar ocupada porque o ticket não está mais aberto
        ticketService.alterarSaida(ticket, saida);
        return TicketResponseDto.de(ticket);
    }
}
