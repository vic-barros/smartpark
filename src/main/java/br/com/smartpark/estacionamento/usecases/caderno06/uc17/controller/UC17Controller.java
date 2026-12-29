package br.com.smartpark.estacionamento.usecases.caderno06.uc17.controller;

import br.com.smartpark.estacionamento.usecases.caderno06.uc17.dto.UC17SimulacaoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno06.uc17.service.UC17Service;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/usecases/uc17")
@RequiredArgsConstructor
public class UC17Controller {

    private final UC17Service uc17Service;

    @GetMapping("/tickets/{id}/simulacao")
    public UC17SimulacaoResponseDto simular(
            @PathVariable Integer id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime saida) {
        return uc17Service.simular(id, saida);
    }
}
