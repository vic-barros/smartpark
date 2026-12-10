package br.com.smartpark.estacionamento.usecases.caderno05.uc15.controller;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc15.dto.UC15VagaRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc15.service.UC15Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc15")
@RequiredArgsConstructor
public class UC15Controller {

    private final UC15Service uc15Service;

    @PatchMapping("/tickets/{id}/vaga")
    public TicketResponseDto alterarVaga(@PathVariable Integer id,
                                         @RequestBody UC15VagaRequestDto req) {
        return uc15Service.alterarVaga(id, req);
    }
}