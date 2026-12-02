package br.com.smartpark.estacionamento.usecases.caderno02.uc04.controller;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno02.uc04.service.UC04Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/usecases/uc04")
@RequiredArgsConstructor
public class UC04Controller {

    private final UC04Service uc04Service;

    @GetMapping("/tickets/por-token/{token}")
    public TicketResponseDto consultar(@PathVariable UUID token) {
        return uc04Service.consultar(token);
    }
}