package br.com.smartpark.estacionamento.usecases.caderno01.uc02.service;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.repository.tipovaga.TipoVagaRepository;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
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

    private final VagaRepository vagaRepository;
    private final TipoVagaRepository tipoVagaRepository;

    @Transactional(readOnly = true)
    public Page<VagaResponseDto> consultar(Integer tipoVagaId, Pageable pageable) {

        tipoVagaRepository
                .findByTipoVagaIdAndAtivoTrue(tipoVagaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de vaga inexistente ou inativo."));

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("codigo", "vagaId")
        );

        return vagaRepository
                .findByAtivoTrueAndTipoVaga_TipoVagaId(tipoVagaId, ordem)
                .map(VagaResponseDto::de);
    }
}