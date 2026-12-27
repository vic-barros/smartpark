package br.com.smartpark.estacionamento.usecases.caderno05.uc14.service;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.service.tarifa.TarifaService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import br.com.smartpark.estacionamento.service.veiculo.VeiculoService;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketUpdateRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC14Service {

    private final TicketService ticketService;
    private final VeiculoService veiculoService;
    private final VagaService vagaService;
    private final TarifaService tarifaService;

    @Transactional
    public TicketResponseDto cadastrar(UC14TicketRequestDto req) {
        // Passo 1: referências ativas
        Veiculo veiculo = veiculoService.buscarAtivoPorPlaca(req.placa());
        Tarifa tarifa = tarifaService.buscarVigenteEntidade();

        // RN3: sequência de horários
        validarSaida(req.dataHoraEntrada(), req.dataHoraSaida());

        // A vaga é opcional: o ticket pode ser aberto antes de escolher a vaga
        Vaga vaga = (req.vagaId() != null) ? vagaService.buscarAtiva(req.vagaId()) : null;

        // Passos 2 e 3 / RN1 e RN3: disponibilidade e gravação ficam com o TicketService
        Ticket ticket = ticketService.cadastrarPermanencia(
                veiculo, vaga, tarifa, req.dataHoraEntrada(), req.dataHoraSaida());
        return TicketResponseDto.de(ticket);
    }

    @Transactional
    public TicketResponseDto atualizar(Integer ticketId, UC14TicketUpdateRequestDto req) {
        // Passo 1: referências ativas e estado final proposto
        Ticket ticket = ticketService.buscarAtivoPorId(ticketId);
        Veiculo novoVeiculo = veiculoService.buscarAtivoPorPlaca(req.placa());

        validarSaida(ticket.getDataHoraEntrada(), req.dataHoraSaida());

        // Passos 2 e 3 / RN2: validação de reabertura e alteração ficam com o TicketService
        ticketService.alterarPermanencia(ticket, novoVeiculo, req.dataHoraSaida());
        return TicketResponseDto.de(ticket);
    }

    // RN3: a saída, quando informada, não pode ser anterior à entrada
    private void validarSaida(LocalDateTime entrada, LocalDateTime saida) {
        if (saida != null && saida.isBefore(entrada))
            throw new RegraNegocioException("A saída não pode ser anterior à entrada.");
    }
}
