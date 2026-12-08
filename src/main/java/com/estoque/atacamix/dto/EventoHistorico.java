package com.estoque.atacamix.dto;

import java.time.LocalDateTime;

public record EventoHistorico(Tipo tipo, String nome, String detalhe, Integer quantidade,
                              boolean removido, LocalDateTime data) {

    public enum Tipo {
        CATEGORIA_CADASTRADA,
        PRODUTO_CADASTRADO,
        ENTRADA,
        SAIDA,
        PRODUTO_REMOVIDO,
        CATEGORIA_REMOVIDA
    }
}
