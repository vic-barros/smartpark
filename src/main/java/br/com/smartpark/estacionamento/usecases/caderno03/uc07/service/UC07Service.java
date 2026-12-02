package br.com.smartpark.estacionamento.usecases.caderno03.uc07.service;

import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.exception.ParametroInvalidoException;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC07Service {

    private final VeiculoRepository veiculoRepository;

    @Transactional(readOnly = true)
    public Page<VeiculoResponseDto> consultar(String trecho, Pageable pageable) {
        String limpo = trecho.trim();

        if (limpo.length() < 2 || limpo.length() > 50)
            throw new ParametroInvalidoException("O trecho do modelo deve ter de 2 a 50 caracteres.");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("modelo", "veiculoId")
        );

        return veiculoRepository
                .findByAtivoTrueAndModeloContainingIgnoreCase(limpo, ordem)
                .map(VeiculoResponseDto::de);
    }
}