package br.com.smartpark.estacionamento.repository.pagamento;

import br.com.smartpark.estacionamento.model.Pagamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {

    // Esse "ticket"já foi pago?
    boolean existsByTicketTicketId(Integer ticketId);

    // Qual foi o pagamento desse "ticket"?
    Optional<Pagamento> findByTicketTicketId(Integer ticketId);

    // UC05: pagamento ativo de um ticket
    Optional<Pagamento> findByTicketTicketIdAndAtivoTrue(Integer ticketId);

    // UC11: pagamentos ativos com horário de pagamento em [inicio, fim)
    Page<Pagamento> findByAtivoTrueAndDataHoraPagamentoGreaterThanEqualAndDataHoraPagamentoLessThan(
            LocalDateTime inicio, LocalDateTime fim, Pageable pageable);


}
