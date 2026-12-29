package br.com.smartpark.estacionamento.usecases.caderno06.uc18.controller;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno06.uc18.dto.UC18SaidaRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno06.uc18.service.UC18Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc18")
@RequiredArgsConstructor
public class UC18Controller {

    private final UC18Service uc18Service;

    @PostMapping("/tickets/{id}/saida")
    public TicketResponseDto autorizarSaida(@PathVariable Integer id,
                                            @RequestBody @Valid UC18SaidaRequestDto req) {
        return uc18Service.autorizarSaida(id, req);
    }
}
