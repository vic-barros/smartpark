package br.com.smartpark.estacionamento.usecases.caderno07.uc19.controller;

import br.com.smartpark.estacionamento.usecases.caderno07.uc19.dto.UC19DisponibilidadeResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno07.uc19.service.UC19Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc19")
@RequiredArgsConstructor
public class UC19Controller {

    private final UC19Service uc19Service;

    @GetMapping("/tipos-vaga/{id}/disponibilidade")
    public UC19DisponibilidadeResponseDto consultar(@PathVariable Integer id) {
        return uc19Service.consultar(id);
    }
}
