package com.projeto.autenticacao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// @Configuration -> Implica que a classe possui configurações que serão gerenciadas pelo Spring.
@Configuration 
public class PasswordConfig {
    
    // @Bean -> Implica que o objeto retornado será registrado no contexto do Spring.
    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
