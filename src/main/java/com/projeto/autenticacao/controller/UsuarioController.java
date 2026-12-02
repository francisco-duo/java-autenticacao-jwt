package com.projeto.autenticacao.controller;

import com.projeto.autenticacao.dto.UsuarioRequestDTO;
import com.projeto.autenticacao.dto.UsuarioResponseDTO;
import com.projeto.autenticacao.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequestMapping ("/usuarios")
public class UsuarioController {
    
    private final UsuarioService service;

    public UsuarioController(UsuarioService service){
        this.service = service;
    }
    
    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    public UsuarioResponseDTO cadastrar(
        @Valid @RequestBody UsuarioRequestDTO dto
    ) {
        return service.cadastrar(dto);
    }
}
