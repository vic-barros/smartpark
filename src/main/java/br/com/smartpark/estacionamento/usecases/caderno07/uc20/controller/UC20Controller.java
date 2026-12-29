package br.com.smartpark.estacionamento.usecases.caderno07.uc20.controller;

import br.com.smartpark.estacionamento.usecases.caderno07.uc20.service.UC20Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usecases/uc20")
@RequiredArgsConstructor
public class UC20Controller {

    private final UC20Service uc20Service;

    // O DELETE básico (/tarifas/{id}) continua igual - esta rota acrescenta a proteção
    @DeleteMapping("/tarifas/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Integer id) {
        uc20Service.inativar(id);
        return ResponseEntity.noContent().build();
    }
}
