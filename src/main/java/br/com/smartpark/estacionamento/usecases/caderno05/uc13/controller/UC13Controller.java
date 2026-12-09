package br.com.smartpark.estacionamento.usecases.caderno05.uc13.controller;

import br.com.smartpark.estacionamento.usecases.caderno05.uc13.dto.UC13TotalPorTipoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno05.uc13.service.UC13Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usecases/uc13")
@RequiredArgsConstructor
public class UC13Controller {

    private final UC13Service uc13Service;

    @GetMapping("/veiculos/totais-por-tipo")
    public List<UC13TotalPorTipoResponseDto> contar() {
        return uc13Service.contar();
    }
}