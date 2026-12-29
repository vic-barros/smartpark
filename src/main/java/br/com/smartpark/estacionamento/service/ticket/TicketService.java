package br.com.smartpark.estacionamento.service.ticket;

import br.com.smartpark.estacionamento.dto.request.ticket.TicketRequestDto;
import br.com.smartpark.estacionamento.dto.response.ticket.TicketResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Tarifa;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.model.Vaga;
import br.com.smartpark.estacionamento.model.Veiculo;
import br.com.smartpark.estacionamento.repository.ticket.TicketRepository;
import br.com.smartpark.estacionamento.service.tarifa.TarifaService;
import br.com.smartpark.estacionamento.service.vaga.VagaService;
import br.com.smartpark.estacionamento.service.veiculo.VeiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final VeiculoService veiculoService;
    private final VagaService vagaService;
    private final TarifaService tarifaService;
    private final CalculadoraTarifa calculadoraTarifa;

    // Sem PagamentoRepository e sem PagamentoService: o PagamentoService já depende
    // deste service, então chamá-lo daqui geraria dependência circular. Para saber se
    // o ticket foi pago, usamos ticketRepository.estaPago (ver TicketRepository).

    @Transactional
    public TicketResponseDto registrarEntrada(TicketRequestDto req) {
        Veiculo veiculo = veiculoService.buscarAtivoPorPlaca(req.placa());

        validarVeiculoSemTicketAberto(veiculo);

        Vaga vaga = vagaService.buscarAtiva(req.vagaId());
        validarVagaDisponivel(vaga);

        Tarifa tarifa = tarifaService.buscarVigenteEntidade();

        Ticket salvo = ticketRepository.save(req.paraModel(veiculo, vaga, tarifa));
        return TicketResponseDto.de(salvo);
    }

    // Cadastro com horários informados (usado pelo UC12). Recebe veículo e vaga já carregados.
    // Ticket ainda aberto (sem saída) segue as mesmas regras da entrada.
    @Transactional
    public Ticket cadastrarComHorarios(Veiculo veiculo, Vaga vaga, LocalDateTime entrada, LocalDateTime saida) {
        if (saida == null) {
            validarVeiculoSemTicketAberto(veiculo);
            validarVagaDisponivel(vaga);
        }

        Ticket ticket = new Ticket();
        ticket.setVeiculo(veiculo);
        ticket.setVaga(vaga);
        ticket.setTarifa(tarifaService.buscarVigenteEntidade());
        ticket.setDataHoraEntrada(entrada);
        ticket.setDataHoraSaida(saida);
        return ticketRepository.save(ticket);
    }

    // Altera a saída de um ticket (usado pelo UC12 e pelo UC18). null reabre o ticket.
    // As validações de horário ficam com o caso de uso, que conhece ticket e pagamento.
    @Transactional
    public void alterarSaida(Ticket ticket, LocalDateTime novaSaida) {
        ticket.setDataHoraSaida(novaSaida);
    }

    // Cadastro de permanência (usado pelo UC14). Recebe veículo, vaga (opcional) e tarifa já carregados.
    // Ticket que ficará aberto: vaga livre e desbloqueada, e veículo sem outra permanência aberta.
    @Transactional
    public Ticket cadastrarPermanencia(Veiculo veiculo, Vaga vaga, Tarifa tarifa,
                                       LocalDateTime entrada, LocalDateTime saida) {
        boolean ficaraAberto = saida == null;

        if (ficaraAberto && vaga != null) {
            if (vaga.getBloqueada())
                throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada.");
            if (ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNull(vaga.getVagaId()))
                throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada.");
        }

        // RN1: um veículo só pode ter uma permanência aberta
        if (ficaraAberto && ticketRepository.existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNull(veiculo.getVeiculoId()))
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " já possui um ticket aberto.");

        Ticket ticket = new Ticket();
        ticket.setVeiculo(veiculo);
        ticket.setVaga(vaga);
        ticket.setTarifa(tarifa);
        ticket.setDataHoraEntrada(entrada);
        ticket.setDataHoraSaida(saida);
        return ticketRepository.save(ticket);
    }

    // Troca o veículo e/ou encerra ou reabre o ticket (usado pelo UC14).
    // Se ficar aberto: o veículo não pode ter outro ticket aberto e a vaga não pode estar com outro.
    @Transactional
    public void alterarPermanencia(Ticket ticket, Veiculo novoVeiculo, LocalDateTime novaSaida) {
        if (novaSaida == null) {
            // RN2: procura outro ticket aberto do veículo, excluindo o próprio
            if (ticketRepository.existsByVeiculoVeiculoIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(
                    novoVeiculo.getVeiculoId(), ticket.getTicketId()))
                throw new RegraNegocioException("O veículo " + novoVeiculo.getPlaca() + " já possui um ticket aberto.");

            // Reabrir um ticket com vaga: a vaga não pode estar com outro ticket aberto
            if (ticket.getVaga() != null
                    && ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(
                    ticket.getVaga().getVagaId(), ticket.getTicketId()))
                throw new RegraNegocioException("A vaga " + ticket.getVaga().getCodigo() + " está ocupada por outro ticket.");
        }

        // Altera somente depois das validações (nada muda se alguma falhar)
        ticket.setVeiculo(novoVeiculo);
        ticket.setDataHoraSaida(novaSaida);
    }

    // Atribui ou retira a vaga de um ticket aberto (usado pelo UC15). vagaId nulo retira a vaga.
    @Transactional
    public void alterarVaga(Ticket ticket, Integer vagaId) {
        if (ticket.getDataHoraSaida() != null)
            throw new RegraNegocioException("O ticket " + ticket.getTicketId() + " já foi encerrado e não pode ter a vaga alterada.");

        if (vagaId == null) {
            ticket.setVaga(null);
            return;
        }

        // Regras da vaga (ativa, tipo ativo) ficam com o VagaService
        Vaga vaga = vagaService.buscarAtivaComTipoAtivo(vagaId);

        // Mesma vaga: nada a fazer
        if (ticket.getVaga() != null && ticket.getVaga().getVagaId().equals(vaga.getVagaId()))
            return;

        if (vaga.getBloqueada())
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada.");
        if (ticketRepository.existsByVagaVagaIdAndAtivoTrueAndDataHoraSaidaIsNullAndTicketIdNot(
                vaga.getVagaId(), ticket.getTicketId()))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada por outro ticket.");

        ticket.setVaga(vaga);
    }

    @Transactional(readOnly = true)
    public TicketResponseDto buscarPorQrCode(UUID qrCodeToken) {
        return TicketResponseDto.de(buscarPorToken(qrCodeToken));
    }

    // Regra: consultar "tickets" em aberto
    @Transactional(readOnly = true)
    public List<TicketResponseDto> listarAbertos() {
        return ticketRepository.findByDataHoraSaidaIsNullOrderByDataHoraEntradaAsc()
                .stream()
                .map(TicketResponseDto::de)
                .toList();
    }

    // Quanto o cliente deve agora, antes de pagar
    @Transactional(readOnly = true)
    public BigDecimal consultarValor(UUID qrCodeToken) {
        Ticket ticket = buscarPorToken(qrCodeToken);

        if (ticket.getDataHoraSaida() != null)
            throw new RegraNegocioException("Este ticket já foi encerrado");

        return calculadoraTarifa.calcular(ticket, LocalDateTime.now());
    }

    @Transactional
    public TicketResponseDto liberarSaida(UUID qrCodeToken) {
        Ticket ticket = buscarPorToken(qrCodeToken);

        if (ticket.getDataHoraSaida() != null)
            throw new RegraNegocioException("A saída deste ticket já foi registrada");

        // Regra: a saída só pode ser liberada após o pagamento
        if (!ticketRepository.estaPago(ticket.getTicketId()))
            throw new RegraNegocioException("A saída só pode ser liberada após o pagamento");

        ticket.setDataHoraSaida(LocalDateTime.now());   // libera a vaga (dirty checking)
        return TicketResponseDto.de(ticket);
    }

    // Só tickets ativos (exclusão lógica), pelo id (usado pelo UC05). Devolve a ENTIDADE.
    @Transactional(readOnly = true)
    public Ticket buscarAtivoPorId(Integer ticketId) {
        return ticketRepository.findByTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));
    }

    // Só tickets ativos (exclusão lógica), pelo token completo (usado pelo UC04).
    // Ticket encerrado, mas ainda ativo, também é encontrado. Devolve a ENTIDADE.
    @Transactional(readOnly = true)
    public Ticket buscarAtivoPorToken(UUID qrCodeToken) {
        return ticketRepository.findByQrCodeTokenAndAtivoTrue(qrCodeToken)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket não encontrado para o QR Code informado"));
    }

    // Público: outros services/casos de uso pedem o ticket por aqui (devolve a ENTIDADE).
    // Quem recebe só lê ou associa; para alterar, use os métodos deste service.
    @Transactional(readOnly = true)
    public Ticket buscarPorToken(UUID qrCodeToken) {
        return ticketRepository.findByQrCodeToken(qrCodeToken)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ticket não encontrado para o QR Code informado"));
    }

    // Tickets ativos com entrada em: início inclusivo, fim exclusivo (usado pelo UC10)
    @Transactional(readOnly = true)
    public Page<Ticket> listarAtivosPorPeriodoEntrada(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        return ticketRepository
                .findByAtivoTrueAndDataHoraEntradaGreaterThanEqualAndDataHoraEntradaLessThan(inicio, fim, pageable);
    }

    // Regra: um veículo não pode ter dois tickets abertos
    private void validarVeiculoSemTicketAberto(Veiculo veiculo) {
        if (ticketRepository.existsByVeiculoVeiculoIdAndDataHoraSaidaIsNull(veiculo.getVeiculoId()))
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " já possui um ticket aberto");
    }

    // Regra: vaga bloqueada ou ocupada não pode ser utilizada
    private void validarVagaDisponivel(Vaga vaga) {
        if (vaga.getBloqueada())
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está bloqueada");
        if (ticketRepository.existsByVagaVagaIdAndDataHoraSaidaIsNull(vaga.getVagaId()))
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está ocupada");
    }

    // Quantidade de tickets abertos (ativos e sem saída) que usam a tarifa (usado pelo UC20)
    @Transactional(readOnly = true)
    public long contarAbertosPorTarifa(Integer tarifaId) {
        return ticketRepository.countByTarifaTarifaIdAndAtivoTrueAndDataHoraSaidaIsNull(tarifaId);
    }
}
