package br.com.smartpark.estacionamento.exception;

import br.com.smartpark.estacionamento.enums.TipoVeiculo;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<StandardError> naoEncontrado(
            RecursoNaoEncontradoException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND,
                "Não encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(PlacaJaCadastradaException.class)
    public ResponseEntity<StandardError> placaDuplicada(
            PlacaJaCadastradaException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT,
                "Placa já cadastrada", ex.getMessage(), request);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<StandardError> regraNegocio(
            RegraNegocioException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY,
                "Regra de negócio", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> validacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        ValidationError err = new ValidationError(
                HttpStatus.BAD_REQUEST.value(), "Erro de validação",
                "Um ou mais campos estão inválidos.",
                request.getRequestURI());

        for (FieldError e : ex.getBindingResult().getFieldErrors()) {
            err.addError(e.getField(), e.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardError> jsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        String mensagem = "Verifique a sintaxe e os dados do JSON enviado.";
        Throwable causa = ex;

        while (causa != null) {
            if (causa instanceof InvalidFormatException erro
                    && erro.getTargetType() == TipoVeiculo.class) {
                mensagem = "Tipo de veículo inválido. "
                        + "Valores permitidos: CARRO, MOTO, CAMINHAO e ONIBUS.";
                break;
            }
            causa = causa.getCause();
        }

        return resposta(HttpStatus.BAD_REQUEST, "Erro de leitura JSON", mensagem, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<StandardError> parametroInvalido(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O parâmetro '" + ex.getName() + "' recebeu um valor inválido: " + ex.getValue(),
                request);
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<StandardError> valorNaoPermitido(
            ParametroInvalidoException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido", ex.getMessage(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<StandardError> parametroAusente(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro obrigatório",
                "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", request);
    }

    private ResponseEntity<StandardError> resposta(
            HttpStatus status, String error,
            String message, HttpServletRequest request) {
        StandardError err = new StandardError(LocalDateTime.now(),
                status.value(), error, message,
                request.getRequestURI());
        return ResponseEntity.status(status).body(err);
    }
}
