package io.github.arthsz.rotas.api;

import io.github.arthsz.rotas.repoe.RepoeIndisponivelException;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Erros no formato Problem Details (RFC 9457), com mensagens em português. */
@RestControllerAdvice
public class TratamentoDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validacao(MethodArgumentNotValidException e) {
        String detalhe = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", detalhe);
    }

    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    ProblemDetail argumento(RuntimeException e) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Problema impossível de resolver",
                e.getMessage());
    }

    @ExceptionHandler(RepoeIndisponivelException.class)
    ProblemDetail repoe(RepoeIndisponivelException e) {
        return problema(HttpStatus.BAD_GATEWAY, "Repõe indisponível", e.getMessage());
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detalhe);
        p.setTitle(titulo);
        return p;
    }
}
