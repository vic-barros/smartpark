package br.com.smartpark.estacionamento.service.tarifa;

import br.com.smartpark.estacionamento.dto.request.tarifa.TarifaRequestDto;
import br.com.smartpark.estacionamento.dto.response.tarifa.TarifaResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.repository.tarifa.TarifaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarifaService {

    private final TarifaRepository tarifaRepository;

    // Várias tarifas podem ficar ativas ao mesmo tempo / Regra Professor
    @Transactional
    public TarifaResponseDto cadastrar(TarifaRequestDto req) {
        Tarifa salva = tarifaRepository.save(req.paraModel());
        return TarifaResponseDto.de(salva);
    }

    // Busca qualquer tarifa, ativa ou não: as antigas fazem parte do histórico
    @Transactional(readOnly = true)
    public TarifaResponseDto buscar(Integer id) {
        Tarifa tarifa = tarifaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tarifa " + id + " não encontrada."));
        return TarifaResponseDto.de(tarifa);
    }


    // Histórico completo, da mais recente para a mais antiga
    @Transactional(readOnly = true)
    public List<TarifaResponseDto> listar() {
        return tarifaRepository.findAll(Sort.by(Sort.Direction.DESC, "dataCadastro"))
                .stream()
                .map(TarifaResponseDto::de)
                .toList();
    }

    // A tarifa usada nas novas entradas: a ativa mais recente
    @Transactional(readOnly = true)
    public TarifaResponseDto buscarVigente() {
        return TarifaResponseDto.de(buscarVigenteEntidade());
    }

    @Transactional
    public void inativar(Integer id) {
        Tarifa tarifa = tarifaRepository.findById(id)
                .filter(Tarifa::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tarifa " + id + " não encontrada."));
        tarifa.setAtivo(false);
    }

    // Público: outros services/casos de uso pedem a tarifa vigente por aqui (devolve a ENTIDADE).
    // Quem recebe só lê ou associa; para alterar, use os métodos deste service.
    @Transactional(readOnly = true)
    public Tarifa buscarVigenteEntidade() {
        return tarifaRepository.findFirstByAtivoTrueOrderByDataCadastroDesc()
                .orElseThrow(() -> new RegraNegocioException("Nenhuma tarifa ativa cadastrada"));
    }

    // Público: tarifa ativa pelo id (devolve a ENTIDADE). Usado pelo UC20.
    // Quem recebe só lê ou associa; para alterar, use os métodos deste service.
    @Transactional(readOnly = true)
    public Tarifa buscarAtiva(Integer id) {
        return tarifaRepository.findById(id)
                .filter(Tarifa::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tarifa " + id + " não encontrada ou inativa."));
    }

    // Tarifas ativas com valor da primeira hora dentro da faixa (usado pelo UC03)
    @Transactional(readOnly = true)
    public Page<Tarifa> listarAtivasPorFaixaPrimeiraHora(BigDecimal minimo, BigDecimal maximo, Pageable pageable) {
        return tarifaRepository.findByAtivoTrueAndValorPrimeiraHoraBetween(minimo, maximo, pageable);
    }

    // Tarifas ativas com tolerância dentro da faixa (limites inclusivos), paginadas (usado pelo UC08)
    @Transactional(readOnly = true)
    public Page<Tarifa> listarAtivasPorFaixaTolerancia(Short minutosMin, Short minutosMax, Pageable pageable) {
        return tarifaRepository.findByAtivoTrueAndToleranciaMinutosBetween(minutosMin, minutosMax, pageable);
    }
}
