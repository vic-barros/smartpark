package br.com.smartpark.estacionamento.repository.vaga;

import br.com.smartpark.estacionamento.model.Vaga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VagaRepository extends JpaRepository<Vaga, Integer> {

    // Busca se existe o código requisitado
    boolean existsByCodigo(String codigo);

    // Busca pelo codigo unico
    Optional<Vaga> findByCodigo(String codigo);

    // Lista as vagas ativas em ordem de código
    List<Vaga> findByAtivoTrueOrderByCodigoAsc();

    @Query("""
            SELECT v FROM Vaga v
            WHERE v.ativo = true
                AND v.bloqueada = false
                AND NOT EXISTS (
                    SELECT t FROM Ticket t
                    WHERE t.vaga = v AND t.dataHoraSaida IS NULL
              )
            """)
    List<Vaga> buscarVagasLivres();

    @Query("""
            SELECT v FROM Vaga v
            WHERE EXISTS (
                    SELECT t FROM Ticket t
                    WHERE t.vaga = v AND t.dataHoraSaida IS NULL
              )
            """)
    List<Vaga> buscarVagasOcupadas();

    // A vaga tem ticket em aberto (ativo e sem saída)? Consulta de leitura que olha a tabela
    // Ticket, para o VagaService não depender do TicketRepository nem do TicketService.
    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM Ticket t
            WHERE t.vaga.vagaId = :vagaId AND t.ativo = true AND t.dataHoraSaida IS NULL
            """)
    boolean estaOcupada(@Param("vagaId") Integer vagaId);

    // UC02: vagas ativas de um tipo, paginadas
    Page<Vaga> findByAtivoTrueAndTipoVaga_TipoVagaId(Integer tipoVagaId, Pageable pageable);


}
