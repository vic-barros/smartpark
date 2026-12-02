package br.com.smartpark.estacionamento.usecases.caderno03.uc08.controller;

import br.com.smartpark.estacionamento.dto.response.tarifa.TarifaResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno03.uc08.service.UC08Service;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc08")
@RequiredArgsConstructor
public class UC08Controller {

    private final UC08Service uc08Service;

    // Integer: valores fracionários ou não numéricos são recusados com 400 antes de chegar ao service
    @GetMapping("/tarifas/por-tolerancia")
    public Page<TarifaResponseDto> consultar(@RequestParam Integer minutosMin,
                                             @RequestParam Integer minutosMax,
                                             @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc08Service.consultar(minutosMin, minutosMax, pageable);
    }
}