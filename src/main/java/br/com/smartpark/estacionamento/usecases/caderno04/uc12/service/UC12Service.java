package br.com.smartpark.estacionamento.usecases.caderno04.uc12.service;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.service.pagamento.PagamentoService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import br.com.smartpark.estacionamento.service.veiculo.VeiculoService;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12PagamentoRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12PagamentoUpdateRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12SaidaRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12TicketRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC12Service {

    private final TicketService ticketService;
    private final PagamentoService pagamentoService;
    private final VeiculoService veiculoService;
    private final VagaService vagaService;

    // Ticket

    @Transactional
    public TicketResponseDto cadastrarTicket(UC12TicketRequestDto req) {
        // RN1
        validarSaida(req.dataHoraEntrada(), req.dataHoraSaida());

        Veiculo veiculo = veiculoService.buscarAtivoPorPlaca(req.placa());
        Vaga vaga = vagaService.buscarAtiva(req.vagaId());

        // Regras de ticket aberto, tarifa vigente e gravação ficam com o TicketService
        Ticket ticket = ticketService.cadastrarComHorarios(
                veiculo, vaga, req.dataHoraEntrada(), req.dataHoraSaida());
        return TicketResponseDto.de(ticket);
    }

    @Transactional
    public TicketResponseDto atualizarSaida(Integer ticketId, UC12SaidaRequestDto req) {
        // Passo 1: carregar o ticket e o pagamento ativo relacionado
        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);
        LocalDateTime novaSaida = req.dataHoraSaida();

        // RN1
        validarSaida(ticket.getDataHoraEntrada(), novaSaida);

        // RN3: revalidar o pagamento ativo com a nova saída, sem alterar o horário dele
        pagamentoService.encontrarAtivoPorTicket(ticketId)
                .ifPresent(pagamento -> validarPagamento(
                        pagamento.getDataHoraPagamento(), ticket.getDataHoraEntrada(), novaSaida));

        // Passo 2 concluído: só agora altera (nada muda se alguma validação falhar)
        ticketService.alterarSaida(ticket, novaSaida);
        return TicketResponseDto.de(ticket);
    }

    // Pagamento

    @Transactional
    public PagamentoResponseDto cadastrarPagamento(UC12PagamentoRequestDto req) {
        Ticket ticket = ticketService.buscarAtivoPorId(req.ticketId());

        // RN2: a partir da entrada e, se houver saída, até a saída (inclusive)
        validarPagamento(req.dataHoraPagamento(), ticket.getDataHoraEntrada(), ticket.getDataHoraSaida());

        // "Já possui pagamento", cálculo do valor e gravação ficam com o PagamentoService
        Pagamento pagamento = pagamentoService.cadastrarComHorario(ticket, req.dataHoraPagamento());
        return PagamentoResponseDto.de(pagamento);
    }

    @Transactional
    public PagamentoResponseDto atualizarPagamento(Integer pagamentoId, UC12PagamentoUpdateRequestDto req) {
        Pagamento pagamento = pagamentoService.buscarAtivoPorId(pagamentoId);
        Ticket ticket = ticketService.buscarAtivoPorId(pagamento.getTicket().getTicketId());

        // O horário de um pagamento registrado não é alterado (coluna updatable = false):
        // em vez de ignorar a mudança em silêncio, a requisição é recusada.
        if (!pagamento.getDataHoraPagamento().isEqual(req.dataHoraPagamento()))
            throw new RegraNegocioException("O horário de um pagamento registrado não pode ser alterado.");

        // RN2: confirma que o pagamento continua compatível com o ticket
        validarPagamento(pagamento.getDataHoraPagamento(), ticket.getDataHoraEntrada(), ticket.getDataHoraSaida());
        return PagamentoResponseDto.de(pagamento);
    }

    // Validações deste caso de uso (cruzam horários de ticket e pagamento)

    private void validarSaida(LocalDateTime entrada, LocalDateTime saida) {
        if (saida != null && saida.isBefore(entrada))
            throw new RegraNegocioException("A saída não pode ser anterior à entrada.");
    }

    private void validarPagamento(LocalDateTime pagamento, LocalDateTime entrada, LocalDateTime saida) {
        if (pagamento.isBefore(entrada))
            throw new RegraNegocioException("O pagamento não pode ser anterior à entrada.");
        if (saida != null && pagamento.isAfter(saida))
            throw new RegraNegocioException("O pagamento não pode ser posterior à saída.");
    }
}
