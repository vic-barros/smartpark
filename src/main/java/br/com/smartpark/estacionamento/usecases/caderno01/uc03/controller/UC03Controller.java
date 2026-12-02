package br.com.smartpark.estacionamento.usecases.caderno01.uc03.controller;

import br.com.smartpark.estacionamento.dto.response.tarifa.TarifaResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno01.uc03.service.UC03Service;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/usecases/uc03")
@RequiredArgsConstructor
public class UC03Controller {

    private final UC03Service uc03Service;

    @GetMapping("/tarifas/por-faixa")
    public Page<TarifaResponseDto> consultar(@RequestParam BigDecimal minimo,
                                             @RequestParam BigDecimal maximo,
                                             @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc03Service.consultar(minimo, maximo, pageable);
    }
}