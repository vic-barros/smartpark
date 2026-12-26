package br.com.smartpark.estacionamento.service.pagamento;

import br.com.smartpark.estacionamento.dto.request.pagamento.PagamentoRequestDto;
import br.com.smartpark.estacionamento.dto.response.pagamento.PagamentoResponseDto;
import br.com.smartpark.estacionamento.exception.RecursoNaoEncontradoException;
import br.com.smartpark.estacionamento.exception.RegraNegocioException;
import br.com.smartpark.estacionamento.model.Pagamento;
import br.com.smartpark.estacionamento.model.Ticket;
import br.com.smartpark.estacionamento.repository.pagamento.PagamentoRepository;
import br.com.smartpark.estacionamento.service.ticket.CalculadoraTarifa;
import br.com.smartpark.estacionamento.service.ticket.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final TicketService ticketService;
    private final CalculadoraTarifa calculadoraTarifa;

    @Transactional
    public PagamentoResponseDto pagar(PagamentoRequestDto req) {
        Ticket ticket = ticketService.buscarPorToken(req.qrCodeToken());

        // Regra: um ticket pago não pode ser pago novamente
        if (pagamentoRepository.existsByTicketTicketId(ticket.getTicketId()))
            throw new RegraNegocioException("Este ticket já foi pago");

        LocalDateTime agora = LocalDateTime.now();

        Pagamento pagamento = new Pagamento();
        pagamento.setTicket(ticket);
        pagamento.setDataHoraPagamento(agora);
        pagamento.setValor(calculadoraTarifa.calcular(ticket, agora));   // o valor nunca vem do cliente

        return PagamentoResponseDto.de(pagamentoRepository.save(pagamento));
    }

    // Cadastro com horário informado (usado pelo UC12). Recebe o ticket já carregado.
    // O valor é sempre calculado aqui; nunca vem do cliente.
    @Transactional
    public Pagamento cadastrarComHorario(Ticket ticket, LocalDateTime dataHoraPagamento) {
        if (pagamentoRepository.existsByTicketTicketId(ticket.getTicketId()))
            throw new RegraNegocioException("O ticket " + ticket.getTicketId() + " já possui pagamento");

        Pagamento pagamento = new Pagamento();
        pagamento.setTicket(ticket);
        pagamento.setDataHoraPagamento(dataHoraPagamento);
        pagamento.setValor(calculadoraTarifa.calcular(ticket, dataHoraPagamento));
        return pagamentoRepository.save(pagamento);
    }

    // Pagamento ativo pelo próprio id (usado pelo UC12). Devolve a ENTIDADE.
    @Transactional(readOnly = true)
    public Pagamento buscarAtivoPorId(Integer pagamentoId) {
        return pagamentoRepository.findById(pagamentoId)
                .filter(Pagamento::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento " + pagamentoId + " não encontrado ou inativo."));
    }

    // Pagamento ativo de um ticket, se existir (usado pelo UC12): Optional, pois não ter é válido
    @Transactional(readOnly = true)
    public Optional<Pagamento> encontrarAtivoPorTicket(Integer ticketId) {
        return pagamentoRepository.findByTicketTicketIdAndAtivoTrue(ticketId);
    }

    // Pagamento ativo de um ticket, pelo id do ticket (usado pelo UC05).
    // Pagamento inativo não aparece; pagamento ativo de R$ 0,00 conta como existente.
    @Transactional(readOnly = true)
    public Pagamento buscarAtivoPorTicket(Integer ticketId) {
        return pagamentoRepository.findByTicketTicketIdAndAtivoTrue(ticketId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento não encontrado para o ticket " + ticketId + "."));
    }

    // Comprovante: o pagamento de um ticket, a partir do QR Code
    @Transactional(readOnly = true)
    public PagamentoResponseDto buscarPorQrCode(UUID qrCodeToken) {
        Ticket ticket = ticketService.buscarPorToken(qrCodeToken);

        Pagamento pagamento = pagamentoRepository.findByTicketTicketId(ticket.getTicketId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum pagamento registrado para este ticket"));

        return PagamentoResponseDto.de(pagamento);
    }

    // Pagamentos ativos feitos: início inclusivo, fim exclusivo (usado pelo UC11)
    @Transactional(readOnly = true)
    public Page<Pagamento> listarAtivosPorPeriodo(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        return pagamentoRepository
                .findByAtivoTrueAndDataHoraPagamentoGreaterThanEqualAndDataHoraPagamentoLessThan(inicio, fim, pageable);
    }
}
