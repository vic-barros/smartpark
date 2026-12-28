package br.com.smartpark.estacionamento.usecases.caderno06.uc16.controller;

import br.com.smartpark.estacionamento.usecases.caderno06.uc16.dto.UC16ResumoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno06.uc16.service.UC16Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc16")
@RequiredArgsConstructor
public class UC16Controller {

    private final UC16Service uc16Service;

    @GetMapping("/tickets/{id}/resumo")
    public UC16ResumoResponseDto resumir(@PathVariable Integer id) {
        return uc16Service.resumir(id);
    }
}
