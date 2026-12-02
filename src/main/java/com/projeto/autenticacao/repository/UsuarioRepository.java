package com.projeto.autenticacao.repository;

import com.projeto.autenticacao.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Usuario> findByNome(String nome);

    boolean existsByNome(String nome);

    List<Usuario> findByAtivo(boolean ativo);
}
