package br.com.smartpark.estacionamento.usecases.caderno07.uc19.service;

import br.com.smartpark.estacionamento.service.tipovaga.TipoVagaService;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import br.com.smartpark.estacionamento.usecases.caderno07.uc19.dto.UC19DisponibilidadeResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC19Service {

    private final TipoVagaService tipoVagaService;
    private final VagaService vagaService;

    @Transactional(readOnly = true)
    public UC19DisponibilidadeResponseDto consultar(Integer tipoVagaId) {
        tipoVagaService.buscarAtivo(tipoVagaId);

        return UC19DisponibilidadeResponseDto.de(tipoVagaId, vagaService.contarDisponibilidadePorTipo(tipoVagaId));
    }
}
