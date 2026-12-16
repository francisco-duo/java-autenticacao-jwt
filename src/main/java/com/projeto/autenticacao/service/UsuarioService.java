package com.projeto.autenticacao.service;

import com.projeto.autenticacao.dto.UsuarioRequestDTO;
import com.projeto.autenticacao.dto.UsuarioResponseDTO;
import com.projeto.autenticacao.exception.EmailJaCadastradoException;
import com.projeto.autenticacao.exception.UsuarioNaoEncontradoException;
import com.projeto.autenticacao.model.Usuario;
import com.projeto.autenticacao.repository.UsuarioRepository;
import com.projeto.autenticacao.security.Role;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service 
public class UsuarioService {
    
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional  // garante que a alteração seja persistida ao finalizar a transação.
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {

        if (repository.existsByEmail(dto.email())) {
            throw new EmailJaCadastradoException(
                "Já existe um usuário cadastrado com esse email."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(Role.USER);
        usuario.setAtivo(true);

        Usuario usuarioSalvo = repository.save(usuario);

        return converterParaDTO(usuarioSalvo);
    }

    @Transactional
    public UsuarioResponseDTO desativar(Long id) {

        Usuario usuario = repository.findById(id)
            .orElseThrow(() ->
                new UsuarioNaoEncontradoException("Usuário não encontrado.")
        );

        usuario.setAtivo(false);

        return converterParaDTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO ativar(Long id) {

        Usuario usuario = repository.findById(id)
            .orElseThrow(() ->
                new UsuarioNaoEncontradoException("Usuário não encontrado.")
        );

        usuario.setAtivo(true);

        return converterParaDTO(usuario);
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getRole(),
            usuario.isAtivo(),
            usuario.getDataCriacao()
        );
    }
}
