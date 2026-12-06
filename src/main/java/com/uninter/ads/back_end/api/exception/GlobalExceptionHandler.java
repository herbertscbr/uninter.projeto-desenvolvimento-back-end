package com.uninter.ads.back_end.api.exception;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    // Record para padronizar o JSON de erro da API
    public record ErroPadrao(
            LocalDateTime timestamp,
            Integer status,
            String mensagem,
            List<String> detalhes
    ) {
        // ..
    }

    // 1. ERROS DE VALIDAÇÃO (@Valid) - Ex: campo em branco, tamanho maior ou menor que esperado
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroPadrao> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<String> detalhes = ex.getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();
                
        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação nos campos enviados.",
                detalhes
        );
        return ResponseEntity.badRequest().body(erro);
    }

    // 2. ERROS DE LEITURA DO JSON (Sintaxe, Tipos ou Enums inválidos) 
    // Ex: digitar "TOTEM_ERRADO" no canalPedido
    // método trocado de nome (era handleEnumValidation)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroPadrao> handleJsonParseException(HttpMessageNotReadableException ex) {
        // Mensagem genérica e amigável
        String mensagemAmigavel = "Erro na leitura do JSON. Verifique se a sintaxe está correta e se os valores enviados (Enums, Datas, Números) são válidos.";
        
        // O detalhe técnico (útil para o desenvolvedor no Postman)
        String detalheTecnico = ex.getMostSpecificCause().getMessage();
        
        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                mensagemAmigavel,
                List.of(detalheTecnico)
        );
        return ResponseEntity.badRequest().body(erro);
    }


    // 6. ERROS DE CONVERSÃO DE PARÂMETROS DA URL (Ex: ?canalPedido=APPs)
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroPadrao> handleTypeMismatchException(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex) {
        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Valor inválido para o parâmetro '" + ex.getName() + "'. Verifique na documentação da API os valores aceitos.",
                List.of("Valor recebido: " + ex.getValue())
        );
        return ResponseEntity.badRequest().body(erro);
    }



    // 3. REGRAS DE NEGÓCIO (RuntimeException) - Ex: "Produto não encontrado"
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErroPadrao> handleRuntimeException(RuntimeException ex) {
        // Retorna 404 (Not Found) se a mensagem tiver "não encontrado", senão retorna 400 (Bad Request) ou 422
        HttpStatus status = ex.getMessage().contains("não encontrado") ? HttpStatus.NOT_FOUND : HttpStatus.UNPROCESSABLE_ENTITY;

        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                status.value(),
                ex.getMessage(), // A mensagem personalizada ("Cliente não encontrado")
                List.of() // Sem detalhes técnicos
        );
        return ResponseEntity.status(status).body(erro);
    }

    // 4. ERROS DE BANCO (unique, not null, etc.)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroPadrao> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Já existe um registro com este valor no banco de dados.",
                List.of() // Esconde a mensagem do banco
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    // 5. ERRO GENÉRICO (Qualquer outro erro 500 não mapeado)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroPadrao> handleGenericException(Exception ex) {
        ErroPadrao erro = new ErroPadrao(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Ocorreu um erro interno inesperado no servidor. Tente novamente mais tarde.",
                List.of()
        );
        // Aqui pode-se usar um log (ex: ex.printStackTrace()) para ver o erro no console
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
    }

    
}

// outras formas que eu havia tratado os erros. Mas o ExceptionHandler seria primordial em uma cenário de um "tratamento único" para erros 500.
/*
// 1. ERROS DE VALIDAÇÃO (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<DadosErroValidacao>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        var erros = ex.getFieldErrors();
        System.out.println("erros '400'");
        return ResponseEntity.badRequest().body(erros.stream().map(DadosErroValidacao::new).toList());
    }   
    
    
    // 2. ERROS DE BANCO (unique, not null, etc.)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<MensagemErro> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new MensagemErro("Já existe um registro com este nome!"));
    }
    
    
    
    
    private record DadosErroValidacao(String campo, String mensagem) {
        public DadosErroValidacao(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }
    
    // Record para mensagem simples
    private record MensagemErro(String mensagem) {
    }*/

// Tratamento específico para erros de validação
/*@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    
    ex.getBindingResult().getAllErrors().forEach(error -> {
        String fieldName = ((FieldError) error).getField();
        String errorMessage = error.getDefaultMessage();
        errors.put(fieldName, errorMessage);
    });
    
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.BAD_REQUEST.value());
    body.put("error", "Erro de validação");
    body.put("errors", errors);
    
    return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
}*/   




// Para erros de unique (nome duplicado)
/*@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.CONFLICT.value());
    body.put("error", "Conflito de dados");
    body.put("message", "Já existe um registro com este nome");
    
    return new ResponseEntity<>(body, HttpStatus.CONFLICT);
}*/