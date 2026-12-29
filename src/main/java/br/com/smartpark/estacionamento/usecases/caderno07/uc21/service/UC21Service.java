package br.com.smartpark.estacionamento.usecases.caderno07.uc21.service;

import br.com.smartpark.estacionamento.dto.request.ticket.TicketRequestDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.dto.UC21PrecoContratadoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC21Service {

    private final TicketService ticketService;
    private final UC21PrecoContratadoService precoContratadoService;

    // Cadastro e cópia na MESMA transação: ou os dois são gravados, ou nenhum (RN2)
    @Transactional
    public TicketResponseDto cadastrar(TicketRequestDto req) {
        // Passo 1: entrada pelo CRUD básico, que já valida veículo, vaga, ocupação e tarifa vigente
        TicketResponseDto criado = ticketService.registrarEntrada(req);

        // A entidade recém-salva já está nesta transação: a busca não vai ao banco de novo
        Ticket ticket = ticketService.buscarAtivoPorId(criado.ticketId());

        // Passo 2: copia os parâmetros da tarifa ligada ao ticket. Os três valores vêm da
        // mesma linha lida pelo cadastro, então formam um conjunto coerente (CA3).
        precoContratadoService.capturar(ticket);
        return criado;
    }

    // Passo 3: consulta do preço capturado
    @Transactional(readOnly = true)
    public UC21PrecoContratadoResponseDto consultar(Integer ticketId) {
        // RN3: ticket inexistente ou inativo é 404; sem captura também
        ticketService.buscarAtivoPorId(ticketId);
        return UC21PrecoContratadoResponseDto.de(ticketId, precoContratadoService.buscarPorTicket(ticketId));
    }
}
