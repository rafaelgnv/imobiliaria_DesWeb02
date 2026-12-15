package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.PerfilRequestDTO;
import com.example.imobiliaria.dto.PerfilResponseDTO;
import com.example.imobiliaria.exception.RegraNegocioException;
import com.example.imobiliaria.model.Perfil;
import com.example.imobiliaria.repository.PerfilRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository repository;

    public PerfilService(PerfilRepository repository) {
        this.repository = repository;
    }

    public List<PerfilResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(p -> new PerfilResponseDTO(p.getId(), p.getNome()))
                .toList();
    }

    public PerfilResponseDTO salvar(PerfilRequestDTO dto) {
        String nomeNormalizado = dto.nome().trim().toUpperCase();

        if (repository.findByNome(nomeNormalizado).isPresent()) {
            throw new RegraNegocioException("Já existe um perfil cadastrado com o nome: " + nomeNormalizado);
        }

        Perfil perfil = new Perfil();
        perfil.setNome(nomeNormalizado);
        Perfil salvo = repository.save(perfil);

        return new PerfilResponseDTO(salvo.getId(), salvo.getNome());
    }
}
