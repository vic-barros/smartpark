package br.com.smartpark.estacionamento.usecases.caderno06.uc17.service;

import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.usecases.caderno07.uc21.service.UC21PrecoContratadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

// Cálculo da permanência em SEGUNDOS
// Não usa a CalculadoraTarifa do CRUD básico, que conta em minutos (601 s viraria 10 min e
// sairia grátis) e não pode ser alterada. Não grava nada.
// UC21 (RN3): se o ticket tiver preço contratado, cobra pela cópia; senão, pela tarifa ligada a ele.
@Component
@RequiredArgsConstructor
public class UC17CalculadoraPermanencia {

    private static final long SEGUNDOS_POR_HORA = 3600;

    private final UC21PrecoContratadoService precoContratadoService;

    // Os três parâmetros usados na conta, venham da cópia do UC21 ou da tarifa
    private record Parametros(BigDecimal valorPrimeiraHora, BigDecimal valorHoraAdicional, short toleranciaMinutos) {
    }

    public record Resultado(long duracaoSegundos, long horasAdicionais, BigDecimal valorDevido) {
    }

    public Resultado calcular(Ticket ticket, LocalDateTime saida) {
        long duracao = Duration.between(ticket.getDataHoraEntrada(), saida).getSeconds();

        if (duracao < 0)
            throw new RegraNegocioException("A saída não pode ser anterior à entrada.");

        Parametros tarifa = parametros(ticket);
        long toleranciaSegundos = tarifa.toleranciaMinutos() * 60L;

        if (duracao <= toleranciaSegundos)
            return new Resultado(duracao, 0, BigDecimal.ZERO.setScale(2));

        long excedente = Math.max(0, duracao - SEGUNDOS_POR_HORA);
        long horasAdicionais = (excedente + SEGUNDOS_POR_HORA - 1) / SEGUNDOS_POR_HORA; // arredonda para cima

        BigDecimal valor = tarifa.valorPrimeiraHora()
                .add(tarifa.valorHoraAdicional().multiply(BigDecimal.valueOf(horasAdicionais)))
                .setScale(2, RoundingMode.HALF_UP);
        return new Resultado(duracao, horasAdicionais, valor);
    }

    private Parametros parametros(Ticket ticket) {
        return precoContratadoService.encontrarPorTicket(ticket.getTicketId())
                .map(p -> new Parametros(p.getValorPrimeiraHoraAplicado(),
                        p.getValorHoraAdicionalAplicado(), p.getToleranciaMinutosAplicada()))
                .orElseGet(() -> {
                    Tarifa t = ticket.getTarifa();
                    return new Parametros(t.getValorPrimeiraHora(), t.getValorHoraAdicional(), t.getToleranciaMinutos());
                });
    }
}
