package br.com.smartpark.estacionamento.usecases.caderno03.uc08.service;

import br.com.smartpark.estacionamento.dto.response.tarifa.TarifaResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.repository.tarifa.TarifaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC08Service {

    private static final int LIMITE_MAXIMO = 32767;   // maior valor de um smallint (Short)

    private final TarifaRepository tarifaRepository;

    @Transactional(readOnly = true)
    public Page<TarifaResponseDto> consultar(Integer minutosMin, Integer minutosMax, Pageable pageable) {
        // RN1: limites entre 0 e 32767, com minutosMin <= minutosMax
        if (minutosMin < 0 || minutosMax < 0
                || minutosMin > LIMITE_MAXIMO || minutosMax > LIMITE_MAXIMO
                || minutosMin > minutosMax)
            throw new ParametroInvalidoException(
                    "Informe limites entre 0 e 32767, com minutosMin menor ou igual a minutosMax.");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("toleranciaMinutos", "tarifaId")
        );

        // RN2: só tarifas ativas; não calcula cobrança
        return tarifaRepository
                .findByAtivoTrueAndToleranciaMinutosBetween(minutosMin.shortValue(), minutosMax.shortValue(), ordem)
                .map(TarifaResponseDto::de);
    }
}