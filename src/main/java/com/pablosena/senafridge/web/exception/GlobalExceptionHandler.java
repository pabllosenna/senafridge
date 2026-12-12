package com.pablosena.senafridge.web.exception;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import com.pablosena.senafridge.domain.exception.FoodNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainValidationException.class)
    public ProblemDetail handleDomainValidation(DomainValidationException ex) {
        return buildProblemDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Violação de regra de domínio",
                ex.getMessage()
        );
    }

    @ExceptionHandler(FoodNotFoundException.class)
    public ProblemDetail handleFoodNotFound(FoodNotFoundException ex) {
        return buildProblemDetail(
                HttpStatus.NOT_FOUND,
                "Alimento não encontrado",
                ex.getMessage()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMessageNotReadable(HttpMessageNotReadableException ex) {
        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Requisição malformada",
                "O corpo da requisição está inválido, vazio ou contém dados em formato incorreto (verifique tipos e datas no padrão AAAA-MM-DD)."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = String.format(
                "O parâmetro '%s' recebeu um valor inválido ('%s').",
                ex.getName(),
                ex.getValue()
        );

        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Parâmetro de URL inválido",
                detail
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Erro inesperado ao processar requisição", ex);

        return buildProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro inesperado. Tente novamente mais tarde."
        );
    }

    private ProblemDetail buildProblemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}