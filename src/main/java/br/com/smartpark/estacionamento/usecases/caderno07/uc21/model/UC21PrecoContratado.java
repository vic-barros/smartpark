package br.com.smartpark.estacionamento.usecases.caderno07.uc21.model;

import br.com.smartpark.estacionamento.model.Ticket;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Tabela complementar do UC21: cópia dos parâmetros de cobrança no momento da entrada.
// Fica fora do Ticket para não alterar o TicketModel nem os DTOs básicos.
// RN1: sem setters e sem endpoint de edição; os valores só são definidos em capturar().
@Entity
@Table(name = "UC21PrecoContratado")
@Getter
@NoArgsConstructor
public class UC21PrecoContratado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "precoContratadoID")
    private Integer precoContratadoId;

    // Um ticket tem no máximo uma captura (ticketID único)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticketID", nullable = false, unique = true, updatable = false,
            foreignKey = @ForeignKey(value = ConstraintMode.CONSTRAINT,
                    name = "fk_uc21precocontratado_ticket"))
    private Ticket ticket;

    @Column(name = "valorPrimeiraHoraAplicado", nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal valorPrimeiraHoraAplicado;

    @Column(name = "valorHoraAdicionalAplicado", nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal valorHoraAdicionalAplicado;

    @Column(name = "toleranciaMinutosAplicada", nullable = false, updatable = false)
    private Short toleranciaMinutosAplicada;

    @Column(name = "dataCadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    // Monta a cópia a partir da tarifa que está ligada ao ticket
    public static UC21PrecoContratado capturar(Ticket ticket) {
        UC21PrecoContratado preco = new UC21PrecoContratado();
        preco.ticket = ticket;
        preco.valorPrimeiraHoraAplicado = ticket.getTarifa().getValorPrimeiraHora();
        preco.valorHoraAdicionalAplicado = ticket.getTarifa().getValorHoraAdicional();
        preco.toleranciaMinutosAplicada = ticket.getTarifa().getToleranciaMinutos();
        return preco;
    }

    @PrePersist // Roda antes do INSERT
    private void aoCadastrar() {
        dataCadastro = LocalDateTime.now();
    }
}
