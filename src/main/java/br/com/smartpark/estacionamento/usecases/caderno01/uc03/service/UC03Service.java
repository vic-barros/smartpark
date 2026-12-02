package br.com.smartpark.estacionamento.usecases.caderno01.uc03.service;

import br.com.smartpark.estacionamento.dto.response.tarifa.TarifaResponseDto;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.repository.tarifa.TarifaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UC03Service {

    private final TarifaRepository tarifaRepository;

    @Transactional(readOnly = true)
    public Page<TarifaResponseDto> consultar(BigDecimal minimo, BigDecimal maximo, Pageable pageable) {
        if (minimo.signum() < 0 || maximo.signum() < 0
                || minimo.scale() > 2 || maximo.scale() > 2
                || minimo.compareTo(maximo) > 0)
            throw new RegraNegocioException("Informe uma faixa não negativa, ordenada e com até duas casas decimais.");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("valorPrimeiraHora", "tarifaId")
        );

        return tarifaRepository
                .findByAtivoTrueAndValorPrimeiraHoraBetween(minimo, maximo, ordem)
                .map(TarifaResponseDto::de);
    }
}