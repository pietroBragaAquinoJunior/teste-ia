package com.pietro.biblioteca.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler(AcessoNegadoException.class)
    ProblemDetail acessoNegado(AcessoNegadoException ex) {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado", ex.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    ProblemDetail conflito(ConflitoException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito", ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    ProblemDetail regraDeNegocio(RegraDeNegocioException ex) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validacao(MethodArgumentNotValidException ex) {
        ProblemDetail detail = problema(HttpStatus.BAD_REQUEST, "Requisição inválida", "Um ou mais campos são inválidos.");
        List<Map<String, String>> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(this::erroDeCampo)
                .toList();
        detail.setProperty("erros", erros);
        return detail;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail requisicaoInvalida(Exception ex) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", "Corpo ou parâmetro inválido.");
    }

    private Map<String, String> erroDeCampo(FieldError erro) {
        return Map.of(
                "campo", erro.getField(),
                "mensagem", erro.getDefaultMessage() == null ? "valor inválido" : erro.getDefaultMessage()
        );
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, detalhe);
        detail.setTitle(titulo);
        detail.setType(URI.create("about:blank"));
        return detail;
    }
}
