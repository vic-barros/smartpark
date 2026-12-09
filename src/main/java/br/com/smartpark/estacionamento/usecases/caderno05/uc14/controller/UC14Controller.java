package br.com.smartpark.estacionamento.usecases.caderno05.uc14.controller;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.dto.UC14TicketUpdateRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc14.service.UC14Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/usecases/uc14")
@RequiredArgsConstructor
public class UC14Controller {

    private final UC14Service uc14Service;

    @PostMapping("/tickets")
    public ResponseEntity<TicketResponseDto> cadastrar(@RequestBody @Valid UC14TicketRequestDto req) {
        TicketResponseDto criado = uc14Service.cadastrar(req);
        return ResponseEntity
                .created(URI.create("/usecases/uc14/tickets/" + criado.ticketId()))
                .body(criado);
    }

    @PutMapping("/tickets/{id}")
    public TicketResponseDto atualizar(@PathVariable Integer id,
                                       @RequestBody @Valid UC14TicketUpdateRequestDto req) {
        return uc14Service.atualizar(id, req);
    }
}