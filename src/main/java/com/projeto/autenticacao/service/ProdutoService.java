package com.projeto.autenticacao.service;

import com.projeto.autenticacao.dto.ProdutoRequestDTO;
import com.projeto.autenticacao.dto.ProdutoResponseDTO;
import com.projeto.autenticacao.exception.ProdutoNaoEncontradoException;
import com.projeto.autenticacao.model.Produto;
import com.projeto.autenticacao.repository.ProdutoRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProdutoResponseDTO cadastrar(ProdutoRequestDTO dto) {

        Produto produto = new Produto();

        produto.setNome(dto.nome());
        produto.setPreco(dto.preco());
        produto.setDescricao(dto.descricao());
        produto.setQuantidade(dto.quantidade());

        Produto produtoSalvo = repository.save(produto);

        return converterParaDTO(produtoSalvo);
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listar() {

        return repository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {

        return converterParaDTO(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {

        Produto produto = buscarEntidade(id);

        produto.setNome(dto.nome());
        produto.setPreco(dto.preco());
        produto.setDescricao(dto.descricao());
        produto.setQuantidade(dto.quantidade());

        Produto produtoSalvo = repository.save(produto);

        return converterParaDTO(produtoSalvo);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deletar(Long id) {

        Produto produto = buscarEntidade(id);

        repository.delete(produto);
    }

    private Produto buscarEntidade(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                    "Produto não encontrado com o id " + id + "."
                ));
    }

    private ProdutoResponseDTO converterParaDTO(Produto produto) {

        return new ProdutoResponseDTO(
            produto.getId(),
            produto.getNome(),
            produto.getPreco(),
            produto.getDescricao(),
            produto.getQuantidade()
        );
    }
}
