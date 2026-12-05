package com.studyflow.exception;

/** Falha de autenticação (HTTP 401). */
public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException(String mensagem) { super(mensagem); }
}
