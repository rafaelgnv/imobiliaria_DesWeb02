package com.example.imobiliaria.controller;

import com.example.imobiliaria.dto.ImovelDTO;
import com.example.imobiliaria.service.ImovelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/imoveis")
public class ImovelController {

    private final ImovelService service;

    public ImovelController(ImovelService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<ImovelDTO>> listarTodos(
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.listarTodos(pageable));
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<Page<ImovelDTO>> pesquisar(
            @RequestParam(required = false) String tipoImovel,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) Integer dormitorios,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.pesquisar(tipoImovel, cidade, dormitorios, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImovelDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ImovelDTO> criar(@Valid @RequestBody ImovelDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ImovelDTO> atualizar(@PathVariable Integer id, @Valid @RequestBody ImovelDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
