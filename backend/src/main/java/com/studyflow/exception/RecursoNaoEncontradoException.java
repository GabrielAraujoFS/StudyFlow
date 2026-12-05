package com.studyflow.exception;

/** Recurso inexistente ou pertencente a outro usuário (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) { super(mensagem); }
}
