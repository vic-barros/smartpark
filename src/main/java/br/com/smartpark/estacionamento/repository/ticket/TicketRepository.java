package br.com.smartpark.estacionamento.repository.ticket;

import br.com.smartpark.estacionamento.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    // Busca se o veículo possui outro "ticket" em aberto
    boolean existsByVeiculoVeiculoIdAndDataHoraSaidaIsNull(Integer veiculoId);

    // Pergunta se a vaga está ocupada
    boolean existsByVagaVagaIdAndDataHoraSaidaIsNull(Integer vagaId);

    // O ticket já foi pago? Consulta de leitura que olha a tabela Pagamento.
    // Escolha: o PagamentoService já depende do TicketService, então o TicketService
    // não pode chamar o PagamentoService (dependência circular, o Spring não sobe).
    // Também evita criar um caso de uso só para liberar a saída: solução menos complexa.
    @Query("""
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Pagamento p
            WHERE p.ticket.ticketId = :ticketId
            """)
    boolean estaPago(@Param("ticketId") Integer ticketId);

    // Encontra o ticket a partir do código dentro do qrcode
    Optional<Ticket> findByQrCodeToken(UUID codigoQrCode);

    // UC04: busca um ticket ativo pelo token completo do QR Code
    Optional<Ticket> findByQrCodeTokenAndAtivoTrue(UUID qrCodeToken);

    // UC05: busca um ticket ativo pelo id
    Optional<Ticket> findByTicketIdAndAtivoTrue(Integer ticketId);

    // UC09: existe ticket ativo, sem saída, nesta vaga?
    boolean existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNull(Integer vagaId);

    // UC10: tickets ativos com entrada em [inicio, fim)
    Page<Ticket> findByAtivoTrueAndDataHoraEntradaGreaterThanEqualAndDataHoraEntradaLessThan(
            LocalDateTime inicio, LocalDateTime fim, Pageable pageable);

    // UC14: o veículo tem outro ticket aberto (ativo e sem saída)?
    boolean existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNull(Integer veiculoId);

    // UC14: idem, ignorando o próprio ticket (atualização)
    boolean existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(Integer veiculoId, Integer ticketId);

    // UC14: a vaga tem outro ticket aberto, ignorando o próprio ticket?
    boolean existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(Integer vagaId, Integer ticketId);

    // Consulta os tickets em aberto
    List<Ticket> findByDataHoraSaidaIsNullOrderByDataHoraEntradaAsc();

    // UC20: quantos tickets abertos (ativos e sem saída) usam esta tarifa
    long countByTarifaTarifaIdAndAtivoTrueAndDataHoraSaidaIsNull(Integer tarifaId);
}
