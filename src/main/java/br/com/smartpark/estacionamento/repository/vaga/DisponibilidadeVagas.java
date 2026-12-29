package br.com.smartpark.estacionamento.repository.vaga;

// Projeção com a contagem das vagas ativas de um tipo (usada pelo UC19).
// Cada vaga entra em uma só categoria: bloqueada; senão ocupada; senão livre.
public interface DisponibilidadeVagas {
    Long getTotal();

    Long getBloqueadas();

    Long getOcupadas();
}
