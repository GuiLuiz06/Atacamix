package com.estoque.atacamix.dto;

public record NovoProdutoRequest(String nome, double preco, int estoqueMinimo, Long categoriaId) {
}
