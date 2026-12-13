package com.projeto.autenticacao.security;

import com.projeto.autenticacao.model.Usuario;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UsuarioDetails implements UserDetails{
    /*
    UsuarioDetail retorna informações sobre o usuario que o
    Spring Security precisa conhecer.
    */

    private final Usuario usuario;

    public UsuarioDetails(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override 
    public Collection<? extends GrantedAuthority> getAuthorities() {

        return List.of(
            new SimpleGrantedAuthority(
                "ROLE_" + usuario.getRole().name()
            )
        );
    }

    @Override 
    public String getPassword() {
        return usuario.getSenha();
    }

    @Override 
    public String getUsername() {
        return usuario.getEmail();
    }

    @Override 
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override 
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override 
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override 
    public boolean isEnabled() {
        return usuario.isAtivo();
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
