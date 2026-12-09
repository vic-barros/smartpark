package br.com.smartpark.estacionamento.usecases.caderno04.uc12.service;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.repository.pagamento.PagamentoRepository;
import br.com.smartpark.estacionamento.repository.tarifa.TarifaRepository;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import br.com.smartpark.estacionamento.service.ticket.CalculadoraTarifa;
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

    private final TicketRepository ticketRepository;
    private final PagamentoRepository pagamentoRepository;
    private final VeiculoRepository veiculoRepository;
    private final VagaRepository vagaRepository;
    private final TarifaRepository tarifaRepository;
    private final CalculadoraTarifa calculadoraTarifa;

    // Ticket

    @Transactional
    public TicketResponseDto cadastrarTicket(UC12TicketRequestDto req) {
        validarSaida(req.dataHoraEntrada(), req.dataHoraSaida());

        Veiculo veiculo = veiculoRepository.findByPlacaAndAtivoTrue(req.placa())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Veículo com placa " + req.placa() + " não encontrado"));

        Vaga vaga = vagaRepository.findById(req.vagaId())
                .filter(Vaga::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + req.vagaId() + " não encontrada"));

        // Ticket ainda aberto (sem saída): mesmas regras da entrada
        if (req.dataHoraSaida() == null) {
            if (ticketRepository.existsByVeiculoVeiculoIdAndDataHoraSaidaIsNull(veiculo.getVeiculoId()))
                throw new RegraNegocioException("O veículo " + req.placa() + " já possui um ticket aberto");
            if (vaga.getBloqueada())
                throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada");
            if (ticketRepository.existsByVagaVagaIdAndDataHoraSaidaIsNull(vaga.getVagaId()))
                throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada");
        }

        Tarifa tarifa = tarifaRepository.findFirstByAtivoTrueOrderByDataCadastroDesc()
                .orElseThrow(() -> new RegraNegocioException("Nenhuma tarifa ativa cadastrada"));

        Ticket ticket = new Ticket();
        ticket.setVeiculo(veiculo);
        ticket.setVaga(vaga);
        ticket.setTarifa(tarifa);
        ticket.setDataHoraEntrada(req.dataHoraEntrada());
        ticket.setDataHoraSaida(req.dataHoraSaida());

        return TicketResponseDto.de(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponseDto atualizarSaida(Integer ticketId, UC12SaidaRequestDto req) {
        // Passo 1: carregar o ticket e o pagamento ativo relacionado
        Ticket ticket = buscarTicketAtivo(ticketId);
        LocalDateTime novaSaida = req.dataHoraSaida();

        // RN1
        validarSaida(ticket.getDataHoraEntrada(), novaSaida);

        // RN3: revalidar o pagamento ativo com a nova saída, sem alterar o horário dele
        pagamentoRepository.findByTicketTicketIdAndAtivoTrue(ticketId)
                .ifPresent(pagamento -> validarPagamento(
                        pagamento.getDataHoraPagamento(), ticket.getDataHoraEntrada(), novaSaida));

        // Passo 2 concluído: só agora altera (nada muda se alguma validação falhar)
        ticket.setDataHoraSaida(novaSaida);
        return TicketResponseDto.de(ticket);
    }

    // Pagamento

    @Transactional
    public PagamentoResponseDto cadastrarPagamento(UC12PagamentoRequestDto req) {
        Ticket ticket = buscarTicketAtivo(req.ticketId());

        if (pagamentoRepository.existsByTicketTicketId(ticket.getTicketId()))
            throw new RegraNegocioException("O ticket " + ticket.getTicketId() + " já possui pagamento");

        // RN2: a partir da entrada e, se houver saída, até a saída (inclusive)
        validarPagamento(req.dataHoraPagamento(), ticket.getDataHoraEntrada(), ticket.getDataHoraSaida());

        Pagamento pagamento = new Pagamento();
        pagamento.setTicket(ticket);
        pagamento.setDataHoraPagamento(req.dataHoraPagamento());
        pagamento.setValor(calculadoraTarifa.calcular(ticket, req.dataHoraPagamento()));  // o valor nunca vem do cliente

        return PagamentoResponseDto.de(pagamentoRepository.save(pagamento));
    }

    @Transactional
    public PagamentoResponseDto atualizarPagamento(Integer pagamentoId, UC12PagamentoUpdateRequestDto req) {
        Pagamento pagamento = pagamentoRepository.findById(pagamentoId)
                .filter(Pagamento::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento " + pagamentoId + " não encontrado ou inativo."));
        Ticket ticket = buscarTicketAtivo(pagamento.getTicket().getTicketId());

        // O horário de um pagamento registrado não é alterado (coluna updatable = false):
        // em vez de ignorar a mudança em silêncio, a requisição é recusada.
        if (!pagamento.getDataHoraPagamento().isEqual(req.dataHoraPagamento()))
            throw new RegraNegocioException("O horário de um pagamento registrado não pode ser alterado.");

        // RN2: confirma que o pagamento continua compatível com o ticket
        validarPagamento(pagamento.getDataHoraPagamento(), ticket.getDataHoraEntrada(), ticket.getDataHoraSaida());
        return PagamentoResponseDto.de(pagamento);
    }

    // Validações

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

    private Ticket buscarTicketAtivo(Integer ticketId) {
        return ticketRepository.findByTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));
    }
}