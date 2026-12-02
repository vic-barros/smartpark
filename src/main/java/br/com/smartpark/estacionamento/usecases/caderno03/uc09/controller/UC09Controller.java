package br.com.smartpark.estacionamento.usecases.caderno03.uc09.controller;

import br.com.smartpark.estacionamento.dto.response.vaga.VagaResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno03.uc09.dto.UC09BloqueioRequestDto;
import br.com.smartpark.estacionamento.usecases.caderno03.uc09.service.UC09Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc09")
@RequiredArgsConstructor
public class UC09Controller {

    private final UC09Service uc09Service;

    @PatchMapping("/vagas/{id}/bloqueio")
    public VagaResponseDto alterarBloqueio(@PathVariable Integer id,
                                           @RequestBody @Valid UC09BloqueioRequestDto req) {
        return uc09Service.alterarBloqueio(id, req);
    }
}