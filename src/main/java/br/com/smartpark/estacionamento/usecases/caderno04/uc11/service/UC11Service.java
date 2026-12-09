package br.com.smartpark.estacionamento.usecases.caderno04.uc11.service;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.repository.pagamento.PagamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UC11Service {

    private final PagamentoRepository pagamentoRepository;

    @Transactional(readOnly = true)
    public Page<PagamentoResponseDto> consultar(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        if (!inicio.isBefore(fim))
            throw new ParametroInvalidoException("O início do período deve ser anterior ao fim.");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("dataHoraPagamento", "pagamentoId")
        );

        return pagamentoRepository
                .findByAtivoTrueAndDataHoraPagamentoGreaterThanEqualAndDataHoraPagamentoLessThan(inicio, fim, ordem)
                .map(PagamentoResponseDto::de);
    }
}