package br.com.smartpark.estacionamento.usecases.caderno03.uc07.controller;

import br.com.smartpark.estacionamento.dto.response.veiculo.VeiculoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno03.uc07.service.UC07Service;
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
@RequestMapping("/usecases/uc07")
@RequiredArgsConstructor
public class UC07Controller {

    private final UC07Service uc07Service;

    @GetMapping("/veiculos/por-modelo")
    public Page<VeiculoResponseDto> consultar(@RequestParam String trecho,
                                              @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc07Service.consultar(trecho, pageable);
    }
}