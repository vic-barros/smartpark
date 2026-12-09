package br.com.smartpark.estacionamento.usecases.caderno05.uc14.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.repository.tarifa.TarifaRepository;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketUpdateRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC14Service {

    private final TicketRepository ticketRepository;
    private final VeiculoRepository veiculoRepository;
    private final VagaRepository vagaRepository;
    private final TarifaRepository tarifaRepository;

    @Transactional
    public TicketResponseDto cadastrar(UC14TicketRequestDto req) {
        // Passo 1: referências ativas
        Veiculo veiculo = buscarVeiculoAtivo(req.placa());
        Tarifa tarifa = tarifaRepository.findFirstByAtivoTrueOrderByDataCadastroDesc()
                .orElseThrow(() -> new RegraNegocioException("Nenhuma tarifa ativa cadastrada"));

        // RN3: sequência de horários
        validarSaida(req.dataHoraEntrada(), req.dataHoraSaida());

        boolean ficaraAberto = req.dataHoraSaida() == null;

        // RN3: disponibilidade da vaga, quando informada
        Vaga vaga = null;
        if (req.vagaId() != null) {
            vaga = vagaRepository.findById(req.vagaId())
                    .filter(Vaga::getAtivo)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Vaga " + req.vagaId() + " não encontrada ou inativa."));
            if (ficaraAberto) {
                if (vaga.getBloqueada())
                    throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada.");
                if (ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNull(vaga.getVagaId()))
                    throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada.");
            }
        }

        // Passo 2 / RN1: um veículo só pode ter uma permanência aberta
        if (ficaraAberto && ticketRepository.existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNull(veiculo.getVeiculoId()))
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " já possui um ticket aberto.");

        // Passo 3: grava somente depois de todas as validações
        Ticket ticket = new Ticket();
        ticket.setVeiculo(veiculo);
        ticket.setVaga(vaga);
        ticket.setTarifa(tarifa);
        ticket.setDataHoraEntrada(req.dataHoraEntrada());
        ticket.setDataHoraSaida(req.dataHoraSaida());
        return TicketResponseDto.de(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponseDto atualizar(Integer ticketId, UC14TicketUpdateRequestDto req) {
        // Passo 1: referências ativas e estado final proposto
        Ticket ticket = ticketRepository.findByTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));
        Veiculo novoVeiculo = buscarVeiculoAtivo(req.placa());

        validarSaida(ticket.getDataHoraEntrada(), req.dataHoraSaida());

        boolean ficaraAberto = req.dataHoraSaida() == null;

        if (ficaraAberto) {
            // Passo 2 / RN2: procura outro ticket aberto do veículo, excluindo o próprio
            if (ticketRepository.existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(
                    novoVeiculo.getVeiculoId(), ticketId))
                throw new RegraNegocioException("O veículo " + novoVeiculo.getPlaca() + " já possui um ticket aberto.");

            // Reabrir um ticket com vaga: a vaga não pode estar com outro ticket aberto
            if (ticket.getVaga() != null
                    && ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(
                    ticket.getVaga().getVagaId(), ticketId))
                throw new RegraNegocioException("A vaga " + ticket.getVaga().getCodigo() + " está ocupada por outro ticket.");
        }

        // Passo 3: altera somente depois das validações (nada muda se alguma falhar)
        ticket.setVeiculo(novoVeiculo);
        ticket.setDataHoraSaida(req.dataHoraSaida());
        return TicketResponseDto.de(ticket);
    }

    private Veiculo buscarVeiculoAtivo(String placa) {
        return veiculoRepository.findByPlacaAndAtivoTrue(placa)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Veículo com placa " + placa + " não encontrado ou inativo."));
    }

    private void validarSaida(LocalDateTime entrada, LocalDateTime saida) {
        if (saida != null && saida.isBefore(entrada))
            throw new RegraNegocioException("A saída não pode ser anterior à entrada.");
    }
}