package br.com.smartpark.estacionamento.repository.tipovaga;

import br.com.smartpark.estacionamento.model.TipoVaga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import java.util.List;

@Repository
public interface TipoVagaRepository extends JpaRepository<TipoVaga, Integer> {

    // Vai retornar um booleano se existir vaga com o mesmo nome
    boolean existsByNomeIgnoreCase(String nome);

    // Lista os tipos de vagas ativos em ordem crescente pelo nome
    List<TipoVaga> findByAtivoTrueOrderByNomeAsc();

    // UC02: busca um tipo de vaga ativo pelo id
    Optional<TipoVaga> findByTipoVagaIdAndAtivoTrue(Integer tipoVagaId);

    // UC06: tipos ativos que exigem (ou não) credencial
    Page<TipoVaga> findByAtivoTrueAndExigeCredencial(Boolean exigeCredencial, Pageable pageable);

}
