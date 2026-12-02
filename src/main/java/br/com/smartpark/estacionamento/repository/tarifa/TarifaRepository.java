package br.com.smartpark.estacionamento.repository.tarifa;

import br.com.smartpark.estacionamento.model.Tarifa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Integer> {

    // Listar tarifas ativas
    List<Tarifa> findByAtivoTrue();

    // Busca a tarifa ativa cadastrada mais recentemente
    Optional<Tarifa> findFirstByAtivoTrueOrderByDataCadastroDesc();

    // UC03: tarifas ativas com valor da primeira hora dentro de uma faixa
    Page<Tarifa> findByAtivoTrueAndValorPrimeiraHoraBetween(BigDecimal minimo, BigDecimal maximo, Pageable pageable);

    // UC08: tarifas ativas com tolerância dentro de uma faixa (limites inclusivos)
    Page<Tarifa> findByAtivoTrueAndToleranciaMinutosBetween(Short minutosMin, Short minutosMax, Pageable pageable);
}
