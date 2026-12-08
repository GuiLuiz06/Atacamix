package com.estoque.atacamix.exception;

// Lançada quando um id pedido não existe no banco. A API responde 404.
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}