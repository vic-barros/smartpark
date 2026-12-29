package br.com.smartpark.estacionamento.usecases.caderno07.uc21.service;

import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.model.UC21PrecoContratado;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.repository.UC21PrecoContratadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// Service dono do UC21PrecoContratadoRepository: ninguém mais injeta esse repository
@Service
@RequiredArgsConstructor
public class UC21PrecoContratadoService {

    private final UC21PrecoContratadoRepository precoContratadoRepository;

    // Copia os três parâmetros da tarifa do ticket. Entra na transação de quem chamou:
    // se esta gravação falhar, o cadastro do ticket também é desfeito (RN2).
    @Transactional
    public UC21PrecoContratado capturar(Ticket ticket) {
        return precoContratadoRepository.save(UC21PrecoContratado.capturar(ticket));
    }

    // A captura do ticket, se existir (ticket criado pelo CRUD básico não tem)
    @Transactional(readOnly = true)
    public Optional<UC21PrecoContratado> encontrarPorTicket(Integer ticketId) {
        return precoContratadoRepository.findByTicketTicketId(ticketId);
    }

    // Idem, mas sem captura é 404 (RN3)
    @Transactional(readOnly = true)
    public UC21PrecoContratado buscarPorTicket(Integer ticketId) {
        return encontrarPorTicket(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "O ticket " + ticketId + " não tem preço contratado (não foi cadastrado pelo UC21)."));
    }
}
