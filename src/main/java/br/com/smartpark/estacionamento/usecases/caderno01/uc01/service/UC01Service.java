package br.com.smartpark.estacionamento.usecases.caderno01.uc01.service;

import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@AllArgsConstructor
public class UC01Service {

    private final VeiculoRepository veiculoRepository;

    @Transactional(readOnly = true)
    public VeiculoResponseDto consultar(String placa) {
        String normalizada = placa.toUpperCase(Locale.ROOT).replace("-", "").trim();

        if (!normalizada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}"))
            throw new RegraNegocioException("Placa inválida (ABC1234 ou ABC1D23).");

        return veiculoRepository.findByPlacaAndAtivoTrue(normalizada)
                .map(VeiculoResponseDto::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado pela placa."));
    }

    // O Locale.ROOT no toUpperCase garante que a conversão para maiúsculas não dependa do idioma do computador


}
