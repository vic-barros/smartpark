package br.com.smartpark.estacionamento.usecases.caderno07.uc20.service;

import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.service.tarifa.TarifaService;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UC20Service {

    private final TarifaService tarifaService;
    private final TicketService ticketService;

    @Transactional
    public void inativar(Integer tarifaId) {
        // Passo 1: tarifa ativa
        Tarifa tarifa = tarifaService.buscarAtiva(tarifaId);

        // Passo 2: tickets ativos sem saída que usam a tarifa.
        // RN1: ticket encerrado ou inativo não bloqueia.
        long abertos = ticketService.contarAbertosPorTarifa(tarifaId);
        if (abertos > 0)
            throw new RegraNegocioException("A tarifa " + tarifa.getDescricao() + " não pode ser inativada: está em uso por "
                    + abertos + " ticket(s) aberto(s). Registre a saída desses tickets antes.");

        // Passo 3: exclusão lógica pelo método do CRUD básico, que só marca a tarifa como inativa.
        // RN2 e RN3: nada é apagado, o preço não muda e os tickets continuam apontando para ela.
        tarifaService.inativar(tarifaId);
    }
}
