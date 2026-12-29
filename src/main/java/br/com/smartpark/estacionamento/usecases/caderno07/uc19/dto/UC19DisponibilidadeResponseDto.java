package br.com.smartpark.estacionamento.usecases.caderno07.uc19.dto;

import br.com.smartpark.estacionamento.repository.vaga.DisponibilidadeVagas;

// RN2: total = bloqueadas + ocupadas + livres
public record UC19DisponibilidadeResponseDto(
        Integer tipoVagaId,
        long total,
        long bloqueadas,
        long ocupadas,
        long livres
) {
    public static UC19DisponibilidadeResponseDto de(Integer tipoVagaId, DisponibilidadeVagas d) {
        long livres = d.getTotal() - d.getBloqueadas() - d.getOcupadas();
        return new UC19DisponibilidadeResponseDto(tipoVagaId, d.getTotal(), d.getBloqueadas(), d.getOcupadas(), livres);
    }
}
