package com.example.imobiliaria.controller;

import com.example.imobiliaria.dto.AtualizarPerfisRequestDTO;
import com.example.imobiliaria.dto.UsuarioRequestDTO;
import com.example.imobiliaria.dto.UsuarioResponseDTO;
import com.example.imobiliaria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @PutMapping("/{id}/perfis")
    public ResponseEntity<UsuarioResponseDTO> atualizarPerfis(
            @PathVariable Integer id,
            @Valid @RequestBody AtualizarPerfisRequestDTO dto) {
        return ResponseEntity.ok(service.atualizarPerfis(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
