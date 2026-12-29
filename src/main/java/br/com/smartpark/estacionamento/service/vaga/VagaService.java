package br.com.smartpark.estacionamento.service.vaga;

import br.com.smartpark.estacionamento.dto.request.vaga.VagaBloqueioRequestDto;
import br.com.smartpark.estacionamento.dto.request.vaga.VagaRequestDto;
import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.TipoVaga;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.repository.vaga.DisponibilidadeVagas;
import br.com.smartpark.estacionamento.repository.vaga.VagaRepository;
import br.com.smartpark.estacionamento.service.tipovaga.TipoVagaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VagaService {

    private final VagaRepository vagaRepository;
    private final TipoVagaService tipoVagaService;

    @Transactional
    public VagaResponseDto cadastrar(VagaRequestDto req) {
        if (vagaRepository.existsByCodigo(req.codigo()))
            throw new RegraNegocioException("Já existe uma vaga com o código " + req.codigo());

        TipoVaga tipoVaga = tipoVagaService.buscarAtivo(req.tipoVagaId());
        Vaga salva = vagaRepository.save(req.paraModel(tipoVaga));
        return VagaResponseDto.de(salva);
    }

    @Transactional(readOnly = true)
    public VagaResponseDto buscar(Integer id) {
        return VagaResponseDto.de(buscarAtiva(id));
    }

    @Transactional(readOnly = true)
    public List<VagaResponseDto> listar() {
        return vagaRepository.findByAtivoTrueOrderByCodigoAsc()
                .stream()
                .map(VagaResponseDto::de)
                .toList();
    }

    // Regra: consultar vagas livres
    @Transactional(readOnly = true)
    public List<VagaResponseDto> listarLivres() {
        return vagaRepository.buscarVagasLivres()
                .stream()
                .map(VagaResponseDto::de)
                .toList();
    }

    // Regra: consultar vagas ocupadas
    @Transactional(readOnly = true)
    public List<VagaResponseDto> listarOcupadas() {
        return vagaRepository.buscarVagasOcupadas()
                .stream()
                .map(VagaResponseDto::de)
                .toList();
    }

    @Transactional
    public VagaResponseDto atualizar(Integer id, VagaRequestDto req) {
        Vaga vaga = buscarAtiva(id);

        // Só verifica duplicidade se o código mudou
        boolean codigoMudou = !vaga.getCodigo().equals(req.codigo());
        if (codigoMudou && vagaRepository.existsByCodigo(req.codigo()))
            throw new RegraNegocioException("Já existe uma vaga com o código " + req.codigo());

        vaga.setCodigo(req.codigo());
        vaga.setTipoVaga(tipoVagaService.buscarAtivo(req.tipoVagaId()));
        return VagaResponseDto.de(vaga);
    }

    @Transactional
    public VagaResponseDto bloquear(Integer id, VagaBloqueioRequestDto req) {
        Vaga vaga = buscarAtiva(id);

        if (vaga.getBloqueada())
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " já está bloqueada");
        if (estaOcupada(vaga))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada e não pode ser bloqueada");

        vaga.setBloqueada(true);
        vaga.setMotivoBloqueio(req.motivoBloqueio());
        return VagaResponseDto.de(vaga);
    }

    @Transactional
    public VagaResponseDto desbloquear(Integer id) {
        Vaga vaga = buscarAtiva(id);

        if (!vaga.getBloqueada())
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " não está bloqueada");

        vaga.setBloqueada(false);
        vaga.setMotivoBloqueio(null);
        return VagaResponseDto.de(vaga);
    }

    // Bloqueio usado pelo UC09: recebe a vaga já carregada na transação do caso de uso.
    // Diferente de bloquear(): bloquear de novo só atualiza o motivo (não dá erro).
    @Transactional
    public void aplicarBloqueio(Vaga vaga, String motivo) {
        if (estaOcupada(vaga))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada e não pode ser bloqueada.");

        vaga.setBloqueada(true);
        vaga.setMotivoBloqueio(motivo);
    }

    // Liberação usada pelo UC09: limpa o motivo; liberar de novo também não dá erro.
    @Transactional
    public void liberarBloqueio(Vaga vaga) {
        vaga.setBloqueada(false);
        vaga.setMotivoBloqueio(null);
    }

    @Transactional
    public void inativar(Integer id) {
        Vaga vaga = buscarAtiva(id);

        if (estaOcupada(vaga))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada e não pode ser inativada");

        vaga.setAtivo(false);
    }

    private boolean estaOcupada(Vaga vaga) {
        return vagaRepository.estaOcupada(vaga.getVagaId());
    }

    // Público: outros services/casos de uso pedem a vaga por aqui (devolve a ENTIDADE)
    // Quem recebe só lê ou associa; para alterar, use os métodos deste service.
    @Transactional(readOnly = true)
    public Vaga buscarAtiva(Integer id) {
        return vagaRepository.findById(id)
                .filter(Vaga::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + id + " não encontrada."));
    }

    // Vaga ativa cujo tipo também está ativo (usado pelo UC15). Devolve a ENTIDADE.
    @Transactional(readOnly = true)
    public Vaga buscarAtivaComTipoAtivo(Integer id) {
        Vaga vaga = buscarAtiva(id);
        if (!vaga.getTipoVaga().getAtivo())
            throw new RecursoNaoEncontradoException("O tipo da vaga " + vaga.getCodigo() + " está inativo.");
        return vaga;
    }

    // Contagem das vagas ativas de um tipo: total, bloqueadas e ocupadas (usado pelo UC19)
    @Transactional(readOnly = true)
    public DisponibilidadeVagas contarDisponibilidadePorTipo(Integer tipoVagaId) {
        return vagaRepository.contarDisponibilidadePorTipo(tipoVagaId);
    }

    // Vagas ativas de um tipo, paginadas (usado pelo UC02)
    @Transactional(readOnly = true)
    public Page<Vaga> listarAtivasPorTipo(Integer tipoVagaId, Pageable pageable) {
        return vagaRepository.findByAtivoTrueAndTipoVaga_TipoVagaId(tipoVagaId, pageable);
    }
}