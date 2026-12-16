package com.projeto.autenticacao.controller;

import com.projeto.autenticacao.dto.ProdutoRequestDTO;
import com.projeto.autenticacao.dto.ProdutoResponseDTO;
import com.projeto.autenticacao.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service){
        this.service = service;
    }

    @PostMapping
    @ResponseStatus (HttpStatus.CREATED)
    public ProdutoResponseDTO cadastrar(
        @Valid @RequestBody ProdutoRequestDTO dto
    ) {
        return service.cadastrar(dto);
    }

    @GetMapping
    public List<ProdutoResponseDTO> listar() {
        return service.listar();
    }

    @GetMapping ("/{id}")
    public ProdutoResponseDTO buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping ("/{id}")
    public ProdutoResponseDTO atualizar(
        @PathVariable Long id,
        @Valid @RequestBody ProdutoRequestDTO dto
    ) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
