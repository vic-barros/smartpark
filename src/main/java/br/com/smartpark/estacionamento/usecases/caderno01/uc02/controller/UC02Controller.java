package br.com.smartpark.estacionamento.usecases.caderno01.uc02.controller;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno01.uc02.service.UC02Service;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc02")
@RequiredArgsConstructor
public class UC02Controller {

    private final UC02Service uc02Service;

    @GetMapping("/vagas/por-tipo/{tipoVagaId}")
    public Page<VagaResponseDto> consultar(@PathVariable Integer tipoVagaId,
                                           @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc02Service.consultar(tipoVagaId, pageable);
    }
}