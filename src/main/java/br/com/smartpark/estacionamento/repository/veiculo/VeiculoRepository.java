package br.com.smartpark.estacionamento.repository.veiculo;

import br.com.smartpark.estacionamento.enums.TipoVeiculo;
import br.com.smartpark.estacionamento.model.Veiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Passa de parâmetro a Model e o tipo de dado do veiculoId (o tipo de dado da chave primária)
@Repository // Spring olhe esta interface de modo especial, ela não é puramente Java
public interface VeiculoRepository extends JpaRepository<Veiculo, Integer> {

    // Pergunta se já existe essa placa no banco (veículo já está cadastrado?)
    boolean existsByPlaca(String placa);

    // Busca pela placa, usa o optional para não dar nullpointer caso seja nula a placa
    Optional<Veiculo> findByPlaca(String placa);

    // UC01: busca um veículo ativo pela placa
    Optional<Veiculo> findByPlacaAndAtivoTrue(String placa);

    Optional<Veiculo> findByVeiculoIdAndAtivoTrue(Integer veiculoId);

    List<Veiculo> findByTipoVeiculoAndAtivoTrueOrderByModeloAsc(TipoVeiculo tipoVeiculo);

    List<Veiculo> findByModeloContainingIgnoreCase(String trecho);

    @Query("""
            SELECT v.tipoVeiculo AS tipo, COUNT(v) AS total
              FROM Veiculo v
             WHERE v.ativo = true
             GROUP BY v.tipoVeiculo
            """)
    List<TotalPorTipo> totalPorTipo();

    @Query(value = """
            SELECT TOP 5 * FROM Veiculo
             WHERE ativo = true
             ORDER BY dataCadastro DESC
            """, nativeQuery = true)
    List<Veiculo> ultimosCadastrados();

    Page<Veiculo> findByAtivoTrue(Pageable pageable);

    // UC07: veículos ativos cujo modelo contém o trecho (sem diferenciar maiúsculas)
    Page<Veiculo> findByAtivoTrueAndModeloContainingIgnoreCase(String trecho, Pageable pageable);


}
