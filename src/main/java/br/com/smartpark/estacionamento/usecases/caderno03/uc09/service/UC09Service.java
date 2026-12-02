package br.com.smartpark.estacionamento.usecases.caderno03.uc09.service;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.usecases.caderno03.uc09.dto.UC09BloqueioRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC09Service {

    private final VagaRepository vagaRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public VagaResponseDto alterarBloqueio(Integer vagaId, UC09BloqueioRequestDto req) {
        // Passo 1: localizar a vaga ativa
        Vaga vaga = vagaRepository.findById(vagaId)
                .filter(Vaga::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + vagaId + " não encontrada ou inativa."));

        if (req.bloqueada()) {
            bloquear(vaga, req.motivoBloqueio());
        } else {
            liberar(vaga);
        }

        // Passo 3: o dirty checking grava a alteração ao final da transação
        return VagaResponseDto.de(vaga);
    }

    private void bloquear(Vaga vaga, String motivo) {
        // RN1: motivo obrigatório, de 3 a 255 caracteres após o trim
        String motivoLimpo = (motivo == null) ? "" : motivo.trim();
        if (motivoLimpo.length() < 3 || motivoLimpo.length() > 255)
            throw new ParametroInvalidoException("O motivo do bloqueio deve ter de 3 a 255 caracteres.");

        // RN1: vaga ocupada não pode ser bloqueada (impedimento operacional: 422)
        if (ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNull(vaga.getVagaId()))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada e não pode ser bloqueada.");

        vaga.setBloqueada(true);
        vaga.setMotivoBloqueio(motivoLimpo);
    }

    // RN2: liberar limpa o motivo; repetir a liberação também retorna 200
    private void liberar(Vaga vaga) {
        vaga.setBloqueada(false);
        vaga.setMotivoBloqueio(null);
    }
}