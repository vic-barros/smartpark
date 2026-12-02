package br.com.smartpark.estacionamento.usecases.caderno01.uc01.controller;

import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno01.uc01.service.UC01Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc01")
@RequiredArgsConstructor
public class UC01Controller {

    private final UC01Service uc01Service;

    @GetMapping("/veiculos/por-placa")
    public VeiculoResponseDto consultar(@RequestParam String placa) {
        return uc01Service.consultar(placa);
    }
}