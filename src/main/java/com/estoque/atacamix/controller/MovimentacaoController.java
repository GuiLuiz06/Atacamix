package com.estoque.atacamix.controller;

import com.estoque.atacamix.dto.NovaMovimentacaoRequest;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.service.MovimentacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService service;

    public MovimentacaoController(MovimentacaoService service) {
        this.service = service;
    }

    @PostMapping("/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public Movimentacao entrada(@RequestBody NovaMovimentacaoRequest request) {
        return service.registrarEntrada(request.produtoId(), request.quantidade());
    }

    @PostMapping("/saida")
    @ResponseStatus(HttpStatus.CREATED)
    public Movimentacao saida(@RequestBody NovaMovimentacaoRequest request) {
        return service.registrarSaida(request.produtoId(), request.quantidade());
    }

    @GetMapping
    public List<Movimentacao> listar() {
        return service.listar();
    }
}
