package br.com.smartpark.estacionamento.usecases.caderno04.uc12.controller;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12PagamentoRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12PagamentoUpdateRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12SaidaRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.dto.UC12TicketRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc12.service.UC12Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/usecases/uc12")
@RequiredArgsConstructor
public class UC12Controller {

    private final UC12Service uc12Service;

    @PostMapping("/tickets")
    public ResponseEntity<TicketResponseDto> cadastrarTicket(@RequestBody @Valid UC12TicketRequestDto req) {
        TicketResponseDto criado = uc12Service.cadastrarTicket(req);
        return ResponseEntity
                .created(URI.create("/usecases/uc12/tickets/" + criado.ticketId()))
                .body(criado);
    }

    @PutMapping("/tickets/{id}")
    public TicketResponseDto atualizarTicket(@PathVariable Integer id,
                                             @RequestBody UC12SaidaRequestDto req) {
        return uc12Service.atualizarSaida(id, req);
    }

    @PostMapping("/pagamentos")
    public ResponseEntity<PagamentoResponseDto> cadastrarPagamento(@RequestBody @Valid UC12PagamentoRequestDto req) {
        PagamentoResponseDto criado = uc12Service.cadastrarPagamento(req);
        return ResponseEntity
                .created(URI.create("/usecases/uc12/pagamentos/" + criado.pagamentoId()))
                .body(criado);
    }

    @PutMapping("/pagamentos/{id}")
    public PagamentoResponseDto atualizarPagamento(@PathVariable Integer id,
                                                   @RequestBody @Valid UC12PagamentoUpdateRequestDto req) {
        return uc12Service.atualizarPagamento(id, req);
    }
}