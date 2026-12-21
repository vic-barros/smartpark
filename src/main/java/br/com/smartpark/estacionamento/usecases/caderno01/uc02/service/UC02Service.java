package br.com.smartpark.estacionamento.usecases.caderno01.uc02.service;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.repository.tipovaga.TipoVagaRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.service.tipovaga.TipoVagaService;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC02Service {

    private final TipoVagaService tipoVagaService;
    private final VagaService vagaService;

    @Transactional(readOnly = true)
    public Page<VagaResponseDto> consultar(Integer tipoVagaId, Pageable pageable) {
        tipoVagaService.buscarAtivo(tipoVagaId);

        Pageable ordem = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by("codigo", "vagaId"));

        return vagaService.listarAtivasPorTipo(tipoVagaId, ordem)
                .map(VagaResponseDto::de);
    }
}