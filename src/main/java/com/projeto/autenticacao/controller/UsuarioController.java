package com.projeto.autenticacao.controller;

import com.projeto.autenticacao.dto.UsuarioRequestDTO;
import com.projeto.autenticacao.dto.UsuarioResponseDTO;
import com.projeto.autenticacao.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponseDTO> desativar(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(service.desativar(id));
    }

    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponseDTO> ativar(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(service.ativar(id));
    }
}
