package br.com.smartpark.estacionamento.usecases.caderno02.uc05.controller;

import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.usecases.caderno02.uc05.service.UC05Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc05")
@RequiredArgsConstructor
public class UC05Controller {

    private final UC05Service uc05Service;

    @GetMapping("/pagamentos/por-ticket/{ticketId}")
    public PagamentoResponseDto consultar(@PathVariable Integer ticketId) {
        return uc05Service.consultar(ticketId);
    }
}