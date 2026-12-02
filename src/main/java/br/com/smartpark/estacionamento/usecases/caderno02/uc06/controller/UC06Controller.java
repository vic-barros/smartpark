package br.com.smartpark.estacionamento.usecases.caderno02.uc06.controller;

import br.com.smartpark.estacionamento.dto.response.tipovaga.TipoVagaResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno02.uc06.service.UC06Service;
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
@RequestMapping("/usecases/uc06")
@RequiredArgsConstructor
public class UC06Controller {

    private final UC06Service uc06Service;

    // "exige" chega como texto para que o service aceite somente true ou false
    @GetMapping("/tipos-vaga/por-credencial")
    public Page<TipoVagaResponseDto> consultar(@RequestParam String exige,
                                               @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return uc06Service.consultar(exige, pageable);
    }
}