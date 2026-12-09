package br.com.smartpark.estacionamento.usecases.caderno05.uc13.service;

import br.com.smartpark.estacionamento.enums.TipoVeiculo;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import br.com.smartpark.estacionamento.usecases.caderno05.uc13.dto.UC13TotalPorTipoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UC13Service {

    private final VeiculoRepository veiculoRepository;

    @Transactional(readOnly = true)
    public List<UC13TotalPorTipoResponseDto> contar() {
        // Passo 1: o banco conta só as categorias que têm veículos ativos
        Map<TipoVeiculo, Long> contagem = new EnumMap<>(TipoVeiculo.class);
        veiculoRepository.totalPorTipo()
                .forEach(linha -> contagem.put(linha.getTipo(), linha.getTotal()));

        // Passos 2 e 3: as quatro categorias, na ordem do enum, com zero onde não houver veículos
        return Arrays.stream(TipoVeiculo.values())
                .map(tipo -> new UC13TotalPorTipoResponseDto(tipo, contagem.getOrDefault(tipo, 0L)))
                .toList();
    }
}