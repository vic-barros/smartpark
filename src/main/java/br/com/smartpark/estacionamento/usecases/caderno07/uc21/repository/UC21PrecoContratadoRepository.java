package br.com.smartpark.estacionamento.usecases.caderno07.uc21.repository;

import br.com.smartpark.estacionamento.usecases.caderno07.uc21.model.UC21PrecoContratado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UC21PrecoContratadoRepository extends JpaRepository<UC21PrecoContratado, Integer> {

    // A captura de um ticket (no máximo uma)
    Optional<UC21PrecoContratado> findByTicketTicketId(Integer ticketId);
}
