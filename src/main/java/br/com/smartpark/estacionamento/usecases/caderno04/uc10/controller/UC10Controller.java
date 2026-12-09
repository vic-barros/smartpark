package br.com.smartpark.estacionamento.usecases.caderno04.uc10.controller;

import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno04.uc10.service.UC10Service;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/usecases/uc10")
@RequiredArgsConstructor
public class UC10Controller {

    private final UC10Service uc10Service;

    @GetMapping("/tickets/por-entrada")
    public Page<TicketResponseDto> consultar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc10Service.consultar(inicio, fim, pageable);
    }
}