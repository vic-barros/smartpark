package br.com.smartpark.estacionamento.service.tipovaga;

import br.com.smartpark.estacionamento.dto.request.tipovaga.TipoVagaRequestDto;
import br.com.smartpark.estacionamento.dto.response.tipovaga.TipoVagaResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.TipoVaga;
import br.com.smartpark.estacionamento.repository.tipovaga.TipoVagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoVagaService {

    private final TipoVagaRepository tipoVagaRepository;

    @Transactional
    public TipoVagaResponseDto cadastrar(TipoVagaRequestDto req) {
        if (tipoVagaRepository.existsByNomeIgnoreCase(req.nome()))
            throw new RegraNegocioException("Já existe um tipo de vaga com o nome " + req.nome());

        TipoVaga salvo = tipoVagaRepository.save(req.paraModel());
        return TipoVagaResponseDto.de(salvo);
    }

    @Transactional(readOnly = true)
    public TipoVagaResponseDto buscar(Integer id) {
        return TipoVagaResponseDto.de(buscarAtivo(id));
    }

    @Transactional
    public TipoVagaResponseDto atualizar(Integer id, TipoVagaRequestDto req) {
        TipoVaga tipoVaga = buscarAtivo(id);

        // Só verifica duplicidade se o nome mudou
        boolean nomeMudou = !tipoVaga.getNome().equalsIgnoreCase(req.nome());
        if (nomeMudou && tipoVagaRepository.existsByNomeIgnoreCase(req.nome()))
            throw new RegraNegocioException("Já existe um tipo de vaga com o nome " + req.nome());

        tipoVaga.setNome(req.nome());
        tipoVaga.setDescricao(req.descricao());
        tipoVaga.setExigeCredencial(req.exigeCredencial());
        return TipoVagaResponseDto.de(tipoVaga);
    }

    @Transactional
    public void inativar(Integer id) {
        TipoVaga tipoVaga = buscarAtivo(id);
        tipoVaga.setAtivo(false);
    }

    @Transactional(readOnly = true)
    public List<TipoVagaResponseDto> listar() {
        return tipoVagaRepository.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(TipoVagaResponseDto::de)
                .toList();
    }

    // Tipos ativos filtrados pelo campo exigeCredencial, paginados (usado pelo UC06)
    @Transactional(readOnly = true)
    public Page<TipoVaga> listarAtivosPorCredencial(boolean exigeCredencial, Pageable pageable) {
        return tipoVagaRepository.findByAtivoTrueAndExigeCredencial(exigeCredencial, pageable);
    }

    // Público: outros services/casos de uso pedem o tipo de vaga por aqui (devolve a ENTIDADE).
    // Quem recebe só lê ou associa; para alterar, use os métodos deste service.
    @Transactional(readOnly = true)
    public TipoVaga buscarAtivo(Integer id) {
        return tipoVagaRepository.findByTipoVagaIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tipo de vaga " + id + " não encontrado."));
    }

}
