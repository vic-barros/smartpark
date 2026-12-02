package br.com.smartpark.estacionamento.usecases.caderno02.uc06.service;

import br.com.smartpark.estacionamento.dto.response.tipovaga.TipoVagaResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.repository.tipovaga.TipoVagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC06Service {

    private final TipoVagaRepository tipoVagaRepository;

    @Transactional(readOnly = true)
    public Page<TipoVagaResponseDto> consultar(String exige, Pageable pageable) {
        // Passo 1: aceitar somente "true" ou "false"
        boolean exigeCredencial = validarExige(exige);

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("nome", "tipoVagaId")
        );

        // RN1: só tipos ativos, filtrando pelo campo exigeCredencial (nunca pelo nome)
        return tipoVagaRepository
                .findByAtivoTrueAndExigeCredencial(exigeCredencial, ordem)
                .map(TipoVagaResponseDto::de);
    }

    private boolean validarExige(String exige) {
        if ("true".equalsIgnoreCase(exige)) return true;
        if ("false".equalsIgnoreCase(exige)) return false;
        throw new ParametroInvalidoException("O parâmetro 'exige' aceita somente true ou false.");
    }
}