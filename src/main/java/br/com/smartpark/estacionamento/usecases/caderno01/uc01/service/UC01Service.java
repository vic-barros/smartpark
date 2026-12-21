package br.com.smartpark.estacionamento.usecases.caderno01.uc01.service;

import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import br.com.smartpark.estacionamento.service.veiculo.VeiculoService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@AllArgsConstructor
public class UC01Service {

    // O caso de uso pede ao service dono do domínio, nunca ao repository dele
    private final VeiculoService veiculoService;

    @Transactional(readOnly = true)
    public VeiculoResponseDto consultar(String placa) {
        return
                VeiculoResponseDto.de(veiculoService.buscarAtivoPorPlaca(placa));

    }


}
