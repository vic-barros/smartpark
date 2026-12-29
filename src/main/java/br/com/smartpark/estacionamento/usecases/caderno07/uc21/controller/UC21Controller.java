package br.com.smartpark.estacionamento.usecases.caderno07.uc21.controller;

import br.com.smartpark.estacionamento.dto.request.ticket.TicketRequestDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.dto.UC21PrecoContratadoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.service.UC21Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/usecases/uc21")
@RequiredArgsConstructor
public class UC21Controller {

    private final UC21Service uc21Service;

    // Usa o TicketRequestDto básico, sem alterá-lo
    @PostMapping("/tickets")
    public ResponseEntity<TicketResponseDto> cadastrar(@RequestBody @Valid TicketRequestDto req) {
        TicketResponseDto criado = uc21Service.cadastrar(req);
        return ResponseEntity
                .created(URI.create("/usecases/uc21/tickets/" + criado.ticketId() + "/preco-contratado"))
                .body(criado);
    }

    @GetMapping("/tickets/{id}/preco-contratado")
    public UC21PrecoContratadoResponseDto consultar(@PathVariable Integer id) {
        return uc21Service.consultar(id);
    }
}
