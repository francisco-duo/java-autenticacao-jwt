package com.projeto.autenticacao.repository;

import com.projeto.autenticacao.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
