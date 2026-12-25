package br.com.smartpark.estacionamento.usecases.caderno03.uc09.service;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import br.com.smartpark.estacionamento.usecases.caderno03.uc09.dto.UC09BloqueioRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC09Service {

    private final VagaService vagaService;

    @Transactional
    public VagaResponseDto alterarBloqueio(Integer vagaId, UC09BloqueioRequestDto req) {
        // Passo 1: localizar a vaga ativa
        Vaga vaga = vagaService.buscarAtiva(vagaId);

        // Passo 2: quem altera o estado da vaga é o VagaService (dono do domínio)
        if (req.bloqueada()) {
            vagaService.aplicarBloqueio(vaga, validarMotivo(req.motivoBloqueio()));
        } else {
            // RN2: liberar limpa o motivo; repetir a liberação também retorna 200
            vagaService.liberarBloqueio(vaga);
        }

        // Passo 3: o dirty checking grava a alteração ao final da transação
        return VagaResponseDto.de(vaga);
    }

    // RN1: motivo obrigatório, de 3 a 255 caracteres após o trim (regra deste caso de uso: 400)
    private String validarMotivo(String motivo) {
        String motivoLimpo = (motivo == null) ? "" : motivo.trim();
        if (motivoLimpo.length() < 3 || motivoLimpo.length() > 255)
            throw new ParametroInvalidoException("O motivo do bloqueio deve ter de 3 a 255 caracteres.");
        return motivoLimpo;
    }
}
