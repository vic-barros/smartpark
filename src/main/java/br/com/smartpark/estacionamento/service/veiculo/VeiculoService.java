package br.com.smartpark.estacionamento.service.veiculo;

import br.com.smartpark.estacionamento.dto.request.veiculo.VeiculoRequestDto;
import br.com.smartpark.estacionamento.dto.request.veiculo.VeiculoUpdateRequestDto;
import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.exception.PlacaJaCadastradaException;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.enums.TipoVeiculo;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.repository.veiculo.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor // Gera o construtor com argumentos obrigatórios
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;

    @Transactional
    public VeiculoResponseDto cadastrar(VeiculoRequestDto req) {
        if (veiculoRepository.existsByPlaca(req.placa()))
            throw new PlacaJaCadastradaException(req.placa());

        Veiculo salvo = veiculoRepository.save(req.paraModel());
        return VeiculoResponseDto.de(salvo);
    }

    @Transactional(readOnly = true)
    public VeiculoResponseDto buscar(Integer id) {
        return VeiculoResponseDto.de(buscarAtivo(id));
    }

    @Transactional(readOnly = true)
    public Page<VeiculoResponseDto> listar(Pageable pageable) {
        return veiculoRepository.findByAtivoTrue(pageable).map(VeiculoResponseDto::de);
    }

    @Transactional
    public VeiculoResponseDto atualizar(Integer id, VeiculoUpdateRequestDto req) {
        Veiculo veiculo = buscarAtivo(id);
        veiculo.setModelo(req.modelo());
        veiculo.setCor(req.cor());
        veiculo.setTipoVeiculo(req.tipoVeiculo());
        return VeiculoResponseDto.de(veiculo);
    }

    @Transactional
    public void inativar(Integer id) {
        Veiculo veiculo = buscarAtivo(id);
        veiculo.setAtivo(false);
    }

    private Veiculo buscarAtivo(Integer id) {
        return veiculoRepository.findByVeiculoIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Veículo " + id + " não encontrado."));
    }

    // Método para outros services/casos de uso: aplica as regras de placa
    // (normalização e formato) e devolve a ENTIDADE, para uso dentro da transação.
    @Transactional(readOnly = true)
    public Veiculo buscarAtivoPorPlaca(String placa) {
        String normalizada = placa.toUpperCase(Locale.ROOT).replace("-", "").trim();

        if (!normalizada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}"))
            throw new RegraNegocioException("Placa inválida (ABC1234 ou ABC1D23).");

        return veiculoRepository.findByPlacaAndAtivoTrue(normalizada)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Veículo não encontrado pela placa."));

        // O Locale.ROOT no toUpperCase garante que a conversão para maiúsculas não dependa do idioma do computador
    }

    // Veículos ativos cujo modelo contém o trecho (sem diferenciar maiúsculas), paginados (usado pelo UC07)
    @Transactional(readOnly = true)
    public Page<Veiculo> listarAtivosPorModelo(String trecho, Pageable pageable) {
        return veiculoRepository.findByAtivoTrueAndModeloContainingIgnoreCase(trecho, pageable);
    }

    // Total de veículos ativos por tipo, contado no banco (GROUP BY) (usado pelo UC13).
    // Só aparecem os tipos que têm veículos; completar com zero é regra do caso de uso.
    @Transactional(readOnly = true)
    public Map<TipoVeiculo, Long> contarAtivosPorTipo() {
        Map<TipoVeiculo, Long> contagem = new EnumMap<>(TipoVeiculo.class);
        veiculoRepository.totalPorTipo()
                .forEach(linha -> contagem.put(linha.getTipo(), linha.getTotal()));
        return contagem;
    }
}
