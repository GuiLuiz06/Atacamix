package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Repositório Spring Data JPA: os métodos CRUD são gerados automaticamente.
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    // Histórico mais recente primeiro.
    List<Movimentacao> findAllByOrderByIdDesc();
}
